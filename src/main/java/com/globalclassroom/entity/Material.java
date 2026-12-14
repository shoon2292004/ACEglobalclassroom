package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: materials
 *
 * Stores uploaded files (PDFs, slides, etc.) associated with a classroom.
 * file_path is the server-side storage path returned after upload.
 */
@Entity
@Table(name = "materials")
@Getter @Setter @NoArgsConstructor
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    /** Teacher/owner who uploaded the file. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** Original filename as uploaded by the user. */
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    /** Server-side storage path or URL (e.g. /uploads/materials/uuid.pdf). */
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    /** MIME type, e.g. "application/pdf", "image/png". */
    @Column(name = "file_type", length = 100)
    private String fileType;

    @Column(name = "created_at_utc", nullable = false,
            columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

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
