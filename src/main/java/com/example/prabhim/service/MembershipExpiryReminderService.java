package com.example.prabhim.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.prabhim.entity.GymSettings;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Membership;
import com.example.prabhim.entity.MembershipEmailReminder;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.enums.MemberStatus;
import com.example.prabhim.entity.enums.MembershipStatus;
import com.example.prabhim.entity.enums.ReminderStatus;
import com.example.prabhim.entity.enums.ReminderType;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.MembershipEmailReminderRepository;
import com.example.prabhim.repository.MembershipRepository;
import com.example.prabhim.repository.SettingsRepository;

@Service
public class MembershipExpiryReminderService {

    public static final ZoneId REMINDER_ZONE = ZoneId.of("Asia/Kolkata");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final int MAX_ERROR_LENGTH = 1000;

    private static final Logger log = LoggerFactory.getLogger(MembershipExpiryReminderService.class);

    private final MembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final SettingsRepository settingsRepository;
    private final MembershipEmailReminderRepository reminderRepository;
    private final EmailService emailService;
    private final TransactionTemplate requiresNewTx;
    private final Clock clock;

    @Value("${app.membership-reminder.max-attempts:3}")
    private int maxAttempts = 3;

    @Value("${app.membership-reminder.retry-interval-minutes:15}")
    private int retryIntervalMinutes = 15;

    @Value("${app.membership-reminder.stale-processing-minutes:15}")
    private int staleProcessingMinutes = 15;

    @Autowired
    public MembershipExpiryReminderService(
            MembershipRepository membershipRepository,
            MemberRepository memberRepository,
            SettingsRepository settingsRepository,
            MembershipEmailReminderRepository reminderRepository,
            EmailService emailService,
            PlatformTransactionManager transactionManager) {
        this(membershipRepository, memberRepository, settingsRepository, reminderRepository,
                emailService, transactionManager, Clock.system(REMINDER_ZONE));
    }

