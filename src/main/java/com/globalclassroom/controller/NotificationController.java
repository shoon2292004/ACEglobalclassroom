package com.globalclassroom.controller;

import com.globalclassroom.dto.ApiStatusDto;
import com.globalclassroom.dto.NotificationFeedDto;
import com.globalclassroom.dto.NotificationUnreadDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.service.DashboardService;
import com.globalclassroom.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final DashboardService dashboardService;

    @Autowired
    public NotificationController(NotificationService notificationService,
                                  DashboardService dashboardService) {
        this.notificationService = notificationService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/notifications")
    public String showNotificationsPage(HttpSession session, Model model) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }

        Long userLongId = userId.longValue();
        NotificationFeedDto feed = notificationService.getUserNotifications(userId, 100);

        model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
        model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
        model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
        model.addAttribute("activePage", "notifications");
        model.addAttribute("feed", feed);

        return "notifications/list";
    }

    @GetMapping(value = "/notifications/feed", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> getNotificationFeed(
            @RequestParam(value = "limit", required = false, defaultValue = "6") int limit,
            HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        int safeLimit = Math.max(1, Math.min(limit, 100));
        NotificationFeedDto feed = notificationService.getUserNotifications(userId, safeLimit);
        return ResponseEntity.ok(feed);
    }

    @GetMapping(value = "/api/notifications/unread-count", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> getUnreadSummary(HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        NotificationUnreadDto summary = notificationService.getUnreadSummary(userId);
        return ResponseEntity.ok(summary);
    }

    @PostMapping(value = "/notifications/{id}/read", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> markNotificationRead(@PathVariable("id") Integer notificationId, HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        notificationService.markAsRead(notificationId, userId);
        return ResponseEntity.ok(ApiStatusDto.ok());
    }

    @PostMapping(value = "/notifications/{id}/unread", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> markNotificationUnread(@PathVariable("id") Integer notificationId, HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        notificationService.markAsUnread(notificationId, userId);
        return ResponseEntity.ok(ApiStatusDto.ok());
    }

    @PostMapping(value = "/notifications/read-all", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> markAllNotificationsRead(HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiStatusDto.ok());
    }

    @PostMapping(value = "/notifications/{id}/delete", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> deleteNotification(@PathVariable("id") Integer notificationId, HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        notificationService.deleteNotification(notificationId, userId);
        return ResponseEntity.ok(ApiStatusDto.ok());
    }

    @PostMapping(value = "/notifications/clear-read", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> clearReadNotifications(HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        notificationService.clearReadNotifications(userId);
        return ResponseEntity.ok(ApiStatusDto.ok("Read notifications cleared."));
    }

    @PostMapping(value = "/notifications/clear-all", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> clearAllNotifications(HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired."));
        }
        notificationService.clearAllNotifications(userId);
        return ResponseEntity.ok(ApiStatusDto.ok("All notifications cleared."));
    }

    private Integer extractUserId(HttpSession session) {
        if (session == null) return null;
        Object userObj = session.getAttribute("loggedInUser");
        if (userObj instanceof UserResponseDto dto) {
            return dto.getId();
        }
        return null;
    }
}
