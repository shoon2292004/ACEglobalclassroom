package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: assignment_student_records
 *
 * One row per (student × assignment) pair — created the moment an assignment
 * is published to the classroom. Tracks overall submission status and locking.
 *
 * Composite unique index: (student_id, assignments_id)
 *
 * status:  NOT_SUBMITTED | SUBMITTED | MISSING | EXCUSED
 * is_locked: true  = no more submissions accepted (teacher locked it, or max attempts reached)
 */
@Entity
@Table(
    name = "assignment_student_records",
    uniqueConstraints = @UniqueConstraint(
        name = "student_assignment_UNIQUE",
        columnNames = {"student_id", "assignments_id"}
    )
)
@Getter @Setter @NoArgsConstructor
public class AssignmentStudentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignments_id", nullable = false)
    private Assignment assignment;

    /**
     * The submission that counts as the student's final / best submission.
     * NULL until the student submits at least once.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_submission_id")
    private Submission finalSubmission;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RecordStatus status = RecordStatus.NOT_SUBMITTED;

    /** When true, the student can no longer submit for this assignment. */
    @Column(name = "is_locked", nullable = false)
    private boolean isLocked = false;

    @Column(name = "locked_at_utc", columnDefinition = "DATETIME(6)")
    private Instant lockedAtUtc;

    @Column(name = "missing_marked_at_utc", columnDefinition = "DATETIME(6)")
    private Instant missingMarkedAtUtc;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 25)
    private RequestType requestType = RequestType.NONE;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false, length = 20)
    private RequestStatus requestStatus = RequestStatus.NONE;

    @Column(name = "request_reason", columnDefinition = "TEXT")
    private String requestReason;

    @Column(name = "request_reviewed_at_utc", columnDefinition = "DATETIME(6)")
    private Instant requestReviewedAtUtc;

    @Column(name = "extended_due_at_utc", columnDefinition = "DATETIME(6)")
    private Instant extendedDueAtUtc;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @Column(name = "updated_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant updatedAtUtc;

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
