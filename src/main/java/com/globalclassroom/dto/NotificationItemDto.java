package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class NotificationItemDto {
    private Integer id;
    private String notificationType;
    private String title;
    private String message;
    private String targetUrl;
    private String peopleUrl;
    private boolean read;
    private String relativeTime;
    private String createdAtFormatted;
}
