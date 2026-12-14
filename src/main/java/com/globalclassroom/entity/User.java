package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to table: users
 *
 * Relationships (all LAZY):
 *  - @OneToOne  → UserPreference   (mappedBy="user")
 *  - @OneToMany → UserRole         (mappedBy="user")
 *  - @OneToMany → ClassroomMember  (mappedBy="user")
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /** Stored as a BCrypt hash — NEVER plain text. */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "profile_image", length = 500)
    private String profileImage;

    @Column(name = "bio", length = 500)
    private String bio;

    @Column(name = "phone", length = 30)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 20)
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    /** DATETIME(6) stored in UTC — mapped to java.time.Instant */
    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @Column(name = "updated_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant updatedAtUtc;

    // ----------------------------------------------------------------
    // Associations
    // ----------------------------------------------------------------

    /** One user has one preference row (nullable until first save). */
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY,
              cascade = CascadeType.ALL, optional = true)
    private UserPreference preference;

    /** All roles assigned to this user via user_roles join table. */
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY,
               cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserRole> userRoles = new ArrayList<>();

    /** All classrooms this user is a member of. */
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<ClassroomMember> memberships = new ArrayList<>();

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
