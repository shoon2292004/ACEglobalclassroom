package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class InvitePeopleDto {
    private Integer classroomId;
    private List<String> emails = new ArrayList<>();
}
