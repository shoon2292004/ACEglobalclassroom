package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: classroom_members
 *
 * Composite unique index: (user_id, classroom_id)
 * → a user can only belong to a classroom once.
 *
 * role:   STUDENT | TEACHER | OWNER
 * status: "active" | "inactive" | "removed"  (plain VARCHAR in DB)
 */
@Entity
@Table(
    name = "classroom_members",
    uniqueConstraints = @UniqueConstraint(
        name = "user_classroom_UNIQUE",
        columnNames = {"user_id", "classroom_id"}
    )
)
@Getter @Setter @NoArgsConstructor
public class ClassroomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 10)
    private ClassroomMemberRole role;

    /** "active" | "inactive" | "removed" */
    @Column(name = "status", nullable = false, length = 20)
    private String status = "active";

    /** true = student cannot post announcements or comments in this classroom */
    @Column(name = "is_muted", nullable = false)
    private boolean muted = false;

    @Column(name = "joined_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant joinedAtUtc;

    // ----------------------------------------------------------------
    // Lifecycle
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        if (this.joinedAtUtc == null) {
            this.joinedAtUtc = Instant.now();
        }
    }
}
