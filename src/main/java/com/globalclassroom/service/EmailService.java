package com.globalclassroom.service;

import com.globalclassroom.entity.ClassroomMemberRole;

public interface EmailService {

    void sendInvitationEmail(
            String recipientEmail,
            String inviterName,
            String inviterEmail,
            String className,
            String section,
            ClassroomMemberRole invitedRole,
            String rawToken
    );

    void sendPasswordResetEmail(
            String recipientEmail,
            String recipientName,
            String rawToken
    );
}
