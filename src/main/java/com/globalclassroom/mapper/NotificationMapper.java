package com.globalclassroom.mapper;

import com.globalclassroom.dto.NotificationFeedDto;
import com.globalclassroom.dto.NotificationItemDto;
import com.globalclassroom.entity.Notification;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class NotificationMapper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a");

    public NotificationItemDto toItemDto(Notification n, ZoneId userZone) {
        if (n == null) return null;
        ZoneId zone = userZone != null ? userZone : ZoneId.of("Asia/Yangon");

        NotificationItemDto dto = new NotificationItemDto();
        dto.setId(n.getId());
        dto.setNotificationType(n.getNotificationType());
        dto.setTitle(n.getTitle());
        dto.setMessage(n.getMessage());
        dto.setRead(Boolean.TRUE.equals(n.getIsRead()));
        dto.setTargetUrl(resolveTargetUrl(n));
        if ("REPORT_ABUSE".equalsIgnoreCase(n.getNotificationType())
                && n.getClassroom() != null && n.getClassroom().getId() != null) {
            dto.setPeopleUrl("/classroom/people?id=" + n.getClassroom().getId());
        }

        Instant created = n.getCreatedAtUtc() != null ? n.getCreatedAtUtc() : Instant.now();
        dto.setRelativeTime(formatRelativeTime(created));
        dto.setCreatedAtFormatted(DATE_TIME_FORMATTER.withZone(zone).format(created));
        return dto;
    }

    public NotificationFeedDto toFeedDto(long unreadCount,
                                         long reportAbuseCount,
                                         boolean classOwner,
                                         List<NotificationItemDto> items) {
        NotificationFeedDto dto = new NotificationFeedDto();
        dto.setUnreadCount(unreadCount);
        dto.setReportAbuseCount(reportAbuseCount);
        dto.setClassOwner(classOwner);
        dto.setItems(items);
        return dto;
    }

    private String resolveTargetUrl(Notification n) {
        String type = n.getNotificationType() != null ? n.getNotificationType().toUpperCase() : "";
        if ("REMOVED_FROM_CLASS".equals(type) || "CLASSROOM_DELETED".equals(type)) {
            return "/dashboard";
        }
        if (n.getAssignment() != null && n.getAssignment().getId() != null) {
            String base = "/assignment/detail?id=" + n.getAssignment().getId();
            if ("ASSIGNMENT_SUBMITTED".equals(type) || "EXTENSION_REQUESTED".equals(type)) {
                String actorName = extractFirstBoldSegment(n.getMessage());
                if (actorName != null && !actorName.isBlank()) {
                    return base + "&studentName=" + URLEncoder.encode(actorName, StandardCharsets.UTF_8);
                }
            }
            return base;
        }
        if (n.getClassroom() != null && n.getClassroom().getId() != null) {
            Integer cid = n.getClassroom().getId();
            return switch (type) {
                case "REPORT_ABUSE" -> (n.getAnnouncement() != null && n.getAnnouncement().getId() != null)
                        ? "/classroom/stream?id=" + cid + "#post-" + n.getAnnouncement().getId()
                        : "/classroom/stream?id=" + cid;
                case "REPORT_CARD_PUBLISHED" -> "/classroom/reportcard?id=" + cid;
                case "OWNERSHIP_TRANSFERRED", "INVITATION_ACCEPTED", "MEMBER_JOINED" -> "/classroom/people?id=" + cid;
                case "GRADE_POSTED" -> "/classroom/grades?id=" + cid;
                case "MATERIAL_CREATED" -> "/classroom/classwork?id=" + cid;
                default -> "/classroom/stream?id=" + cid;
            };
        }
        return "/dashboard";
    }

    private String formatRelativeTime(Instant created) {
        long seconds = Math.max(0L, Duration.between(created, Instant.now()).getSeconds());
        if (seconds < 60) {
            return "Just now";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes == 1 ? "1 min ago" : minutes + " mins ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours == 1 ? "1 hour ago" : hours + " hours ago";
        }
        long days = hours / 24;
        if (days < 7) {
            return days == 1 ? "1 day ago" : days + " days ago";
        }
        long weeks = days / 7;
        return weeks == 1 ? "1 week ago" : weeks + " weeks ago";
    }

    private String extractFirstBoldSegment(String message) {
        if (message == null) return null;
        int start = message.indexOf("**");
        if (start < 0) return null;
        int end = message.indexOf("**", start + 2);
        if (end <= start + 2) return null;
        return message.substring(start + 2, end).trim();
    }
}
