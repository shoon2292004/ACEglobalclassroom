package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomCreateFormModel {
    private String title;
    private String section;
    private String courseCode;
    private String bannerTheme;
}
