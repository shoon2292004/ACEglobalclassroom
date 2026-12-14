package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to table: classrooms
 *
 * Relationships (all LAZY):
 *  - @ManyToOne → User (teacher_id)
 *  - @OneToMany → ClassroomMember  (mappedBy="classroom")
 *  - @OneToMany → Announcement     (mappedBy="classroom")
 *  - @OneToMany → Assignment       (mappedBy="classroom")
 *  - @OneToMany → Material         (mappedBy="classroom")
 *  - @OneToMany → GradingPeriod    (mappedBy="classroom")
 *  - @OneToMany → ClassroomInvitation (mappedBy="classroom")
 */
@Entity
@Table(name = "classrooms")
@Getter @Setter @NoArgsConstructor
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** The user who owns/created this classroom. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @Column(name = "class_name", nullable = false, length = 100)
    private String className;

    @Column(name = "section", length = 100)
    private String section;

    @Column(name = "subject", length = 100)
    private String subject;

    /** Short alphanumeric code students use to find / join the class. */
    @Column(name = "class_code", nullable = false, unique = true, length = 30)
    private String classCode;

    /** Selected CSS banner theme class (e.g. "bg-banner-ocean"). */
    @Column(name = "banner_theme", length = 40)
    private String bannerTheme;

    /** Preset banner path or "UPLOADED:<storedFileName>" for custom uploaded banner image. */
    @Column(name = "banner_image_url", length = 500)
    private String bannerImageUrl;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @Column(name = "updated_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant updatedAtUtc;
    
    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    @OneToMany(mappedBy = "classroom", fetch = FetchType.LAZY)
    private List<ClassroomMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "classroom", fetch = FetchType.LAZY)
    private List<Announcement> announcements = new ArrayList<>();

    @OneToMany(mappedBy = "classroom", fetch = FetchType.LAZY)
    private List<Assignment> assignments = new ArrayList<>();

    @OneToMany(mappedBy = "classroom", fetch = FetchType.LAZY)
    private List<Material> materials = new ArrayList<>();

    @OneToMany(mappedBy = "classroom", fetch = FetchType.LAZY)
    private List<GradingPeriod> gradingPeriods = new ArrayList<>();

    @OneToMany(mappedBy = "classroom", fetch = FetchType.LAZY)
    private List<ClassroomInvitation> invitations = new ArrayList<>();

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
