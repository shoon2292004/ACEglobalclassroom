package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: classroom_invitations
 *
 * invitation_token_hash: SHA-256 hash of the raw token stored at VARCHAR(255).
 * The raw token is emailed to the invitee; only the hash is persisted.
 *
 * status: PENDING | ACCEPTED | EXPIRED | REVOKED
 */
@Entity
@Table(name = "classroom_invitations")
@Getter @Setter @NoArgsConstructor
public class ClassroomInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** The classroom this invitation belongs to. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classrooms_id", nullable = false)
    private Classroom classroom;

    @Column(name = "invited_email", nullable = false, length = 255)
    private String invitedEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "invited_role", nullable = false, length = 10)
    private ClassroomMemberRole invitedRole = ClassroomMemberRole.STUDENT;

    /** Teacher / owner who sent the invite. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_by", nullable = false)
    private User invitedBy;

    /** SHA-256 hash of the raw invitation token (never store raw token). */
    @Column(name = "invitation_token_hash", nullable = false, length = 255)
    private String invitationTokenHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10)
    private InvitationStatus status = InvitationStatus.PENDING;

    /** Populated once the invite is accepted. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accepted_by")
    private User acceptedBy;

    @Column(name = "accepted_at_utc", columnDefinition = "DATETIME(6)")
    private Instant acceptedAtUtc;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @Column(name = "expires_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant expiresAtUtc;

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
