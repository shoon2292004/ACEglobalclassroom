package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class StudentRequestFormModel {
    private Integer assignmentId;
    private String requestType;
    private String reason;
    private String proposedDueDateLocal;
    private String proposedDueTimeLocal;
}
