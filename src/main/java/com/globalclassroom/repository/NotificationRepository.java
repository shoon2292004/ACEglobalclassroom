package com.globalclassroom.repository;

import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.Notification;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository {

    List<Notification> findRecentByUserId(Integer userId, int limit);

    long countUnreadByUserId(Integer userId);

    Optional<Notification> findByIdAndUserId(Integer id, Integer userId);

    int markAllAsReadByUserId(Integer userId, Instant readAt);

    int deleteByIdAndUserId(Integer id, Integer userId);

    int deleteReadByUserId(Integer userId);

    int deleteAllByUserId(Integer userId);

    boolean existsByUserAssignmentAndType(Integer userId, Integer assignmentId, String notificationType);

    boolean existsActiveAbuseReport(Integer ownerUserId, Integer announcementId, String reporterMessagePrefix);

    int unlinkAnnouncement(Integer announcementId);

    Optional<Notification> findByUserAssignmentAndType(Integer userId, Integer assignmentId, String notificationType);

    void save(Notification notification);

    List<Assignment> findAssignmentsWithDueDates();

    Optional<Assignment> findAssignmentById(Integer assignmentId);

    boolean hasStudentSubmitted(Integer assignmentId, Integer studentId);
}
