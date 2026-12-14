package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class TodoItemDto {
    private Integer assignmentId;
    private Integer classroomId;
    private String className;
    private String title;
    private String dueFormatted;
    private String dueBucket; // NO_DUE_DATE, THIS_WEEK, NEXT_WEEK, LATER
    private String status;
    private String statusLabel;
    private String scoreText;
    private String detailUrl;
}
