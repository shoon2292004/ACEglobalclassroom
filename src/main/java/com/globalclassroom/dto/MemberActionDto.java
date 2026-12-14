package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class MemberActionDto {
    private Integer classroomId;
    private Integer memberId;
    private List<Integer> memberIds = new ArrayList<>();
    private Integer invitationId;
    private Boolean muted;
}
