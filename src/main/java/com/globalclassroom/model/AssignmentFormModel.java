package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@Getter @Setter @NoArgsConstructor
public class AssignmentFormModel {
    private Integer assignmentId;
    private Integer classroomId;
    private String title;
    private String description;
    private String maxScore;
    private Integer maxAttempts;
    private boolean allowLateSubmission;
    private String dueDateLocal;
    private String dueTimeLocal;
    private boolean assignToAll;
    private List<Integer> selectedStudentIds;
    private List<Integer> targetClassroomIds;
    private String returnTo;
    private List<MultipartFile> files;
    private List<String> attachmentTypes;
    private List<String> attachmentUrls;
    private List<String> attachmentTitles;
    private List<Integer> attachmentIdsToRemove;
}
