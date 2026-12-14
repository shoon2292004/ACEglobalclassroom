package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class PersonMemberDto {
    private Integer memberId;
    private Integer userId;
    private String fullName;
    private String email;
    private String initial;
    private String role;      // OWNER, TEACHER, STUDENT
    private String roleLabel; // Teacher, Co-teacher, Student
    private boolean muted;
}
