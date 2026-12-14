package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to table: assignments
 *
 * Key design notes:
 *  - due_local_datetime: the teacher's local date/time (stored as DATETIME(6)).
 *    Mapped to LocalDateTime — intentionally NOT an Instant because it represents
 *    a local wall-clock time before timezone conversion.
 *  - due_timezone:  IANA zone ID (e.g. "Asia/Yangon") used to derive due_at_utc.
 *  - due_at_utc:    the computed UTC equivalent — used for all server-side comparisons.
 *  - allow_late_submission: TINYINT(1) in DB → Boolean in Java.
 */
@Entity
@Table(name = "assignments")
@Getter @Setter @NoArgsConstructor
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** Teacher who created the assignment. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** Maximum achievable score. Default 100.00 */
    @Column(name = "max_score", nullable = false,
            precision = 5, scale = 2)
    private BigDecimal maxScore = new BigDecimal("100.00");

    /** NULL = unlimited attempts. */
    @Column(name = "max_attempts")
    private Integer maxAttempts;

    /** true = late submissions accepted after due date. */
    @Column(name = "allow_late_submission")
    private Boolean allowLateSubmission = false;

    /**
     * The due date/time in the teacher's local timezone.
     * Stored as DATETIME(6) in DB (no timezone offset).
     * Use due_timezone to convert to UTC.
     */
    @Column(name = "due_local_datetime", columnDefinition = "DATETIME(6)")
    private LocalDateTime dueLocalDatetime;

    /** IANA zone ID of the teacher, e.g. "Asia/Rangoon". */
    @Column(name = "due_timezone", length = 100)
    private String dueTimezone;

    /** UTC equivalent of dueLocalDatetime — used for deadline enforcement. */
    @Column(name = "due_at_utc", columnDefinition = "DATETIME(6)")
    private Instant dueAtUtc;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @Column(name = "updated_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant updatedAtUtc;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    @OneToMany(mappedBy = "assignment", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Submission> submissions = new ArrayList<>();

    @OneToMany(mappedBy = "assignment", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssignmentStudentRecord> studentRecords = new ArrayList<>();

    // ----------------------------------------------------------------
    // Lifecycle
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAtUtc = now;
        this.updatedAtUtc = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAtUtc = Instant.now();
    }
}
