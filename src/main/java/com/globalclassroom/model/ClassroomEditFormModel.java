package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomEditFormModel {
    private Integer classroomId;
    private String className;
    private String section;
    private String subject;
    private String room;
}
