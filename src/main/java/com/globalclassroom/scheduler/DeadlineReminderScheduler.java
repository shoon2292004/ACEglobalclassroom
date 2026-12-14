package com.globalclassroom.scheduler;

import com.globalclassroom.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Background scheduler that dispatches upcoming assignment deadline warnings
 * and transitions overdue NOT_SUBMITTED records to MISSING.
 */
@Component
public class DeadlineReminderScheduler {

    private final NotificationService notificationService;

    @Autowired
    public DeadlineReminderScheduler(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Scheduled(fixedRate = 60000)
    public void runDeadlineChecks() {
        notificationService.processAssignmentDeadlineReminders();
    }
}