    public MembershipExpiryReminderService(
            MembershipRepository membershipRepository,
            MemberRepository memberRepository,
            SettingsRepository settingsRepository,
            MembershipEmailReminderRepository reminderRepository,
            EmailService emailService,
            PlatformTransactionManager transactionManager,
            Clock clock) {
        this.membershipRepository = membershipRepository;
        this.memberRepository = memberRepository;
        this.settingsRepository = settingsRepository;
        this.reminderRepository = reminderRepository;
        this.emailService = emailService;
        this.clock = clock;
        this.requiresNewTx = new TransactionTemplate(transactionManager);
        this.requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Full daily job: enqueue due 7-day and 1-day reminders, then process all actionable reminders.
     */
    public ReminderRunSummary runDailyExpiryReminders() {
        LocalDate today = LocalDate.now(clock);
        return runDailyExpiryReminders(today);
    }

    public ReminderRunSummary runDailyExpiryReminders(LocalDate today) {
        int enqueued = enqueueDueReminders(today);
        ReminderRunSummary processed = processPendingAndRetryReminders();
        return new ReminderRunSummary(
                enqueued,
                processed.sent(),
                processed.failed(),
                processed.skipped(),
                processed.alreadyClaimed()
        );
    }

    /**
     * Scans active memberships across all organizations expiring in exactly 7 days and 1 day
     * and persists PENDING (or SKIPPED) records in {@code membership_email_reminder}.
     */
    public int enqueueDueReminders(LocalDate today) {
        int enqueued = 0;
        enqueued += enqueueForType(today.plusDays(ReminderType.SEVEN_DAY.getDaysBeforeExpiry()), ReminderType.SEVEN_DAY);
        enqueued += enqueueForType(today.plusDays(ReminderType.ONE_DAY.getDaysBeforeExpiry()), ReminderType.ONE_DAY);
        return enqueued;
    }

    private int enqueueForType(LocalDate targetExpiryDate, ReminderType reminderType) {
        List<Membership> expiring = requiresNewTx.execute(
                status -> membershipRepository.findActiveByEndDateWithMemberAndOwner(targetExpiryDate)
        );
        if (expiring == null || expiring.isEmpty()) {
            return 0;
        }

        int createdCount = 0;
        for (Membership membership : expiring) {
            try {
                Boolean created = requiresNewTx.execute(txStatus -> enqueueSingleReminder(membership, targetExpiryDate, reminderType));
                if (Boolean.TRUE.equals(created)) {
                    createdCount++;
                }
            } catch (DataIntegrityViolationException duplicate) {
                // Another instance/thread inserted the same unique reminder concurrently.
                log.debug("Skipping duplicate reminder insert for membership={} expiry={} type={}",
                        membership.getId(), targetExpiryDate, reminderType);
            } catch (Exception ex) {
                log.error("Failed to enqueue {} reminder for membership={}: {}",
                        reminderType, membership.getId(), ex.getMessage());
            }
        }
        return createdCount;
    }

    private boolean enqueueSingleReminder(Membership membership, LocalDate expiryDate, ReminderType reminderType) {
        Member member = membership.getMember();
        User organization = member != null ? member.getUser() : null;
        if (member == null || organization == null || organization.getId() == null) {
            return false;
        }

        UUID organizationId = organization.getId();
        UUID membershipId = membership.getId();
        if (reminderRepository.existsByOrganizationIdAndMembershipIdAndExpiryDateAndReminderType(
                organizationId, membershipId, expiryDate, reminderType)) {
            return false;
        }

        String organizationName = resolveOrganizationName(organizationId);
        String memberGreetingName = resolveMemberGreetingName(member);
        String subject = emailService.buildMembershipExpirySubject(reminderType);
        String body = emailService.buildMembershipExpiryPlainText(memberGreetingName, organizationName, expiryDate, reminderType);

        MembershipEmailReminder reminder = new MembershipEmailReminder();
        reminder.setOrganizationId(organizationId);
        reminder.setMembershipId(membershipId);
        reminder.setMemberId(member.getId());
        reminder.setExpiryDate(expiryDate);
        reminder.setReminderType(reminderType);
        reminder.setRecipientEmail(normalizeEmail(member.getEmail()));
        reminder.setSubject(subject);
        reminder.setMessageBody(body);

        String skipReason = validateEligibility(organizationId, membership, member, expiryDate);
        if (skipReason != null) {
            reminder.setStatus(ReminderStatus.SKIPPED);
            reminder.setLastError(truncate(skipReason));
        } else {
            reminder.setStatus(ReminderStatus.PENDING);
        }

        reminderRepository.saveAndFlush(reminder);
        return reminder.getStatus() == ReminderStatus.PENDING;
    }

    /**
     * Picks up all PENDING reminders, FAILED reminders eligible for retry, and stale PROCESSING rows.
     * Uses atomic database claiming so concurrent executions / app instances never double-send.
     */
    public ReminderRunSummary processPendingAndRetryReminders() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime staleBefore = now.minusMinutes(Math.max(1, staleProcessingMinutes));

        List<MembershipEmailReminder> candidates = requiresNewTx.execute(
                status -> reminderRepository.findActionableReminders(maxAttempts, now, staleBefore)
        );
        if (candidates == null || candidates.isEmpty()) {
            return new ReminderRunSummary(0, 0, 0, 0, 0);
        }

        int sent = 0;
        int failed = 0;
        int skipped = 0;
        int alreadyClaimed = 0;

        for (MembershipEmailReminder candidate : candidates) {
            ReminderOutcome outcome = processSingleReminder(candidate.getId());
            switch (outcome) {
                case SENT -> sent++;
                case FAILED -> failed++;
                case SKIPPED -> skipped++;
                case ALREADY_CLAIMED -> alreadyClaimed++;
            }
        }
        return new ReminderRunSummary(0, sent, failed, skipped, alreadyClaimed);
    }

    public ReminderOutcome processSingleReminder(UUID reminderId) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime staleBefore = now.minusMinutes(Math.max(1, staleProcessingMinutes));

        // 1. Atomically claim this reminder in a short transaction.
        Integer claimed = requiresNewTx.execute(
                status -> reminderRepository.claimForProcessing(reminderId, maxAttempts, now, staleBefore)
        );
        if (claimed == null || claimed == 0) {
            return ReminderOutcome.ALREADY_CLAIMED;
        }

