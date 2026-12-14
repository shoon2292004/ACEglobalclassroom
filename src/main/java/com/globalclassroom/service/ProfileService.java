package com.globalclassroom.service;

import com.globalclassroom.dto.ChangePasswordDto;
import com.globalclassroom.dto.ForgotPasswordDto;
import com.globalclassroom.dto.NotificationPreferenceDto;
import com.globalclassroom.dto.ProfileFieldUpdateDto;
import com.globalclassroom.dto.ProfilePageDto;
import com.globalclassroom.dto.ResetPasswordDto;

public interface ProfileService {

    ProfilePageDto getProfilePage(Integer userId);

    ProfilePageDto updateSingleField(Integer userId, ProfileFieldUpdateDto dto);

    NotificationPreferenceDto updateNotificationPreferences(Integer userId, NotificationPreferenceDto dto);

    void changePassword(Integer userId, ChangePasswordDto dto);

    void requestPasswordReset(ForgotPasswordDto dto);

    boolean isResetTokenValid(String rawToken);

    long getResetTokenRemainingSeconds(String rawToken);

    void resetPassword(ResetPasswordDto dto);
}
