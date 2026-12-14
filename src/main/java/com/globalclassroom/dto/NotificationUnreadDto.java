package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class NotificationUnreadDto {
    private long unreadCount;
    private NotificationItemDto latestNotification;
}
