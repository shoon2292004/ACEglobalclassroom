package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomStudentDto {
    private Integer id;
    private String fullName;
    private String email;
    private String initial;
}
