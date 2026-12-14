package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class MaterialFormModel {
    private Integer materialId;
    private Integer classroomId;
    private String title;
    private String description;
    private String sourceType;
    private String externalUrl;
    private MultipartFile file;
    private List<MultipartFile> files;
    private List<String> attachmentTypes;
    private List<String> attachmentUrls;
    private List<String> attachmentTitles;
}
