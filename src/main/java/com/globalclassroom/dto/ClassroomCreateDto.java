package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomCreateDto {
    private String title;
    private String section;
    private String courseCode;
    private String bannerTheme;
}
