package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Maps to table: report_card_items
 *
 * Snapshot of one assignment's grade within a report card.
 * Data is intentionally denormalized ("snapshot") so that editing an
 * assignment's title or score later does NOT retroactively change old reports.
 *
 * feedback_snapshot: TEXT (not DECIMAL — was a schema bug, now fixed).
 */
@Entity
@Table(name = "report_card_items")
@Getter @Setter @NoArgsConstructor
public class ReportCardItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** Reference to the original assignment (for drill-down). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_card_id", nullable = false)
    private ReportCard reportCard;

    /** Snapshot of assignment title at time of report card generation. */
    @Column(name = "assignment_title_snapshot", nullable = false, length = 200)
    private String assignmentTitleSnapshot;

    /** Points the student earned — may be null if not graded yet. */
    @Column(name = "points_earned_snapshot", precision = 5, scale = 2)
    private BigDecimal pointsEarnedSnapshot;

    /** Max possible points at time of snapshot. */
    @Column(name = "points_possible_snapshot", nullable = false,
            precision = 5, scale = 2)
    private BigDecimal pointsPossibleSnapshot;

    /** (points_earned / points_possible) * 100 at time of snapshot. */
    @Column(name = "percentage_snapshot", precision = 5, scale = 2)
    private BigDecimal percentageSnapshot;

    /**
     * Teacher's written feedback for this item.
     * TEXT in DB (schema-fixed from DECIMAL(5,2)).
     */
    @Column(name = "feedback_snapshot", columnDefinition = "TEXT")
    private String feedbackSnapshot;
}
