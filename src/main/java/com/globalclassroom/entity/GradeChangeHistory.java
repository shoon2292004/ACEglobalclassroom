package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Maps to table: grade_change_history
 *
 * Immutable audit log — every time a teacher edits a grade on a submission,
 * one row is inserted here. Rows should NEVER be updated or deleted.
 *
 * old_points: NULL on the very first grading (no previous value).
 */
@Entity
@Table(name = "grade_change_history")
@Getter @Setter @NoArgsConstructor
public class GradeChangeHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** The submission whose grade was changed. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id")
    private Submission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_record_id")
    private AssignmentStudentRecord assignmentRecord;

    /** Previous points value. NULL on first grading. */
    @Column(name = "old_points", precision = 5, scale = 2)
    private BigDecimal oldPoints;

    /** New points value after the change. */
    @Column(name = "new_points", nullable = false, precision = 5, scale = 2)
    private BigDecimal newPoints;

    /** Teacher who made the change. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    /** Optional explanation for the grade change. */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "old_status", length = 20)
    private String oldStatus;

    @Column(name = "new_status", length = 20)
    private String newStatus;

    @Column(name = "changed_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant changedAtUtc;

    // ----------------------------------------------------------------
    // Lifecycle
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        if (this.changedAtUtc == null) {
            this.changedAtUtc = Instant.now();
        }
    }
}
