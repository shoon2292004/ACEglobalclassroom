package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to table: announcement_recipients
 */
@Entity
@Table(
    name = "announcement_recipients",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_ann_recipient",
        columnNames = {"announcement_id", "student_id"}
    )
)
@Getter @Setter @NoArgsConstructor
public class AnnouncementRecipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "announcement_id", nullable = false)
    private Announcement announcement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
}
