package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;

@Getter @Setter @NoArgsConstructor
public class AnnouncementDto {
    private Integer id;
    private Integer classroomId;
    private Integer authorId;
    private String authorName;
    private String authorInitial;
    private String authorRole;
    private String authorRoleLabel;
    private boolean instructorPost;
    private String title;
    private String content;
    private String status;
    private boolean targetAllStudents = true;
    private int recipientCount;
    private List<String> recipientNames = new ArrayList<>();
    private String createdAtFormatted;
    @JsonSerialize(using = InstantIsoSerializer.class)
    private Instant createdAt;
    private int commentCount;
    private List<CommentDto> comments = new ArrayList<>();
    private List<AnnouncementAttachmentDto> attachments = new ArrayList<>();
}
