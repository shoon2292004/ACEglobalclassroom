package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class RequestReviewFormModel {
    private Integer recordId;
    private Integer assignmentId;
    private String decision;
    private String extendedDueDateLocal;
    private String extendedDueTimeLocal;
}
