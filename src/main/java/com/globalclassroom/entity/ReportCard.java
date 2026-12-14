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
 * Maps to table: report_cards
 *
 * Composite unique index: (student_id, grading_periods_id)
 * → one report card per student per grading period.
 *
 * status: DRAFT | PUBLISHED
 */
@Entity
@Table(
    name = "report_cards",
    uniqueConstraints = @UniqueConstraint(
        name = "student_grading_period_UNIQUE",
        columnNames = {"student_id", "grading_periods_id"}
    )
)
@Getter @Setter @NoArgsConstructor
public class ReportCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grading_periods_id", nullable = false)
    private GradingPeriod gradingPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "total_points_earned", precision = 10, scale = 2)
    private BigDecimal totalPointsEarned;

    @Column(name = "total_points_possible", precision = 10, scale = 2)
    private BigDecimal totalPointsPossible;

    @Column(name = "overall_percentage", precision = 5, scale = 2)
    private BigDecimal overallPercentage;

    /** e.g. "A", "B+", "Pass", "Fail" — free-form string set by teacher. */
    @Column(name = "overall_grade", length = 10)
    private String overallGrade;

    @Column(name = "teacher_comment", columnDefinition = "TEXT")
    private String teacherComment;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private ReportCardStatus status = ReportCardStatus.DRAFT;

    /** Teacher/admin who reviewed and published the report card. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "published_at_utc", columnDefinition = "DATETIME(6)")
    private Instant publishedAtUtc;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    /** One line per assignment that falls within this grading period. */
    @OneToMany(mappedBy = "reportCard", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReportCardItem> items = new ArrayList<>();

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
