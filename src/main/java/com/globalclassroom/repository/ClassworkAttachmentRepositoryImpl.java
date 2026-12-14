package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassworkAttachment;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ClassworkAttachmentRepositoryImpl implements ClassworkAttachmentRepository {
    private final SessionFactory sessionFactory;

    @Autowired
    public ClassworkAttachmentRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public ClassworkAttachment save(ClassworkAttachment attachment) {
        sessionFactory.getCurrentSession().persist(attachment);
        return attachment;
    }

    @Override
    public List<ClassworkAttachment> findByAssignmentId(Integer assignmentId) {
        return sessionFactory.getCurrentSession().createQuery(
                "SELECT a FROM ClassworkAttachment a WHERE a.assignment.id = :id ORDER BY a.id", ClassworkAttachment.class)
                .setParameter("id", assignmentId).list();
    }

    @Override
    public List<ClassworkAttachment> findByMaterialId(Integer materialId) {
        return sessionFactory.getCurrentSession().createQuery(
                "SELECT a FROM ClassworkAttachment a WHERE a.material.id = :id ORDER BY a.id", ClassworkAttachment.class)
                .setParameter("id", materialId).list();
    }

    @Override
    public Optional<ClassworkAttachment> findByIdWithParents(Integer attachmentId) {
        return sessionFactory.getCurrentSession().createQuery(
                "SELECT a FROM ClassworkAttachment a LEFT JOIN FETCH a.assignment aa LEFT JOIN FETCH aa.classroom " +
                        "LEFT JOIN FETCH a.material m LEFT JOIN FETCH m.classroom WHERE a.id = :id", ClassworkAttachment.class)
                .setParameter("id", attachmentId).uniqueResultOptional();
    }

    @Override
    public Optional<ClassworkAttachment> findByIdAndAssignmentId(Integer attachmentId, Integer assignmentId) {
        return sessionFactory.getCurrentSession().createQuery(
                "SELECT a FROM ClassworkAttachment a WHERE a.id = :id AND a.assignment.id = :assignmentId",
                ClassworkAttachment.class)
                .setParameter("id", attachmentId)
                .setParameter("assignmentId", assignmentId)
                .uniqueResultOptional();
    }

    @Override
    public void delete(ClassworkAttachment attachment) {
        sessionFactory.getCurrentSession().delete(attachment);
    }
}
