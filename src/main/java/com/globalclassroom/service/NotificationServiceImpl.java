package com.globalclassroom.service;

import com.globalclassroom.dto.NotificationFeedDto;
import com.globalclassroom.dto.NotificationItemDto;
import com.globalclassroom.dto.NotificationUnreadDto;
import com.globalclassroom.entity.Announcement;
import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.Notification;
import com.globalclassroom.entity.RecordStatus;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.mapper.NotificationMapper;
import com.globalclassroom.repository.AnnouncementRepository;
import com.globalclassroom.repository.AssignmentRepository;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.NotificationRepository;
import com.globalclassroom.repository.UserPreferenceRepository;
import com.globalclassroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Yangon");
    private static final DateTimeFormatter DUE_TIME_FORMATTER = DateTimeFormatter.ofPattern("MMM d 'at' h:mm a");

    private final NotificationRepository notificationRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final ClassroomMemberRepository classroomMemberRepository;
    private final ClassroomRepository classroomRepository;
    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final NotificationMapper notificationMapper;

    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserPreferenceRepository userPreferenceRepository,
                                   ClassroomMemberRepository classroomMemberRepository,
                                   ClassroomRepository classroomRepository,
                                   AnnouncementRepository announcementRepository,
                                   UserRepository userRepository,
                                   AssignmentRepository assignmentRepository,
                                   NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.classroomMemberRepository = classroomMemberRepository;
        this.classroomRepository = classroomRepository;
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationFeedDto getUserNotifications(Integer userId, int limit) {
        if (userId == null) {
            return notificationMapper.toFeedDto(0L, 0L, false, List.of());
        }
        ZoneId userZone = resolveUserZone(userId);
        List<Notification> recent = notificationRepository.findRecentByUserId(userId, limit);
        long unreadCount = notificationRepository.countUnreadByUserId(userId);
        boolean classOwner = !classroomMemberRepository
                .findByUserIdAndRoleEnums(userId.longValue(), List.of(ClassroomMemberRole.OWNER))
                .isEmpty();

        List<NotificationItemDto> items = new ArrayList<>(recent.size());
        long reportAbuseCount = 0L;
        for (Notification n : recent) {
            NotificationItemDto dto = notificationMapper.toItemDto(n, userZone);
            if ("REPORT_ABUSE".equalsIgnoreCase(dto.getNotificationType())) {
                reportAbuseCount++;
            }
            items.add(dto);
        }
        return notificationMapper.toFeedDto(unreadCount, reportAbuseCount, classOwner, items);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationUnreadDto getUnreadSummary(Integer userId) {
        NotificationUnreadDto summary = new NotificationUnreadDto();
        if (userId == null) {
            summary.setUnreadCount(0L);
            return summary;
        }
        long unreadCount = notificationRepository.countUnreadByUserId(userId);
        summary.setUnreadCount(unreadCount);

        List<Notification> latest = notificationRepository.findRecentByUserId(userId, 1);
        if (!latest.isEmpty()) {
            summary.setLatestNotification(notificationMapper.toItemDto(latest.get(0), resolveUserZone(userId)));
        }
        return summary;
    }

    @Override
    public void markAsRead(Integer notificationId, Integer userId) {
        if (notificationId == null || userId == null) return;
        notificationRepository.findByIdAndUserId(notificationId, userId).ifPresent(n -> {
            if (!Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(true);
                n.setReadAtUtc(Instant.now());
                notificationRepository.save(n);
            }
        });
    }

    @Override
    public void markAsUnread(Integer notificationId, Integer userId) {
        if (notificationId == null || userId == null) return;
        notificationRepository.findByIdAndUserId(notificationId, userId).ifPresent(n -> {
            if (Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(false);
                n.setReadAtUtc(null);
                notificationRepository.save(n);
            }
        });
    }

    @Override
    public void markAllAsRead(Integer userId) {
        if (userId == null) return;
        notificationRepository.markAllAsReadByUserId(userId, Instant.now());
    }

    @Override
    public void deleteNotification(Integer notificationId, Integer userId) {
        if (notificationId == null || userId == null) return;
        notificationRepository.deleteByIdAndUserId(notificationId, userId);
    }

    @Override
    public int clearReadNotifications(Integer userId) {
        if (userId == null) return 0;
        return notificationRepository.deleteReadByUserId(userId);
    }

    @Override
    public int clearAllNotifications(Integer userId) {
        if (userId == null) return 0;
        return notificationRepository.deleteAllByUserId(userId);
    }

    @Override
    public void notifyUser(Integer userId,
                           Integer classroomId,
                           Integer announcementId,
                           Integer assignmentsId,
                           String type,
                           String title,
                           String message,
                           String linkUrl) {
        if (userId == null) return;
        notifyUsers(List.of(userId), classroomId, announcementId, assignmentsId, type, title, message, linkUrl);
    }

    @Override
    public void notifyUsers(List<Integer> userIds,
                            Integer classroomId,
                            Integer announcementId,
                            Integer assignmentsId,
                            String type,
                            String title,
                            String message,
                            String linkUrl) {
        if (userIds == null || userIds.isEmpty()) return;

        Classroom classroom = classroomId != null ? classroomRepository.findById(classroomId.longValue()).orElse(null) : null;
        Announcement announcement = announcementId != null ? announcementRepository.findById(announcementId) : null;
        Assignment assignment = assignmentsId != null ? notificationRepository.findAssignmentById(assignmentsId).orElse(null) : null;
        String safeType = (type != null && !type.isBlank()) ? type.trim() : "ANNOUNCEMENT";
        String safeTitle = (title != null && !title.isBlank()) ? title.trim() : "Classroom Update";
        String safeMessage = message != null ? message : "";

        for (Integer recipientId : userIds) {
            if (recipientId == null) continue;
            if (assignmentsId != null && isDeadlineReminderType(safeType)
                    && notificationRepository.existsByUserAssignmentAndType(recipientId, assignmentsId, safeType)) {
                continue;
            }
            User recipient = userRepository.findById(recipientId).orElse(null);
            if (recipient == null) continue;

            Notification n = new Notification();
            n.setUser(recipient);
            n.setClassroom(classroom);
            n.setAnnouncement(announcement);
            n.setAssignment(assignment);
            n.setNotificationType(safeType);
            n.setTitle(safeTitle);
            n.setMessage(safeMessage);
            n.setIsRead(false);
            notificationRepository.save(n);
        }
    }

    @Override
    public void upsertAssignmentNotification(Integer userId,
                                             Integer classroomId,
                                             Integer assignmentsId,
                                             String type,
                                             String title,
                                             String message) {
        if (userId == null || assignmentsId == null) return;
        String safeType = (type != null && !type.isBlank()) ? type.trim() : "GRADE_POSTED";
        String safeTitle = (title != null && !title.isBlank()) ? title.trim() : "Classroom Update";
        String safeMessage = message != null ? message : "";

        Notification existing = notificationRepository
                .findByUserAssignmentAndType(userId, assignmentsId, safeType)
                .orElse(null);

        Instant now = Instant.now();
        if (existing != null) {
            existing.setTitle(safeTitle);
            existing.setMessage(safeMessage);
            existing.setIsRead(false);
            existing.setReadAtUtc(null);
            existing.setCreatedAtUtc(now);
            notificationRepository.save(existing);
            return;
        }

        User recipient = userRepository.findById(userId).orElse(null);
        if (recipient == null) return;
        Classroom classroom = classroomId != null ? classroomRepository.findById(classroomId.longValue()).orElse(null) : null;
        Assignment assignment = notificationRepository.findAssignmentById(assignmentsId).orElse(null);

        Notification n = new Notification();
        n.setUser(recipient);
        n.setClassroom(classroom);
        n.setAssignment(assignment);
        n.setNotificationType(safeType);
        n.setTitle(safeTitle);
        n.setMessage(safeMessage);
        n.setIsRead(false);
        n.setCreatedAtUtc(now);
        notificationRepository.save(n);
    }

    @Override
    public void notifyReportCardPublished(Integer studentId,
                                          Integer classroomId,
                                          String className,
                                          String periodTitle) {
        if (studentId == null || classroomId == null) return;
        String safeClass = (className != null && !className.isBlank()) ? className : "your class";
        String safePeriod = (periodTitle != null && !periodTitle.isBlank()) ? periodTitle : "this term";
        notifyUser(
                studentId,
                classroomId,
                null,
                null,
                "REPORT_CARD_PUBLISHED",
                "Report card published",
                "Your report card for **" + safePeriod + "** in **" + safeClass + "** is now available.",
                "/classroom/reportcard?id=" + classroomId
        );
    }

    @Override
    public void notifyReportCardRepublished(Integer studentId,
                                            Integer classroomId,
                                            String className,
                                            String periodTitle) {
        if (studentId == null || classroomId == null) return;
        String safeClass = (className != null && !className.isBlank()) ? className : "your class";
        String safePeriod = (periodTitle != null && !periodTitle.isBlank()) ? periodTitle : "this term";
        notifyUser(studentId, classroomId, null, null,
                "REPORT_CARD_PUBLISHED",
                "Report card updated",
                "Your report card for **" + safePeriod + "** in **" + safeClass + "** has been updated and is available.",
                "/classroom/reportcard?id=" + classroomId);
    }

    private boolean isDeadlineReminderType(String type) {
        return type.startsWith("ASSIGNMENT_DUE_")
                || "REMINDER_1H".equals(type)
                || "ASSIGNMENT_OVERDUE".equals(type);
    }

    @Override
    public void notifyClassroomMembers(Integer classroomId,
                                       Integer actorUserId,
                                       String notificationType,
                                       String title,
                                       String message,
                                       Integer announcementId,
                                       Integer assignmentId) {
        if (classroomId == null) return;
        Classroom classroom = classroomRepository.findById(classroomId.longValue()).orElse(null);
        if (classroom == null) return;

        Announcement announcement = announcementId != null ? announcementRepository.findById(announcementId) : null;
        Assignment assignment = assignmentId != null ? notificationRepository.findAssignmentById(assignmentId).orElse(null) : null;
        List<ClassroomMember> members = classroomMemberRepository.findActiveMembersByClassroomId(classroomId);

        for (ClassroomMember cm : members) {
            User recipient = cm.getUser();
            if (recipient == null || (actorUserId != null && recipient.getId().equals(actorUserId))) {
                continue;
            }
            Notification n = new Notification();
            n.setUser(recipient);
            n.setClassroom(classroom);
            n.setAnnouncement(announcement);
            n.setAssignment(assignment);
            n.setNotificationType(notificationType != null ? notificationType : "ANNOUNCEMENT");
            n.setTitle(title != null ? title : "Classroom Update");
            n.setMessage(message != null ? message : "");
            n.setIsRead(false);
            notificationRepository.save(n);
        }
    }

    @Override
    public void notifySpecificUsers(List<User> recipients,
                                    Classroom classroom,
                                    String notificationType,
                                    String title,
                                    String message,
                                    Integer announcementId,
                                    Integer assignmentId) {
        if (recipients == null || recipients.isEmpty()) return;
        Announcement announcement = announcementId != null ? announcementRepository.findById(announcementId) : null;
        Assignment assignment = assignmentId != null ? notificationRepository.findAssignmentById(assignmentId).orElse(null) : null;

        for (User recipient : recipients) {
            if (recipient == null) continue;
            Notification n = new Notification();
            n.setUser(recipient);
            n.setClassroom(classroom);
            n.setAnnouncement(announcement);
            n.setAssignment(assignment);
            n.setNotificationType(notificationType != null ? notificationType : "ANNOUNCEMENT");
            n.setTitle(title != null ? title : "Classroom Update");
            n.setMessage(message != null ? message : "");
            n.setIsRead(false);
            notificationRepository.save(n);
        }
    }

    @Override
    public void processAssignmentDeadlineReminders() {
        Instant now = Instant.now();

        // 1. Mark any overdue NOT_SUBMITTED student records as MISSING (without assigning 0 points)
        List<AssignmentStudentRecord> overdueRecords = assignmentRepository.findNotSubmittedOverdueRecords(now);
        for (AssignmentStudentRecord rec : overdueRecords) {
            rec.setStatus(RecordStatus.MISSING);
            rec.setMissingMarkedAtUtc(now);
            rec.setUpdatedAtUtc(now);
            assignmentRepository.saveRecord(rec);
        }

        // 2. Dispatch deadline warnings & overdue notifications with duplicate prevention
        List<Assignment> assignments = notificationRepository.findAssignmentsWithDueDates();

        for (Assignment assignment : assignments) {
            if (assignment.getDueAtUtc() == null || assignment.getClassroom() == null) {
                continue;
            }
            long minutesRemaining = Duration.between(now, assignment.getDueAtUtc()).toMinutes();

            String type;
            String prefix;
            if (minutesRemaining > 120 && minutesRemaining <= 1440) {
                type = "ASSIGNMENT_DUE_24H";
                prefix = "24h Reminder:";
            } else if (minutesRemaining > 60 && minutesRemaining <= 120) {
                type = "ASSIGNMENT_DUE_2H";
                prefix = "2h Warning:";
            } else if (minutesRemaining > 0 && minutesRemaining <= 60) {
                type = "REMINDER_1H";
                prefix = "1h Reminder:";
            } else if (minutesRemaining <= 0 && minutesRemaining >= -1440) {
                type = "ASSIGNMENT_OVERDUE";
                prefix = "Overdue:";
            } else {
                continue;
            }

            List<AssignmentStudentRecord> assignedRecords = assignmentRepository.findRecordsByAssignmentId(assignment.getId());

            for (AssignmentStudentRecord rec : assignedRecords) {
                User student = rec.getStudent();
                if (student == null || student.getId() == null) continue;

                RecordStatus st = rec.getStatus() != null ? rec.getStatus() : RecordStatus.NOT_SUBMITTED;
                if (st == RecordStatus.TURNED_IN
                        || st == RecordStatus.TURNED_IN_LATE
                        || st == RecordStatus.SUBMITTED
                        || st == RecordStatus.GRADED
                        || st == RecordStatus.EXCUSED) {
                    continue;
                }
                if ("ASSIGNMENT_OVERDUE".equals(type) && st != RecordStatus.MISSING) {
                    continue;
                }

                UserPreference pref = userPreferenceRepository.findByUserId(student.getId()).orElse(null);
                if (!isReminderEnabled(pref, type)) {
                    continue;
                }

                Notification existing = notificationRepository
                        .findByUserAssignmentAndType(student.getId(), assignment.getId(), type)
                        .orElse(null);
                if (existing != null) {
                    if ("ASSIGNMENT_OVERDUE".equals(type) && existing.getScheduledAtUtc() == null) {
                        continue;
                    }
                    if (existing.getScheduledAtUtc() != null
                            && existing.getScheduledAtUtc().truncatedTo(ChronoUnit.SECONDS)
                                    .equals(assignment.getDueAtUtc().truncatedTo(ChronoUnit.SECONDS))) {
                        continue;
                    }
                }

                ZoneId studentZone = resolveZoneFromPreference(pref);
                String localDue = DUE_TIME_FORMATTER.format(ZonedDateTime.ofInstant(assignment.getDueAtUtc(), studentZone));
                String className = assignment.getClassroom().getClassName();
                String titleText = "[" + className + "] " + prefix + " " + assignment.getTitle();
                String messageText = prefix + " **" + assignment.getTitle() + "** in **"
                        + className + "** is due " + localDue + ".";

                if (existing != null) {
                    existing.setTitle(titleText);
                    existing.setMessage(messageText);
                    existing.setScheduledAtUtc(assignment.getDueAtUtc());
                    existing.setIsRead(false);
                    existing.setReadAtUtc(null);
                    existing.setCreatedAtUtc(now);
                    notificationRepository.save(existing);
                } else {
                    Notification n = new Notification();
                    n.setUser(student);
                    n.setClassroom(assignment.getClassroom());
                    n.setAssignment(assignment);
                    n.setNotificationType(type);
                    n.setTitle(titleText);
                    n.setMessage(messageText);
                    n.setScheduledAtUtc(assignment.getDueAtUtc());
                    n.setIsRead(false);
                    n.setCreatedAtUtc(now);
                    notificationRepository.save(n);
                }
            }
        }
    }

    private boolean isReminderEnabled(UserPreference pref, String type) {
        if (pref == null) return true;
        return switch (type) {
            case "ASSIGNMENT_DUE_24H" -> pref.isNotify24h();
            case "ASSIGNMENT_DUE_2H" -> pref.isNotify2h();
            case "ASSIGNMENT_DUE_1H", "REMINDER_1H" -> pref.isNotify1h();
            case "ASSIGNMENT_OVERDUE" -> pref.isNotifyOverdue();
            default -> true;
        };
    }

    private ZoneId resolveUserZone(Integer userId) {
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        return resolveZoneFromPreference(pref);
    }

    private ZoneId resolveZoneFromPreference(UserPreference pref) {
        if (pref != null && pref.getTimezone() != null && !pref.getTimezone().isBlank()) {
            try {
                return ZoneId.of(pref.getTimezone().trim());
            } catch (DateTimeException ignored) {
            }
        }
        return DEFAULT_ZONE;
    }
}
