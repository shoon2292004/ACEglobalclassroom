package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class AnnouncementAttachmentDto {
    private Integer id;
    private String attachmentType; // YOUTUBE, FILE, LINK
    private String title;
    private String url;
    private String originalFileName;
    private String mimeType;
    private Long fileSizeBytes;
    private String fileSizeFormatted;
    private String youtubeVideoId;
    private String downloadUrl;
}
