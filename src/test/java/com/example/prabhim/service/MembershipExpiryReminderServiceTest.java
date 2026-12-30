package com.example.prabhim.service;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailSendException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;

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
import com.example.prabhim.repository.UserRepository;
import com.example.prabhim.scheduler.MembershipExpiryReminderScheduler;
import com.example.prabhim.service.MembershipExpiryReminderService.ReminderOutcome;
import com.example.prabhim.service.MembershipExpiryReminderService.ReminderRunSummary;

@SpringBootTest
class MembershipExpiryReminderServiceTest {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 3);
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2027-01-03T03:30:00Z"), // 09:00 AM IST
            IST
    );

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MembershipRepository membershipRepository;
    @Autowired
    private SettingsRepository settingsRepository;
    @Autowired
    private MembershipEmailReminderRepository reminderRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private EmailService emailService;

    private MembershipExpiryReminderService reminderService;
    private User orgA;
    private User orgB;

    @BeforeEach
    void setUp() throws Exception {
        reminderRepository.deleteAll();
        membershipRepository.deleteAll();
        memberRepository.deleteAll();
        settingsRepository.deleteAll();
        userRepository.deleteAll();

        orgA = createOrg("org.a@example.com", "Iron Temple Gym");
        orgB = createOrg("org.b@example.com", "Alpha Fitness Club");

        reset(emailService);
        // Delegate template builders to real EmailService logic
        EmailService realTemplates = new EmailService(null);
        org.mockito.Mockito.when(emailService.buildMembershipExpirySubject(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(inv -> realTemplates.buildMembershipExpirySubject(inv.getArgument(0)));
        org.mockito.Mockito.when(emailService.buildMembershipExpiryPlainText(anyString(), anyString(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenAnswer(inv -> realTemplates.buildMembershipExpiryPlainText(
                        inv.getArgument(0), inv.getArgument(1), inv.getArgument(2), inv.getArgument(3)));
        org.mockito.Mockito.when(emailService.buildMembershipExpiryHtml(anyString(), anyString(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenAnswer(inv -> realTemplates.buildMembershipExpiryHtml(
                        inv.getArgument(0), inv.getArgument(1), inv.getArgument(2), inv.getArgument(3)));

        reminderService = new MembershipExpiryReminderService(
                membershipRepository,
                memberRepository,
                settingsRepository,
                reminderRepository,
                emailService,
                transactionManager,
                FIXED_CLOCK
        );
    }

    @Test
    @DisplayName("1, 2 & 3. Sends 7-day and 1-day reminders only; ignores other expiry dates")
    void testSevenDayOneDayAndOtherExpiryDates() throws Exception {
        Member m7 = createMember(orgA, "Akash", "Patel", "akash@example.com", "PF-701");
        Member m1 = createMember(orgA, "Priya", "Nair", "priya@example.com", "PF-702");
        Member mOther10 = createMember(orgA, "Other10", "User", "other10@example.com", "PF-703");
        Member mOther3 = createMember(orgA, "Other3", "User", "other3@example.com", "PF-704");
        Member mToday = createMember(orgA, "Today", "User", "today@example.com", "PF-705");
        Member mExpired = createMember(orgA, "Past", "User", "past@example.com", "PF-706");

        createMembership(m7, TODAY.plusDays(7), MembershipStatus.ACTIVE);
        createMembership(m1, TODAY.plusDays(1), MembershipStatus.ACTIVE);
        createMembership(mOther10, TODAY.plusDays(10), MembershipStatus.ACTIVE);
        createMembership(mOther3, TODAY.plusDays(3), MembershipStatus.ACTIVE);
        createMembership(mToday, TODAY, MembershipStatus.ACTIVE);
        createMembership(mExpired, TODAY.minusDays(1), MembershipStatus.ACTIVE);

        ReminderRunSummary summary = reminderService.runDailyExpiryReminders(TODAY);

        assertEquals(2, summary.enqueued());
        assertEquals(2, summary.sent());
        assertEquals(0, summary.failed());
        assertEquals(0, summary.skipped());

        List<MembershipEmailReminder> all = reminderRepository.findAll();
        assertEquals(2, all.size());

        MembershipEmailReminder r7 = all.stream().filter(r -> r.getReminderType() == ReminderType.SEVEN_DAY).findFirst().orElseThrow();
        assertEquals(ReminderStatus.SENT, r7.getStatus());
        assertEquals("akash@example.com", r7.getRecipientEmail());
        assertEquals("Your Gym Membership Expires in 7 Days", r7.getSubject());
        assertTrue(r7.getMessageBody().contains("Hello Akash,"));
        assertTrue(r7.getMessageBody().contains("Iron Temple Gym"));
        assertTrue(r7.getMessageBody().contains("10 January 2027"));
        assertNotNull(r7.getSentAt());

        MembershipEmailReminder r1 = all.stream().filter(r -> r.getReminderType() == ReminderType.ONE_DAY).findFirst().orElseThrow();
        assertEquals(ReminderStatus.SENT, r1.getStatus());
        assertEquals("priya@example.com", r1.getRecipientEmail());
        assertEquals("Your Gym Membership Expires Tomorrow", r1.getSubject());
        assertTrue(r1.getMessageBody().contains("Hello Priya,"));
        assertTrue(r1.getMessageBody().contains("expires tomorrow"));
        assertTrue(r1.getMessageBody().contains("4 January 2027"));
    }

    @Test
    @DisplayName("4. Duplicate scheduler execution never sends or inserts duplicates")
    void testDuplicateSchedulerExecutionAndUniqueConstraint() throws Exception {
        Member m7 = createMember(orgA, "Akash", "Patel", "akash@example.com", "PF-801");
        Membership ms = createMembership(m7, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        ReminderRunSummary first = reminderService.runDailyExpiryReminders(TODAY);
        ReminderRunSummary second = reminderService.runDailyExpiryReminders(TODAY);

        assertEquals(1, first.sent());
        assertEquals(0, second.enqueued());
        assertEquals(0, second.sent());
        assertEquals(1, reminderRepository.count());
        verify(emailService, times(1)).sendMembershipExpiryReminderEmail(
                eq("akash@example.com"), anyString(), anyString(), anyString(), eq("Iron Temple Gym"));

        // Verify database unique constraint prevents duplicate row insertion
        MembershipEmailReminder dup = new MembershipEmailReminder();
        dup.setOrganizationId(orgA.getId());
        dup.setMembershipId(ms.getId());
        dup.setMemberId(m7.getId());
        dup.setExpiryDate(TODAY.plusDays(7));
        dup.setReminderType(ReminderType.SEVEN_DAY);
        dup.setRecipientEmail("akash@example.com");
        dup.setSubject("Duplicate");
        dup.setMessageBody("Duplicate");
        dup.setStatus(ReminderStatus.PENDING);

        assertThrows(DataIntegrityViolationException.class, () -> reminderRepository.saveAndFlush(dup));
    }

    @Test
    @DisplayName("5. Renewed membership skips reminders for old expiry date")
    void testRenewedMembershipSkipsOldExpiryReminder() throws Exception {
        Member member = createMember(orgA, "Rohan", "Verma", "rohan@example.com", "PF-810");
        Membership oldMs = createMembership(member, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        // Enqueue reminder BEFORE renewal
        assertEquals(1, reminderService.enqueueDueReminders(TODAY));

        // Member renews early (creates a new ACTIVE membership with later endDate, matching MemberServiceImpl)
        createMembership(member, TODAY.plusDays(37), MembershipStatus.ACTIVE);

        ReminderRunSummary processed = reminderService.processPendingAndRetryReminders();
        assertEquals(0, processed.sent());
        assertEquals(1, processed.skipped());

        MembershipEmailReminder saved = reminderRepository.findByMembershipIdOrderByCreatedAtDesc(oldMs.getId()).get(0);
        assertEquals(ReminderStatus.SKIPPED, saved.getStatus());
        assertTrue(saved.getLastError().toLowerCase().contains("renewed"));
        verify(emailService, never()).sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("6. Cancelled or deleted membership skips pending reminders")
    void testCancelledAndDeletedMembershipSkipPendingReminders() throws Exception {
        Member mCancel = createMember(orgA, "Cancel", "Member", "cancel@example.com", "PF-820");
        Membership msCancel = createMembership(mCancel, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        Member mDelete = createMember(orgA, "Delete", "Member", "delete@example.com", "PF-821");
        Membership msDelete = createMembership(mDelete, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        assertEquals(2, reminderService.enqueueDueReminders(TODAY));

        // Cancel first, delete second
        msCancel.setStatus(MembershipStatus.CANCELLED);
        membershipRepository.saveAndFlush(msCancel);
        membershipRepository.delete(msDelete);

        ReminderRunSummary processed = reminderService.processPendingAndRetryReminders();
        assertEquals(0, processed.sent());
        assertEquals(2, processed.skipped());

        assertEquals(ReminderStatus.SKIPPED,
                reminderRepository.findByMembershipIdOrderByCreatedAtDesc(msCancel.getId()).get(0).getStatus());
        assertEquals(ReminderStatus.SKIPPED,
                reminderRepository.findByMembershipIdOrderByCreatedAtDesc(msDelete.getId()).get(0).getStatus());
        verify(emailService, never()).sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("7. Invalid or missing email is recorded as SKIPPED and not sent")
    void testInvalidOrMissingEmailSkipped() throws Exception {
        Member mBlank = createMember(orgA, "NoEmail", "One", "", "PF-830");
        Member mInvalid = createMember(orgA, "BadEmail", "Two", "not-an-email", "PF-831");
        createMembership(mBlank, TODAY.plusDays(7), MembershipStatus.ACTIVE);
        createMembership(mInvalid, TODAY.plusDays(1), MembershipStatus.ACTIVE);

        ReminderRunSummary summary = reminderService.runDailyExpiryReminders(TODAY);
        assertEquals(0, summary.enqueued());
        assertEquals(0, summary.sent());

        List<MembershipEmailReminder> all = reminderRepository.findAll();
        assertEquals(2, all.size());
        assertTrue(all.stream().allMatch(r -> r.getStatus() == ReminderStatus.SKIPPED));
        verify(emailService, never()).sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("8 & 9. SMTP failure records error and retries up to 3 attempts without duplicates")
    void testSmtpFailureAndRetryLimit() throws Exception {
        Member member = createMember(orgA, "Retry", "Member", "retry@example.com", "PF-840");
        Membership ms = createMembership(member, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        doThrow(new MailSendException("SMTP timeout"))
                .when(emailService)
                .sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());

        // Attempt 1
        ReminderRunSummary run1 = reminderService.runDailyExpiryReminders(TODAY);
        assertEquals(1, run1.failed());

        MembershipEmailReminder after1 = reminderRepository.findByMembershipIdOrderByCreatedAtDesc(ms.getId()).get(0);
        assertEquals(ReminderStatus.FAILED, after1.getStatus());
        assertEquals(1, after1.getAttempts());
        assertTrue(after1.getLastError().contains("SMTP timeout"));
        assertNotNull(after1.getNextRetryAt());

        // Immediate retry before retry interval must NOT re-send
        ReminderRunSummary tooSoon = reminderService.processPendingAndRetryReminders();
        assertEquals(0, tooSoon.failed());
        verify(emailService, times(1)).sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());

        // Advance clock past retry interval for Attempt 2
        MembershipExpiryReminderService serviceLater2 = serviceAt(Instant.parse("2027-01-03T03:50:00Z"));
        ReminderRunSummary run2 = serviceLater2.processPendingAndRetryReminders();
        assertEquals(1, run2.failed());
        assertEquals(2, reminderRepository.findById(after1.getId()).orElseThrow().getAttempts());

        // Attempt 3 (final attempt)
        MembershipExpiryReminderService serviceLater3 = serviceAt(Instant.parse("2027-01-03T04:10:00Z"));
        ReminderRunSummary run3 = serviceLater3.processPendingAndRetryReminders();
        assertEquals(1, run3.failed());

        MembershipEmailReminder after3 = reminderRepository.findById(after1.getId()).orElseThrow();
        assertEquals(ReminderStatus.FAILED, after3.getStatus());
        assertEquals(3, after3.getAttempts());
        assertNull(after3.getNextRetryAt()); // Exhausted after 3 attempts

        // Attempt 4 must never happen
        MembershipExpiryReminderService serviceLater4 = serviceAt(Instant.parse("2027-01-03T05:00:00Z"));
        ReminderRunSummary run4 = serviceLater4.processPendingAndRetryReminders();
        assertEquals(0, run4.failed());
        assertEquals(1, reminderRepository.count());
        verify(emailService, times(3)).sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("10. Multiple organizations receive separate personalized emails and isolated history")
    void testMultiOrganizationIsolation() throws Exception {
        Member memberA = createMember(orgA, "Akash", "Alpha", "akash@example.com", "PF-901");
        Member memberB = createMember(orgB, "Akash", "Beta", "akash@example.com", "PF-901");
        createMembership(memberA, TODAY.plusDays(7), MembershipStatus.ACTIVE);
        createMembership(memberB, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        ReminderRunSummary summary = reminderService.runDailyExpiryReminders(TODAY);
        assertEquals(2, summary.enqueued());
        assertEquals(2, summary.sent());

        List<MembershipEmailReminder> orgAReminders = reminderRepository.findByOrganizationIdOrderByCreatedAtDesc(orgA.getId());
        List<MembershipEmailReminder> orgBReminders = reminderRepository.findByOrganizationIdOrderByCreatedAtDesc(orgB.getId());
        assertEquals(1, orgAReminders.size());
        assertEquals(1, orgBReminders.size());
        assertTrue(orgAReminders.get(0).getMessageBody().contains("Iron Temple Gym"));
        assertTrue(orgBReminders.get(0).getMessageBody().contains("Alpha Fitness Club"));

        // Mismatched organization ID in a reminder must be skipped safely
        Member mBadOrg = createMember(orgA, "Mismatch", "User", "mismatch@example.com", "PF-902");
        Membership msBadOrg = createMembership(mBadOrg, TODAY.plusDays(1), MembershipStatus.ACTIVE);
        MembershipEmailReminder badReminder = new MembershipEmailReminder();
        badReminder.setOrganizationId(orgB.getId()); // Wrong org!
        badReminder.setMembershipId(msBadOrg.getId());
        badReminder.setMemberId(mBadOrg.getId());
        badReminder.setExpiryDate(TODAY.plusDays(1));
        badReminder.setReminderType(ReminderType.ONE_DAY);
        badReminder.setRecipientEmail("mismatch@example.com");
        badReminder.setSubject("Sub");
        badReminder.setMessageBody("Body");
        badReminder.setStatus(ReminderStatus.PENDING);
        badReminder = reminderRepository.saveAndFlush(badReminder);

        assertEquals(ReminderOutcome.SKIPPED, reminderService.processSingleReminder(badReminder.getId()));
        assertEquals(ReminderStatus.SKIPPED, reminderRepository.findById(badReminder.getId()).orElseThrow().getStatus());
    }

    @Test
    @DisplayName("11. Pending and stale PROCESSING reminders survive restart and are delivered once")
    void testRestartRecoveryAndStaleProcessing() throws Exception {
        Member member = createMember(orgA, "Restart", "Member", "restart@example.com", "PF-950");
        Membership ms = createMembership(member, TODAY.plusDays(7), MembershipStatus.ACTIVE);

        MembershipEmailReminder stale = new MembershipEmailReminder();
        stale.setOrganizationId(orgA.getId());
        stale.setMembershipId(ms.getId());
        stale.setMemberId(member.getId());
        stale.setExpiryDate(TODAY.plusDays(7));
        stale.setReminderType(ReminderType.SEVEN_DAY);
        stale.setRecipientEmail("restart@example.com");
        stale.setSubject("Your Gym Membership Expires in 7 Days");
        stale.setMessageBody("Body");
        stale.setStatus(ReminderStatus.PENDING);
        stale = reminderRepository.saveAndFlush(stale);

        // Simulate restart picking up persisted PENDING record
        ReminderRunSummary run = reminderService.processPendingAndRetryReminders();
        assertEquals(1, run.sent());
        assertEquals(ReminderStatus.SENT, reminderRepository.findById(stale.getId()).orElseThrow().getStatus());

        // Second claim on already-SENT record returns ALREADY_CLAIMED
        assertEquals(ReminderOutcome.ALREADY_CLAIMED, reminderService.processSingleReminder(stale.getId()));
        verify(emailService, times(1)).sendMembershipExpiryReminderEmail(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Scheduler is configured for daily 9:00 AM Asia/Kolkata")
    void testSchedulerCronAndTimezone() throws Exception {
        Method method = MembershipExpiryReminderScheduler.class.getMethod("runDailyMembershipExpiryReminders");
        Scheduled scheduled = method.getAnnotation(Scheduled.class);
        assertNotNull(scheduled);
        assertEquals("${app.membership-reminder.cron:0 0 9 * * *}", scheduled.cron());
        assertEquals("Asia/Kolkata", scheduled.zone());
    }

    private MembershipExpiryReminderService serviceAt(Instant instant) {
        return new MembershipExpiryReminderService(
                membershipRepository,
                memberRepository,
                settingsRepository,
                reminderRepository,
                emailService,
                transactionManager,
                Clock.fixed(instant, IST)
        );
    }

    private User createOrg(String email, String gymName) {
        User u = new User();
        u.setEmail(email);
        u.setFirstName("Admin");
        u.setLastName(gymName);
        u.setPassword("hashed");
        u.setEmailVerified(true);
        u = userRepository.saveAndFlush(u);

        GymSettings settings = GymSettings.createDefault(u);
        settings.setGymName(gymName);
        settings.setEmailNotificationsEnabled(true);
        settings.setMembershipExpiryNotification(true);
        settingsRepository.saveAndFlush(settings);
        return u;
    }

    private Member createMember(User org, String first, String last, String email, String code) {
        Member m = new Member();
        m.setUser(org);
        m.setFirstName(first);
        m.setLastName(last);
        m.setEmail(email);
        m.setMemberCode(code);
        m.setJoinDate(TODAY.minusDays(30));
        m.setStatus(MemberStatus.ACTIVE);
        return memberRepository.saveAndFlush(m);
    }

    private Membership createMembership(Member member, LocalDate endDate, MembershipStatus status) {
        Membership ms = new Membership();
        ms.setMember(member);
        ms.setPlanName("Monthly Pro");
        ms.setStartDate(endDate.minusMonths(1));
        ms.setEndDate(endDate);
        ms.setStatus(status);
        return membershipRepository.saveAndFlush(ms);
    }
}
