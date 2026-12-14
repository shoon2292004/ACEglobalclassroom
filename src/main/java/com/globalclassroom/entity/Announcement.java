package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to table: announcements
 *
 * status:         "Draft" | "Published" (VARCHAR(20) in DB)
 * publish_at_utc: when NULL the announcement is a draft;
 *                 when set, it is scheduled for future publishing.
 */
@Entity
@Table(name = "announcements")
@Getter @Setter @NoArgsConstructor
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** Teacher/owner who posted the announcement. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /** NULL means "not scheduled" (stays a draft until manually published). */
    @Column(name = "publish_at_utc", columnDefinition = "DATETIME(6)")
    private Instant publishAtUtc;

    /** "Draft" or "Published" */
    @Column(name = "status", nullable = false, length = 20)
    private String status = "Draft";

    /** true = visible to all students in the classroom; false = targeted recipients only */
    @Column(name = "target_all_students", nullable = false)
    private Boolean targetAllStudents = true;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    @OneToMany(mappedBy = "announcement", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnnouncementComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "announcement", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<AnnouncementAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "announcement", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnnouncementRecipient> recipients = new ArrayList<>();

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
