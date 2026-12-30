package com.example.prabhim.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.prabhim.service.MembershipExpiryReminderService;
import com.example.prabhim.service.MembershipExpiryReminderService.ReminderRunSummary;

@Component
@ConditionalOnProperty(
        name = "app.membership-reminder.scheduler-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class MembershipExpiryReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(MembershipExpiryReminderScheduler.class);

    private final MembershipExpiryReminderService reminderService;

    public MembershipExpiryReminderScheduler(MembershipExpiryReminderService reminderService) {
        this.reminderService = reminderService;
    }

    /**
     * Runs daily at 9:00 AM Asia/Kolkata without any logged-in user JWT.
     */
    @Scheduled(cron = "${app.membership-reminder.cron:0 0 9 * * *}", zone = "Asia/Kolkata")
    public void runDailyMembershipExpiryReminders() {
        log.info("Starting scheduled daily membership expiry email reminder run (Asia/Kolkata)");
        ReminderRunSummary summary = reminderService.runDailyExpiryReminders();
        log.info("Completed daily membership expiry reminder run: enqueued={}, sent={}, failed={}, skipped={}, alreadyClaimed={}",
                summary.enqueued(), summary.sent(), summary.failed(), summary.skipped(), summary.alreadyClaimed());
    }

    /**
     * Picks up pending reminders (e.g., after restart), retries eligible FAILED reminders,
     * and recovers stale PROCESSING records.
     */
    @Scheduled(
            fixedDelayString = "${app.membership-reminder.retry-poll-ms:300000}",
            initialDelayString = "${app.membership-reminder.retry-initial-delay-ms:60000}"
    )
    public void retryPendingAndFailedReminders() {
        ReminderRunSummary summary = reminderService.processPendingAndRetryReminders();
        if (summary.sent() > 0 || summary.failed() > 0 || summary.skipped() > 0) {
            log.info("Completed membership expiry reminder retry/recovery run: sent={}, failed={}, skipped={}, alreadyClaimed={}",
                    summary.sent(), summary.failed(), summary.skipped(), summary.alreadyClaimed());
        }
    }
}
