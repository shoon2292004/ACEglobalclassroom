package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: user_preferences
 *
 * One-to-one with User. user_id has a UNIQUE index → only one preference
 * row per user. Cascade from User is set so saving a User can save prefs too.
 *
 * time_format: "12H" or "24H"
 * date_format: e.g. "MM/dd/yyyy", "dd-MM-yyyy"
 * timezone:    IANA zone ID, e.g. "Asia/Yangon", "America/New_York"
 * language:    "english", "burmese", etc.
 */
@Entity
@Table(name = "user_preferences")
@Getter @Setter @NoArgsConstructor
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** Owning side of the OneToOne with User. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** IANA timezone string, e.g. "Asia/Yangon". */
    @Column(name = "timezone", nullable = false, length = 100)
    private String timezone;

    @Column(name = "language", nullable = false, length = 10)
    private String language = "english";

    /** e.g. "MM/dd/yyyy" or "dd-MM-yyyy". */
    @Column(name = "date_format", length = 30)
    private String dateFormat;

    /** "12H" or "24H". */
    @Column(name = "time_format", length = 10)
    private String timeFormat = "12H";

    @Column(name = "notify_24h", nullable = false)
    private boolean notify24h = true;

    @Column(name = "notify_2h", nullable = false)
    private boolean notify2h = true;

    @Column(name = "notify_1h", nullable = false)
    private boolean notify1h = true;

    @Column(name = "notify_overdue", nullable = false)
    private boolean notifyOverdue = true;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @Column(name = "updated_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant updatedAtUtc;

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
