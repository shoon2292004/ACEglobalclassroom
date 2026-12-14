package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomStreamDto {
    private Integer id;
    private String className;
    private String section;
    private String subject;
    private String classCode;
    private String bannerTheme;
    private String bannerImageUrl;
    private Integer teacherId;
    private String teacherFullName;
    private String teacherInitial;
    private String currentMemberRole;
    private boolean teacherOrOwner;
    private boolean student;
    private boolean mutedStudent;
}
