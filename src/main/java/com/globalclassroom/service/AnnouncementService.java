package com.globalclassroom.service;

import com.globalclassroom.dto.AnnouncementCreateDto;
import com.globalclassroom.dto.AnnouncementCreateResponseDto;
import com.globalclassroom.dto.AnnouncementDto;
import com.globalclassroom.dto.ClassroomStudentDto;
import com.globalclassroom.dto.CommentCreateDto;
import com.globalclassroom.dto.CommentDto;

import java.nio.file.Path;
import java.util.List;

public interface AnnouncementService {
    List<AnnouncementDto> getClassroomAnnouncements(Integer classroomId, Integer viewerUserId);
    AnnouncementCreateResponseDto createAnnouncements(AnnouncementCreateDto dto, Integer userId);
    AnnouncementDto publishAnnouncement(Integer announcementId, Integer userId);
    AnnouncementDto editAnnouncement(Integer announcementId, String content, Integer userId);
    AnnouncementDto moveAnnouncementToTop(Integer announcementId, Integer userId);
    CommentDto addComment(CommentCreateDto dto, Integer userId);
    CommentDto editComment(Integer commentId, String commentText, Integer userId);
    void deleteComment(Integer commentId, Integer userId);
    void deleteAnnouncement(Integer announcementId, Integer userId);
    void reportAbuse(Integer announcementId, String reason, String note, Integer userId);
    List<ClassroomStudentDto> getClassroomStudents(Integer classroomId, Integer requesterUserId);
    AuthorizedAttachmentFile getAuthorizedAttachmentFile(Integer attachmentId, Integer userId);

    record AuthorizedAttachmentFile(String originalFileName, String mimeType, Path filePath) {}
}
