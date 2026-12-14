package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class NotificationFeedDto {
    private long unreadCount;
    private long reportAbuseCount;
    private boolean classOwner;
    private List<NotificationItemDto> items;
}
