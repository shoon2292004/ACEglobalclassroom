package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class PendingInvitationDto {
    private Integer id;
    private String email;
    private String invitedRole; // TEACHER, STUDENT
    private String roleLabel;   // Co-teacher, Student
    private Integer invitedById;
    private boolean canManage;
    private String createdAtFormatted;
}
