package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassroomInvitation;
import com.globalclassroom.entity.InvitationStatus;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class ClassroomInvitationRepositoryImpl implements ClassroomInvitationRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public ClassroomInvitationRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<ClassroomInvitation> findPendingByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }
        String hql = """
                SELECT inv
                FROM ClassroomInvitation inv
                JOIN FETCH inv.invitedBy ib
                WHERE inv.classroom.id = :classroomId
                  AND inv.status = :status
                ORDER BY inv.createdAtUtc DESC, inv.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomInvitation.class)
                .setParameter("classroomId", classroomId)
                .setParameter("status", InvitationStatus.PENDING)
                .list();
    }

    @Override
    public Optional<ClassroomInvitation> findPendingByClassroomAndEmail(Integer classroomId, String email) {
        if (classroomId == null || email == null || email.isBlank()) {
            return Optional.empty();
        }
        String hql = """
                SELECT inv
                FROM ClassroomInvitation inv
                WHERE inv.classroom.id = :classroomId
                  AND LOWER(inv.invitedEmail) = LOWER(:email)
                  AND inv.status = :status
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomInvitation.class)
                .setParameter("classroomId", classroomId)
                .setParameter("email", email.trim())
                .setParameter("status", InvitationStatus.PENDING)
                .uniqueResultOptional();
    }

    @Override
    public Optional<ClassroomInvitation> findByIdAndClassroomId(Integer invitationId, Integer classroomId) {
        if (invitationId == null || classroomId == null) {
            return Optional.empty();
        }
        String hql = """
                SELECT inv
                FROM ClassroomInvitation inv
                WHERE inv.id = :invitationId
                  AND inv.classroom.id = :classroomId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomInvitation.class)
                .setParameter("invitationId", invitationId)
                .setParameter("classroomId", classroomId)
                .uniqueResultOptional();
    }

    @Override
    public Optional<ClassroomInvitation> findByTokenHash(String tokenHash) {
        if (tokenHash == null || tokenHash.isBlank()) {
            return Optional.empty();
        }
        String hql = """
                SELECT inv
                FROM ClassroomInvitation inv
                JOIN FETCH inv.classroom c
                JOIN FETCH c.teacher t
                JOIN FETCH inv.invitedBy ib
                WHERE inv.invitationTokenHash = :tokenHash
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomInvitation.class)
                .setParameter("tokenHash", tokenHash.trim())
                .uniqueResultOptional();
    }

    @Override
    public void save(ClassroomInvitation invitation) {
        if (invitation == null) return;
        if (invitation.getId() == null) {
            sessionFactory.getCurrentSession().persist(invitation);
        } else {
            sessionFactory.getCurrentSession().merge(invitation);
        }
    }
}
