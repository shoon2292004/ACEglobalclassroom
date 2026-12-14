package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomEditDto {
    private Integer classroomId;
    private String className;
    private String section;
    private String subject;
    private String room;
}
