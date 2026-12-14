package com.globalclassroom.service;

import com.globalclassroom.dto.NotificationFeedDto;
import com.globalclassroom.dto.NotificationUnreadDto;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.User;

import java.util.List;

public interface NotificationService {

    NotificationFeedDto getUserNotifications(Integer userId, int limit);

    NotificationUnreadDto getUnreadSummary(Integer userId);

    void markAsRead(Integer notificationId, Integer userId);

    void markAsUnread(Integer notificationId, Integer userId);

    void markAllAsRead(Integer userId);

    void deleteNotification(Integer notificationId, Integer userId);

    int clearReadNotifications(Integer userId);

    int clearAllNotifications(Integer userId);

    void notifyUser(Integer userId,
                    Integer classroomId,
                    Integer announcementId,
                    Integer assignmentsId,
                    String type,
                    String title,
                    String message,
                    String linkUrl);

    void notifyUsers(List<Integer> userIds,
                     Integer classroomId,
                     Integer announcementId,
                     Integer assignmentsId,
                     String type,
                     String title,
                     String message,
                     String linkUrl);

    void upsertAssignmentNotification(Integer userId,
                                      Integer classroomId,
                                      Integer assignmentsId,
                                      String type,
                                      String title,
                                      String message);

    void notifyReportCardPublished(Integer studentId,
                                   Integer classroomId,
                                   String className,
                                   String periodTitle);

    void notifyReportCardRepublished(Integer studentId,
                                     Integer classroomId,
                                     String className,
                                     String periodTitle);

    void notifyClassroomMembers(Integer classroomId,
                                Integer actorUserId,
                                String notificationType,
                                String title,
                                String message,
                                Integer announcementId,
                                Integer assignmentId);

    void notifySpecificUsers(List<User> recipients,
                             Classroom classroom,
                             String notificationType,
                             String title,
                             String message,
                             Integer announcementId,
                             Integer assignmentId);

    void processAssignmentDeadlineReminders();
}
