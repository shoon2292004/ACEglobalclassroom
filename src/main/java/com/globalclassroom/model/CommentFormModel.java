package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class CommentFormModel {
    private Integer classroomId;
    private Integer announcementId;
    private Integer parentId; // Null = Top Comment, Value ပါရင် = Reply
    private String commentText;
}