        // 2. Re-validate live membership, member, organization, renewal state, and email in a short tx.
        PreparedReminder prepared = requiresNewTx.execute(status -> prepareAndValidateReminder(reminderId));
        if (prepared == null) {
            return ReminderOutcome.ALREADY_CLAIMED;
        }
        if (prepared.skipReason() != null) {
            markSkipped(reminderId, prepared.skipReason(), now);
            return ReminderOutcome.SKIPPED;
        }

        // 3. Dispatch via existing SMTP / EmailService OUTSIDE any DB transaction lock.
        try {
            emailService.sendMembershipExpiryReminderEmail(
                    prepared.recipientEmail(),
                    prepared.subject(),
                    prepared.plainTextBody(),
                    prepared.htmlBody(),
                    prepared.organizationName()
            );
            markSent(reminderId, prepared.recipientEmail(), prepared.subject(), prepared.plainTextBody(), LocalDateTime.now(clock));
            return ReminderOutcome.SENT;
        } catch (Exception ex) {
            markFailed(reminderId, prepared.attempts(), ex.getMessage(), LocalDateTime.now(clock));
            return ReminderOutcome.FAILED;
        }
    }

    private PreparedReminder prepareAndValidateReminder(UUID reminderId) {
        MembershipEmailReminder reminder = reminderRepository.findById(reminderId).orElse(null);
        if (reminder == null) {
            return null;
        }

        Membership membership = membershipRepository.findById(reminder.getMembershipId()).orElse(null);
        if (membership == null) {
            return PreparedReminder.skip("Membership was deleted.");
        }

        Member member = membership.getMember();
        if (member == null || !member.getId().equals(reminder.getMemberId())) {
            return PreparedReminder.skip("Member record is missing or no longer matches reminder.");
        }

        User owner = member.getUser();
        if (owner == null || !owner.getId().equals(reminder.getOrganizationId())) {
            return PreparedReminder.skip("Organization ownership mismatch or missing owner.");
        }

        String skipReason = validateEligibility(reminder.getOrganizationId(), membership, member, reminder.getExpiryDate());
        if (skipReason != null) {
            return PreparedReminder.skip(skipReason);
        }

        String organizationName = resolveOrganizationName(reminder.getOrganizationId());
        String memberGreetingName = resolveMemberGreetingName(member);
        String recipientEmail = normalizeEmail(member.getEmail());
        String subject = emailService.buildMembershipExpirySubject(reminder.getReminderType());
        String plainText = emailService.buildMembershipExpiryPlainText(
                memberGreetingName, organizationName, reminder.getExpiryDate(), reminder.getReminderType());
        String html = emailService.buildMembershipExpiryHtml(
                memberGreetingName, organizationName, reminder.getExpiryDate(), reminder.getReminderType());

        return new PreparedReminder(
                recipientEmail,
                subject,
                plainText,
                html,
                organizationName,
                reminder.getAttempts(),
                null
        );
    }

    private String validateEligibility(UUID organizationId, Membership membership, Member member, LocalDate expectedExpiryDate) {
        if (membership.getStatus() != MembershipStatus.ACTIVE) {
            return "Membership is no longer active (status=" + membership.getStatus() + ").";
        }
        if (membership.getEndDate() == null || !membership.getEndDate().equals(expectedExpiryDate)) {
            return "Membership expiry date has changed (current=" + membership.getEndDate() + ").";
        }
        if (membershipRepository.existsActiveRenewedMembershipAfter(member.getId(), membership.getId(), expectedExpiryDate)) {
            return "Member already has a renewed active membership with a later expiry date.";
        }
        if (member.getStatus() == MemberStatus.INACTIVE
                || member.getStatus() == MemberStatus.EXPIRED
                || member.getStatus() == MemberStatus.SUSPENDED) {
            return "Member status is not eligible for reminders (status=" + member.getStatus() + ").";
        }
        Optional<GymSettings> settingsOpt = settingsRepository.findByUserId(organizationId);
        if (settingsOpt.isPresent()) {
            GymSettings settings = settingsOpt.get();
            if (Boolean.FALSE.equals(settings.getEmailNotificationsEnabled())) {
                return "Organization has disabled email notifications.";
            }
            if (Boolean.FALSE.equals(settings.getMembershipExpiryNotification())) {
                return "Organization has disabled membership expiry notifications.";
            }
        }
        String email = normalizeEmail(member.getEmail());
        if (!isValidEmail(email)) {
            return "Member email address is missing or invalid.";
        }
        return null;
    }

    /**
     * Marks any pending/failed reminders for a membership as SKIPPED (e.g., on renewal, cancellation, or deletion).
     */
    public int skipPendingRemindersForMembership(UUID membershipId, String reason) {
        if (membershipId == null) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        Integer updated = requiresNewTx.execute(
                status -> reminderRepository.skipPendingByMembershipId(membershipId, truncate(reason), now)
        );
        return updated != null ? updated : 0;
    }

    private void markSent(UUID reminderId, String recipientEmail, String subject, String body, LocalDateTime now) {
        requiresNewTx.executeWithoutResult(status -> reminderRepository.findById(reminderId).ifPresent(reminder -> {
            reminder.setRecipientEmail(recipientEmail);
            reminder.setSubject(subject);
            reminder.setMessageBody(body);
            reminder.setStatus(ReminderStatus.SENT);
            reminder.setSentAt(now);
            reminder.setLastError(null);
            reminder.setNextRetryAt(null);
            reminder.setUpdatedAt(now);
            reminderRepository.save(reminder);
        }));
    }

    private void markSkipped(UUID reminderId, String reason, LocalDateTime now) {
        requiresNewTx.executeWithoutResult(status -> reminderRepository.findById(reminderId).ifPresent(reminder -> {
            reminder.setStatus(ReminderStatus.SKIPPED);
            reminder.setLastError(truncate(reason));
            reminder.setNextRetryAt(null);
            reminder.setUpdatedAt(now);
            reminderRepository.save(reminder);
        }));
    }

    private void markFailed(UUID reminderId, int attemptsSoFar, String errorMessage, LocalDateTime now) {
        requiresNewTx.executeWithoutResult(status -> reminderRepository.findById(reminderId).ifPresent(reminder -> {
            reminder.setStatus(ReminderStatus.FAILED);
            reminder.setLastError(truncate(errorMessage != null ? errorMessage : "SMTP delivery failed"));
            if (reminder.getAttempts() < maxAttempts) {
                reminder.setNextRetryAt(now.plusMinutes(Math.max(1, retryIntervalMinutes)));
            } else {
                reminder.setNextRetryAt(null);
            }
            reminder.setUpdatedAt(now);
            reminderRepository.save(reminder);
        }));
    }

    private String resolveOrganizationName(UUID organizationId) {
        return settingsRepository.findByUserId(organizationId)
                .map(GymSettings::getGymName)
                .filter(name -> name != null && !name.isBlank())
                .map(String::trim)
                .orElse("PrabhimFit");
    }

    private String resolveMemberGreetingName(Member member) {
        if (member.getFirstName() != null && !member.getFirstName().isBlank()) {
            return member.getFirstName().trim();
        }
        String full = member.getFullName();
        return (full != null && !full.isBlank()) ? full.trim() : "Member";
    }

    static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    private static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim().toLowerCase();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String truncate(String text) {
        if (text == null) {
            return null;
        }
        return text.length() <= MAX_ERROR_LENGTH ? text : text.substring(0, MAX_ERROR_LENGTH);
    }

    public enum ReminderOutcome {
        SENT,
        FAILED,
        SKIPPED,
        ALREADY_CLAIMED
    }

    public record ReminderRunSummary(int enqueued, int sent, int failed, int skipped, int alreadyClaimed) {
    }

    private record PreparedReminder(
            String recipientEmail,
            String subject,
            String plainTextBody,
            String htmlBody,
            String organizationName,
            int attempts,
            String skipReason
    ) {
        static PreparedReminder skip(String reason) {
            return new PreparedReminder(null, null, null, null, null, 0, reason);
        }
    }
}
