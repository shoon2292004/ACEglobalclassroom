package com.globalclassroom.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Maps to table: announcement_attachments
 */
@Entity
@Table(name = "announcement_attachments")
@Getter @Setter @NoArgsConstructor
public class AnnouncementAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "announcement_id", nullable = false)
    private Announcement announcement;

    @Enumerated(EnumType.STRING)
    @Column(name = "attachment_type", nullable = false, length = 20)
    private AnnouncementAttachmentType attachmentType;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "url", length = 1000)
    private String url;

    @Column(name = "original_file_name", length = 255)
    private String originalFileName;

    @Column(name = "stored_file_name", length = 255)
    private String storedFileName;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "mime_type", length = 150)
    private String mimeType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "youtube_video_id", length = 32)
    private String youtubeVideoId;

    @Column(name = "created_at_utc", nullable = false, columnDefinition = "DATETIME(6)")
    private Instant createdAtUtc;

    @PrePersist
    protected void onCreate() {
        if (this.createdAtUtc == null) {
            this.createdAtUtc = Instant.now();
        }
    }
}
