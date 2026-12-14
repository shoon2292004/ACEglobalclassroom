package com.globalclassroom.repository;

import com.globalclassroom.entity.Announcement;
import com.globalclassroom.entity.AnnouncementAttachment;
import com.globalclassroom.entity.AnnouncementComment;
import com.globalclassroom.entity.AnnouncementRecipient;

import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository {
    List<Announcement> findPublishedByClassroomId(Integer classroomId);
    List<Announcement> findVisibleByClassroomId(Integer classroomId, Integer userId, boolean isTeacherOrOwner);
    List<AnnouncementComment> findCommentsByAnnouncementIds(List<Integer> announcementIds);
    List<AnnouncementAttachment> findAttachmentsByAnnouncementIds(List<Integer> announcementIds);
    List<AnnouncementRecipient> findRecipientsByAnnouncementIds(List<Integer> announcementIds);
    Optional<AnnouncementAttachment> findAttachmentById(Integer attachmentId);
    boolean isRecipient(Integer announcementId, Integer userId);
    Announcement findById(Integer id);
    AnnouncementComment findCommentById(Integer commentId);
    void save(Announcement announcement);
    void delete(Announcement announcement);
    void saveComment(AnnouncementComment comment);
    void deleteComment(AnnouncementComment comment);
}
