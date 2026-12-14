package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class SubmissionFormModel {
    private Integer assignmentId;
    private String submissionText;
    private MultipartFile file;
    private List<MultipartFile> files;
}
