package com.globalclassroom.repository;

import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.Notification;
import com.globalclassroom.entity.RecordStatus;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class NotificationRepositoryImpl implements NotificationRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public NotificationRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<Notification> findRecentByUserId(Integer userId, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }
        String hql = """
                SELECT n
                FROM Notification n
                LEFT JOIN FETCH n.classroom c
                LEFT JOIN FETCH n.assignment a
                LEFT JOIN FETCH n.announcement ann
                WHERE n.user.id = :userId
                ORDER BY n.createdAtUtc DESC, n.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Notification.class)
                .setParameter("userId", userId)
                .setMaxResults(Math.max(1, limit))
                .list();
    }

    @Override
    public long countUnreadByUserId(Integer userId) {
        if (userId == null) {
            return 0L;
        }
        String hql = """
                SELECT COUNT(n.id)
                FROM Notification n
                WHERE n.user.id = :userId
                  AND (n.isRead = false OR n.isRead IS NULL)
                """;
        Long count = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("userId", userId)
                .uniqueResult();
        return count != null ? count : 0L;
    }

    @Override
    public Optional<Notification> findByIdAndUserId(Integer id, Integer userId) {
        if (id == null || userId == null) {
            return Optional.empty();
        }
        String hql = """
                SELECT n
                FROM Notification n
                WHERE n.id = :id
                  AND n.user.id = :userId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Notification.class)
                .setParameter("id", id)
                .setParameter("userId", userId)
                .uniqueResultOptional();
    }

    @Override
    public int markAllAsReadByUserId(Integer userId, Instant readAt) {
        if (userId == null) {
            return 0;
        }
        String hql = """
                UPDATE Notification n
                SET n.isRead = true,
                    n.readAtUtc = :readAt
                WHERE n.user.id = :userId
                  AND (n.isRead = false OR n.isRead IS NULL)
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql)
                .setParameter("readAt", readAt)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public int deleteByIdAndUserId(Integer id, Integer userId) {
        if (id == null || userId == null) return 0;
        String hql = """
                DELETE FROM Notification n
                WHERE n.id = :id
                  AND n.user.id = :userId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql)
                .setParameter("id", id)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public int deleteReadByUserId(Integer userId) {
        if (userId == null) return 0;
        String hql = """
                DELETE FROM Notification n
                WHERE n.user.id = :userId
                  AND n.isRead = true
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public int deleteAllByUserId(Integer userId) {
        if (userId == null) return 0;
        String hql = """
                DELETE FROM Notification n
                WHERE n.user.id = :userId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public boolean existsByUserAssignmentAndType(Integer userId, Integer assignmentId, String notificationType) {
        if (userId == null || assignmentId == null || notificationType == null) {
            return false;
        }
        String hql = """
                SELECT COUNT(n.id)
                FROM Notification n
                WHERE n.user.id = :userId
                  AND n.assignment.id = :assignmentId
                  AND n.notificationType = :notificationType
                """;
        Long count = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("userId", userId)
                .setParameter("assignmentId", assignmentId)
                .setParameter("notificationType", notificationType)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public boolean existsActiveAbuseReport(Integer ownerUserId, Integer announcementId, String reporterMessagePrefix) {
        if (ownerUserId == null || announcementId == null || reporterMessagePrefix == null) {
            return false;
        }
        String hql = """
                SELECT COUNT(n.id)
                FROM Notification n
                WHERE n.user.id = :ownerUserId
                  AND n.announcement.id = :announcementId
                  AND n.notificationType = 'REPORT_ABUSE'
                  AND (n.isRead = false OR n.isRead IS NULL)
                  AND n.message LIKE :prefix
                """;
        Long count = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("ownerUserId", ownerUserId)
                .setParameter("announcementId", announcementId)
                .setParameter("prefix", reporterMessagePrefix + "%")
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public int unlinkAnnouncement(Integer announcementId) {
        if (announcementId == null) {
            return 0;
        }
        String hql = """
                UPDATE Notification n
                SET n.announcement = null
                WHERE n.announcement.id = :announcementId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql)
                .setParameter("announcementId", announcementId)
                .executeUpdate();
    }

    @Override
    public Optional<Notification> findByUserAssignmentAndType(Integer userId, Integer assignmentId, String notificationType) {
        if (userId == null || assignmentId == null || notificationType == null) {
            return Optional.empty();
        }
        String hql = """
                SELECT n
                FROM Notification n
                WHERE n.user.id = :userId
                  AND n.assignment.id = :assignmentId
                  AND n.notificationType = :notificationType
                ORDER BY n.id DESC
                """;
        List<Notification> list = sessionFactory.getCurrentSession()
                .createQuery(hql, Notification.class)
                .setParameter("userId", userId)
                .setParameter("assignmentId", assignmentId)
                .setParameter("notificationType", notificationType)
                .setMaxResults(1)
                .list();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public void save(Notification notification) {
        if (notification == null) return;
        if (notification.getId() == null) {
            sessionFactory.getCurrentSession().persist(notification);
        } else {
            sessionFactory.getCurrentSession().merge(notification);
        }
    }

    @Override
    public List<Assignment> findAssignmentsWithDueDates() {
        String hql = """
                SELECT a
                FROM Assignment a
                JOIN FETCH a.classroom c
                WHERE a.dueAtUtc IS NOT NULL
                  AND c.archived = false
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Assignment.class)
                .list();
    }

    @Override
    public Optional<Assignment> findAssignmentById(Integer assignmentId) {
        if (assignmentId == null) {
            return Optional.empty();
        }
        Assignment assignment = sessionFactory.getCurrentSession().get(Assignment.class, assignmentId);
        return Optional.ofNullable(assignment);
    }

    @Override
    public boolean hasStudentSubmitted(Integer assignmentId, Integer studentId) {
        if (assignmentId == null || studentId == null) {
            return false;
        }
        String subHql = """
                SELECT COUNT(s.id)
                FROM Submission s
                WHERE s.assignment.id = :assignmentId
                  AND s.student.id = :studentId
                """;
        Long subCount = sessionFactory.getCurrentSession()
                .createQuery(subHql, Long.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .uniqueResult();
        if (subCount != null && subCount > 0) {
            return true;
        }

        String recHql = """
                SELECT COUNT(r.id)
                FROM AssignmentStudentRecord r
                WHERE r.assignment.id = :assignmentId
                  AND r.student.id = :studentId
                  AND r.status IN (:doneStatuses)
                """;
        Long recCount = sessionFactory.getCurrentSession()
                .createQuery(recHql, Long.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .setParameterList("doneStatuses", List.of(
                        RecordStatus.TURNED_IN,
                        RecordStatus.TURNED_IN_LATE,
                        RecordStatus.SUBMITTED,
                        RecordStatus.GRADED,
                        RecordStatus.EXCUSED
                ))
                .uniqueResult();
        return recCount != null && recCount > 0;
    }
}
