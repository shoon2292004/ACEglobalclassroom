package com.globalclassroom.controller;

import com.globalclassroom.dto.ApiStatusDto;
import com.globalclassroom.dto.ChangePasswordDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.NotificationPreferenceDto;
import com.globalclassroom.dto.ProfileFieldUpdateDto;
import com.globalclassroom.dto.ProfilePageDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.mapper.ProfileMapper;
import com.globalclassroom.model.ChangePasswordFormModel;
import com.globalclassroom.model.NotificationPreferenceFormModel;
import com.globalclassroom.model.ProfileFieldUpdateFormModel;
import com.globalclassroom.service.DashboardService;
import com.globalclassroom.service.NotificationService;
import com.globalclassroom.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final List<String> COMMON_TIMEZONES = List.of(
            "Asia/Yangon",
            "Asia/Bangkok",
            "Asia/Singapore",
            "Asia/Kuala_Lumpur",
            "Asia/Tokyo",
            "Asia/Seoul",
            "Asia/Kolkata",
            "UTC",
            "Europe/London",
            "Europe/Berlin",
            "America/New_York",
            "America/Chicago",
            "America/Los_Angeles",
            "Australia/Sydney"
    );

    private final ProfileService profileService;
    private final DashboardService dashboardService;
    private final NotificationService notificationService;
    private final ProfileMapper profileMapper;

    @Autowired
    public ProfileController(ProfileService profileService,
                             DashboardService dashboardService,
                             NotificationService notificationService,
                             ProfileMapper profileMapper) {
        this.profileService = profileService;
        this.dashboardService = dashboardService;
        this.notificationService = notificationService;
        this.profileMapper = profileMapper;
    }

    @GetMapping
    public String showProfilePage(HttpSession session, Model model) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }

        Long userLongId = userId.longValue();
        ProfilePageDto profile = profileService.getProfilePage(userId);
        List<ClassroomCardDto> teachingClasses = dashboardService.getTeachingClasses(userLongId);
        List<ClassroomCardDto> enrolledClasses = dashboardService.getEnrolledClasses(userLongId);

        model.addAttribute("teachingClasses", teachingClasses);
        model.addAttribute("enrolledClasses", enrolledClasses);
        model.addAttribute("teachingCount", teachingClasses.size());
        model.addAttribute("enrolledCount", enrolledClasses.size());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadSummary(userId).getUnreadCount());
        model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
        model.addAttribute("activePage", "profile");
        model.addAttribute("profile", profile);
        model.addAttribute("availableTimezones", COMMON_TIMEZONES);

        return "profile/profile";
    }

    @PostMapping(value = "/update-field", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> updateSingleField(@ModelAttribute ProfileFieldUpdateFormModel form, HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired. Please sign in again."));
        }
        try {
            ProfileFieldUpdateDto dto = profileMapper.toFieldUpdateDto(form);
            ProfilePageDto updated = profileService.updateSingleField(userId, dto);

            Object sessionUser = session.getAttribute("loggedInUser");
            if (sessionUser instanceof UserResponseDto userDto) {
                userDto.setFullName(updated.getFullName());
                userDto.setTimezone(updated.getTimezone());
            }
            if (updated.getTimezone() != null) {
                session.setAttribute("userTimezone", updated.getTimezone());
            }

            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
        }
    }

    @PostMapping(value = "/preferences/notifications", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> updateNotificationPreferences(@ModelAttribute NotificationPreferenceFormModel form,
                                                           HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired. Please sign in again."));
        }
        try {
            NotificationPreferenceDto dto = profileMapper.toPreferenceDto(form);
            NotificationPreferenceDto saved = profileService.updateNotificationPreferences(userId, dto);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
        }
    }

    @PostMapping(value = "/change-password", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<?> changePassword(@ModelAttribute ChangePasswordFormModel form, HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiStatusDto.error("Session expired. Please sign in again."));
        }
        try {
            ChangePasswordDto dto = profileMapper.toChangePasswordDto(form);
            profileService.changePassword(userId, dto);
            return ResponseEntity.ok(ApiStatusDto.ok("Password updated successfully."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ApiStatusDto.error(ex.getMessage()));
        }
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
