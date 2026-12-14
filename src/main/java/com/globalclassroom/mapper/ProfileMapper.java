package com.globalclassroom.mapper;

import com.globalclassroom.dto.ChangePasswordDto;
import com.globalclassroom.dto.ForgotPasswordDto;
import com.globalclassroom.dto.NotificationPreferenceDto;
import com.globalclassroom.dto.ProfileFieldUpdateDto;
import com.globalclassroom.dto.ProfilePageDto;
import com.globalclassroom.dto.ResetPasswordDto;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.entity.UserRole;
import com.globalclassroom.model.ChangePasswordFormModel;
import com.globalclassroom.model.ForgotPasswordFormModel;
import com.globalclassroom.model.NotificationPreferenceFormModel;
import com.globalclassroom.model.ProfileFieldUpdateFormModel;
import com.globalclassroom.model.ResetPasswordFormModel;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProfileMapper {

    private static final DateTimeFormatter MEMBER_SINCE_FORMATTER =
            DateTimeFormatter.ofPattern("MMMM d, yyyy");

    public ProfilePageDto toProfilePageDto(User user, UserPreference pref) {
        if (user == null) return null;
        ProfilePageDto dto = new ProfilePageDto();
        dto.setUserId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setInitials(extractInitials(user.getFullName()));
        dto.setBio(user.getBio() != null ? user.getBio() : "");
        dto.setPhone(user.getPhone() != null ? user.getPhone() : "");

        List<String> roles = new ArrayList<>();
        if (user.getUserRoles() != null) {
            for (UserRole ur : user.getUserRoles()) {
                if (ur.getRole() != null && ur.getRole().getRoleName() != null) {
                    roles.add(ur.getRole().getRoleName().name());
                }
            }
        }
        dto.setRoles(roles);

        String tz = pref != null && pref.getTimezone() != null ? pref.getTimezone() : "Asia/Yangon";
        dto.setTimezone(tz);
        if (user.getCreatedAtUtc() != null) {
            ZoneId zone;
            try {
                zone = ZoneId.of(tz);
            } catch (DateTimeException ex) {
                zone = ZoneId.of("Asia/Yangon");
            }
            dto.setMemberSinceFormatted(MEMBER_SINCE_FORMATTER.withZone(zone).format(user.getCreatedAtUtc()));
        } else {
            dto.setMemberSinceFormatted("—");
        }
        dto.setNotify24h(pref == null || pref.isNotify24h());
        dto.setNotify2h(pref == null || pref.isNotify2h());
        dto.setNotify1h(pref == null || pref.isNotify1h());
        dto.setNotifyOverdue(pref == null || pref.isNotifyOverdue());
        return dto;
    }

    public ProfileFieldUpdateDto toFieldUpdateDto(ProfileFieldUpdateFormModel form) {
        if (form == null) return null;
        ProfileFieldUpdateDto dto = new ProfileFieldUpdateDto();
        dto.setField(form.getField());
        dto.setValue(form.getValue());
        return dto;
    }

    public NotificationPreferenceDto toPreferenceDto(NotificationPreferenceFormModel form) {
        if (form == null) return null;
        NotificationPreferenceDto dto = new NotificationPreferenceDto();
        dto.setNotify24h(form.isNotify24h());
        dto.setNotify2h(form.isNotify2h());
        dto.setNotify1h(form.isNotify1h());
        dto.setNotifyOverdue(form.isNotifyOverdue());
        return dto;
    }

    public NotificationPreferenceDto toPreferenceDto(UserPreference pref) {
        NotificationPreferenceDto dto = new NotificationPreferenceDto();
        dto.setNotify24h(pref == null || pref.isNotify24h());
        dto.setNotify2h(pref == null || pref.isNotify2h());
        dto.setNotify1h(pref == null || pref.isNotify1h());
        dto.setNotifyOverdue(pref == null || pref.isNotifyOverdue());
        return dto;
    }

    public ChangePasswordDto toChangePasswordDto(ChangePasswordFormModel form) {
        if (form == null) return null;
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setCurrentPassword(form.getCurrentPassword());
        dto.setNewPassword(form.getNewPassword());
        dto.setConfirmPassword(form.getConfirmPassword());
        return dto;
    }

    public ForgotPasswordDto toForgotPasswordDto(ForgotPasswordFormModel form) {
        if (form == null) return null;
        ForgotPasswordDto dto = new ForgotPasswordDto();
        dto.setEmail(form.getEmail());
        return dto;
    }

    public ResetPasswordDto toResetPasswordDto(ResetPasswordFormModel form) {
        if (form == null) return null;
        ResetPasswordDto dto = new ResetPasswordDto();
        dto.setToken(form.getToken());
        dto.setNewPassword(form.getNewPassword());
        dto.setConfirmPassword(form.getConfirmPassword());
        return dto;
    }

    private String extractInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) return "U";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
