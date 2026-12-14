package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to table: submissions
 *
 * Composite unique index: (student_id, assignment_id, attempt_no)
 * → ensures one row per student per assignment per attempt number.
 *
 * grade_status: PENDING | GRADING | GRADED
 */
@Entity
@Table(
    name = "submissions",
    uniqueConstraints = @UniqueConstraint(
        name = "student_assignment_attempt_UNIQUE",
        columnNames = {"student_id", "assignment_id", "attempt_no"}
    )
)
@Getter @Setter @NoArgsConstructor
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** Student who submitted. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    /** Starts at 1, increments per re-submission (capped by assignment.maxAttempts). */
    @Column(name = "attempt_no", nullable = false)
    private Integer attemptNo;

    /** Server-side storage path of the submitted file (may be null if text-only). */
    @Column(name = "file_path", length = 500)
    private String filePath;

    /** Text answer (may be null if file-only). */
    @Column(name = "submission_text", columnDefinition = "TEXT")
    private String submissionText;

    @Column(name = "submitted_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant submittedAtUtc;

    /** Points given by the teacher. NULL until graded. */
    @Column(name = "points_earned", precision = 5, scale = 2)
    private BigDecimal pointsEarned;

    @Enumerated(EnumType.STRING)
    @Column(name = "grade_status", nullable = false, length = 10)
    private GradeStatus gradeStatus = GradeStatus.PENDING;

    /** Teacher who graded this submission. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by")
    private User gradedBy;

    @Column(name = "graded_at_utc", columnDefinition = "DATETIME(6)")
    private Instant gradedAtUtc;

    @Column(name = "grade_feedback", columnDefinition = "TEXT")
    private String gradeFeedback;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    /** Full audit trail of every grade edit on this submission. */
    @OneToMany(mappedBy = "submission", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GradeChangeHistory> gradeHistory = new ArrayList<>();

    // ----------------------------------------------------------------
    // Lifecycle
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        if (this.submittedAtUtc == null) {
            this.submittedAtUtc = Instant.now();
        }
    }
}
