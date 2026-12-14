package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class CalendarEventDto {
    private Integer assignmentId;
    private Integer classroomId;
    private String className;
    private String bannerTheme;
    private String title;
    private String dueDateLocal;
    private String dueTimeFormatted;
    private String dueFormatted;
    private String roleLabel;
    private String status;
    private String statusLabel;
    private String detailUrl;
}
