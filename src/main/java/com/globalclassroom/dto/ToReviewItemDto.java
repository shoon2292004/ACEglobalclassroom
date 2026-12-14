package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ToReviewItemDto {
    private Integer assignmentId;
    private Integer classroomId;
    private String className;
    private String title;
    private String dueFormatted;
    private long turnedInCount;
    private long notSubmittedCount;
    private long gradedCount;
    private long pendingRequestCount;
    private boolean fullyReviewed;
    private String detailUrl;
}
