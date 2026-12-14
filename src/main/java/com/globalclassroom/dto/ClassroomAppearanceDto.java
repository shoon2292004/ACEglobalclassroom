package com.globalclassroom.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ClassroomAppearanceDto {
    private Integer classroomId;
    private String bannerTheme;
    private String bannerImageUrl;
    private boolean success;
}
