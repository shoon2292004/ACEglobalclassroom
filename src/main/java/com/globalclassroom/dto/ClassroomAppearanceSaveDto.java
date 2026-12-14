package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter @Setter @NoArgsConstructor
public class ClassroomAppearanceSaveDto {
    private Integer classroomId;
    private String bannerTheme;
    private String presetImageUrl;
    private MultipartFile bannerFile;
    private boolean clearImage;
}
