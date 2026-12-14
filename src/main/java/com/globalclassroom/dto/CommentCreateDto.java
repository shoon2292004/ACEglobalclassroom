package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class CommentCreateDto {
    private Integer classroomId;
    private Integer announcementId;
    private Integer parentId;
    private String commentText;
}
