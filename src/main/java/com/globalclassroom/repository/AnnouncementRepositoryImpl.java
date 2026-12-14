package com.globalclassroom.repository;

import com.globalclassroom.entity.Announcement;
import com.globalclassroom.entity.AnnouncementAttachment;
import com.globalclassroom.entity.AnnouncementComment;
import com.globalclassroom.entity.AnnouncementRecipient;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class AnnouncementRepositoryImpl implements AnnouncementRepository {

    @Autowired
    private SessionFactory sessionFactory;

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public List<Announcement> findPublishedByClassroomId(Integer classroomId) {
        String hql = "SELECT DISTINCT a FROM Announcement a " +
                     "JOIN FETCH a.createdBy " +
                     "LEFT JOIN FETCH a.comments c " +
                     "LEFT JOIN FETCH c.user " +
                     "WHERE a.classroom.id = :cid AND a.status = 'Published' " +
                     "ORDER BY a.createdAtUtc DESC";

        return currentSession()
                .createQuery(hql, Announcement.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public List<Announcement> findVisibleByClassroomId(Integer classroomId, Integer userId, boolean isTeacherOrOwner) {
        String hql;
        if (isTeacherOrOwner) {
            hql = "SELECT a FROM Announcement a " +
                  "JOIN FETCH a.createdBy " +
                  "WHERE a.classroom.id = :cid " +
                  "AND (a.status = 'Published' OR (a.status = 'Draft' AND a.createdBy.id = :uid)) " +
                  "ORDER BY a.createdAtUtc DESC, a.id DESC";
        } else {
            hql = "SELECT a FROM Announcement a " +
                  "JOIN FETCH a.createdBy " +
                  "WHERE a.classroom.id = :cid " +
                  "AND ((a.status = 'Published' AND (" +
                  "    a.targetAllStudents = true " +
                  "    OR a.createdBy.id = :uid " +
                  "    OR EXISTS (SELECT 1 FROM AnnouncementRecipient r WHERE r.announcement.id = a.id AND r.student.id = :uid)" +
                  ")) OR (a.status = 'Draft' AND a.createdBy.id = :uid)) " +
                  "ORDER BY a.createdAtUtc DESC, a.id DESC";
        }

        return currentSession()
                .createQuery(hql, Announcement.class)
                .setParameter("cid", classroomId)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public List<AnnouncementComment> findCommentsByAnnouncementIds(List<Integer> announcementIds) {
        if (announcementIds == null || announcementIds.isEmpty()) {
            return Collections.emptyList();
        }
        String hql = "SELECT c FROM AnnouncementComment c " +
                     "JOIN FETCH c.user " +
                     "WHERE c.announcement.id IN (:ids) " +
                     "ORDER BY c.createdAtUtc ASC, c.id ASC";
        return currentSession()
                .createQuery(hql, AnnouncementComment.class)
                .setParameterList("ids", announcementIds)
                .getResultList();
    }

    @Override
    public List<AnnouncementAttachment> findAttachmentsByAnnouncementIds(List<Integer> announcementIds) {
        if (announcementIds == null || announcementIds.isEmpty()) {
            return Collections.emptyList();
        }
        String hql = "SELECT att FROM AnnouncementAttachment att " +
                     "WHERE att.announcement.id IN (:ids) " +
                     "ORDER BY att.id ASC";
        return currentSession()
                .createQuery(hql, AnnouncementAttachment.class)
                .setParameterList("ids", announcementIds)
                .getResultList();
    }

    @Override
    public List<AnnouncementRecipient> findRecipientsByAnnouncementIds(List<Integer> announcementIds) {
        if (announcementIds == null || announcementIds.isEmpty()) {
            return Collections.emptyList();
        }
        String hql = "SELECT rec FROM AnnouncementRecipient rec " +
                     "JOIN FETCH rec.student " +
                     "WHERE rec.announcement.id IN (:ids) " +
                     "ORDER BY rec.id ASC";
        return currentSession()
                .createQuery(hql, AnnouncementRecipient.class)
                .setParameterList("ids", announcementIds)
                .getResultList();
    }

    @Override
    public Optional<AnnouncementAttachment> findAttachmentById(Integer attachmentId) {
        if (attachmentId == null) {
            return Optional.empty();
        }
        String hql = "SELECT att FROM AnnouncementAttachment att " +
                     "JOIN FETCH att.announcement a " +
                     "JOIN FETCH a.classroom c " +
                     "JOIN FETCH a.createdBy " +
                     "WHERE att.id = :attId";
        return currentSession()
                .createQuery(hql, AnnouncementAttachment.class)
                .setParameter("attId", attachmentId)
                .uniqueResultOptional();
    }

    @Override
    public boolean isRecipient(Integer announcementId, Integer userId) {
        if (announcementId == null || userId == null) {
            return false;
        }
        String hql = "SELECT COUNT(r.id) FROM AnnouncementRecipient r " +
                     "WHERE r.announcement.id = :aid AND r.student.id = :uid";
        Long count = currentSession()
                .createQuery(hql, Long.class)
                .setParameter("aid", announcementId)
                .setParameter("uid", userId)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public Announcement findById(Integer id) {
        return currentSession().get(Announcement.class, id);
    }

    @Override
    public AnnouncementComment findCommentById(Integer commentId) {
        return currentSession().get(AnnouncementComment.class, commentId);
    }

    @Override
    public void save(Announcement announcement) {
        currentSession().saveOrUpdate(announcement);
    }

    @Override
    public void delete(Announcement announcement) {
        currentSession().delete(announcement);
    }

    @Override
    public void saveComment(AnnouncementComment comment) {
        currentSession().saveOrUpdate(comment);
    }

    @Override
    public void deleteComment(AnnouncementComment comment) {
        currentSession().delete(comment);
    }
}
