package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class StudentRequestDto {
    private Integer assignmentId;
    private String requestType;
    private String reason;
    private String proposedDueDateLocal;
    private String proposedDueTimeLocal;
}
