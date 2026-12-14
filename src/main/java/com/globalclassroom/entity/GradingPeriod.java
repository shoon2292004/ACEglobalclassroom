package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to table: grading_periods
 *
 * start_date / end_date: DATE columns → java.time.LocalDate
 * status: OPEN | CLOSE
 */
@Entity
@Table(name = "grading_periods")
@Getter @Setter @NoArgsConstructor
public class GradingPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "period_name", nullable = false, length = 100)
    private String periodName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private GradingPeriodStatus status;

    /** First day of the grading period (DATE column → LocalDate). */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Last day of the grading period (DATE column → LocalDate). */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    @OneToMany(mappedBy = "gradingPeriod", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReportCard> reportCards = new ArrayList<>();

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
