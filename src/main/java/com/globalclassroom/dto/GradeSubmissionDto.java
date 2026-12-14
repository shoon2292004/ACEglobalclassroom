package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class GradeSubmissionDto {
    private Integer recordId;
    private Integer assignmentId;
    private String pointsEarned;
    private String gradeFeedback;
}
