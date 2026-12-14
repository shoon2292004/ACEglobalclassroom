package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter @Setter @NoArgsConstructor
public class ClassroomAppearanceFormModel {
    private Integer classroomId;
    private String bannerTheme;
    private String presetImageUrl;
    private MultipartFile bannerFile;
    private boolean clearImage;
}
