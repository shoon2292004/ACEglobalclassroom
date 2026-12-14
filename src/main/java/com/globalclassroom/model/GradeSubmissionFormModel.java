package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class GradeSubmissionFormModel {
    private Integer recordId;
    private Integer assignmentId;
    private String pointsEarned;
    private String gradeFeedback;
}
