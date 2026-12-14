package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class InviteAcceptDto {
    private String token;
    private boolean valid;
    private String errorMessage;

    private Integer classroomId;
    private String className;
    private String section;
    private String subject;
    private String bannerTheme;
    private String bannerImageUrl;

    private String inviterName;
    private String inviterEmail;
    private String inviterInitial;

    private String invitedEmail;
    private String invitedRole; // TEACHER | STUDENT
    private boolean coTeacherInvite;

    private String signedInName;
    private String signedInEmail;
    private String signedInInitial;
    private boolean emailMatches;
}
