package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class InviteCandidateDto {
    private Integer userId;
    private String fullName;
    private String email;
    private String initials;
    private boolean registered;
    private boolean alreadyMember;
    private boolean alreadyInvited;
    private boolean validEmailFormat;
    private boolean mxValid;
    private String statusNote;
}
