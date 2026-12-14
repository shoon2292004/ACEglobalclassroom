package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassroomReportBranding;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ClassroomReportBrandingRepositoryImpl implements ClassroomReportBrandingRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public ClassroomReportBrandingRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<ClassroomReportBranding> findByClassroomId(Integer classroomId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM ClassroomReportBranding b WHERE b.classroom.id = :classroomId", ClassroomReportBranding.class)
                .setParameter("classroomId", classroomId)
                .uniqueResultOptional();
    }

    @Override
    public ClassroomReportBranding saveOrUpdate(ClassroomReportBranding branding) {
        if (branding.getId() == null) {
            sessionFactory.getCurrentSession().persist(branding);
            return branding;
        }
        return (ClassroomReportBranding) sessionFactory.getCurrentSession().merge(branding);
    }
}
