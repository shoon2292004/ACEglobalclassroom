package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class InviteResultDto {
    private boolean success;
    private int invitedCount;
    private List<String> skippedMessages = new ArrayList<>();
    private List<PendingInvitationDto> invitations = new ArrayList<>();
    private String error;
}
