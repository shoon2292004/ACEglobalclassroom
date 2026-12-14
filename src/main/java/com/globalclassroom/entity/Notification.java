package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: notifications
 *
 * A notification is always addressed to exactly one user.
 * classroom_id, announcement_id, assignments_id are optional context links
 * (all nullable — a notification may relate to none, one, or more of these).
 *
 * No UNIQUE indexes on individual columns (removed overly-restrictive ones).
 *
 * notification_type examples: "ASSIGNMENT_DUE", "GRADE_POSTED",
 *                              "ANNOUNCEMENT", "INVITATION", "REPORT_CARD"
 */
@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** Recipient of the notification. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Optional: the classroom this notification relates to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classroom_id")
    private Classroom classroom;

    /** Optional: the announcement this notification relates to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "announcement_id")
    private Announcement announcement;

    /** Optional: the assignment this notification relates to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignments_id")
    private Assignment assignment;

    /** e.g. "ASSIGNMENT_DUE", "GRADE_POSTED", "INVITATION". */
    @Column(name = "notification_type", nullable = false, length = 50)
    private String notificationType;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    /**
     * When set, the notification is a scheduled/future alert
     * (e.g. "Assignment due in 1 hour").
     * NULL = send immediately.
     */
    @Column(name = "scheduled_at_utc", columnDefinition = "DATETIME(6)")
    private Instant scheduledAtUtc;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    /** false until the user opens/dismisses the notification. */
    @Column(name = "is_read")
    private Boolean isRead = false;

    /** Populated when is_read flips to true. */
    @Column(name = "read_at_utc", columnDefinition = "DATETIME(6)")
    private Instant readAtUtc;

    // ----------------------------------------------------------------
    // Lifecycle
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        if (this.createdAtUtc == null) {
            this.createdAtUtc = Instant.now();
        }
    }
}
