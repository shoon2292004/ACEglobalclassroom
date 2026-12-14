package com.globalclassroom.repository;

import com.globalclassroom.entity.Material;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class MaterialRepositoryImpl implements MaterialRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public MaterialRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<Material> findByClassroomId(Integer classroomId) {
        if (classroomId == null) return Collections.emptyList();
        String hql = """
                SELECT m
                FROM Material m
                JOIN FETCH m.uploadedBy
                WHERE m.classroom.id = :classroomId
                ORDER BY m.createdAtUtc DESC, m.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Material.class)
                .setParameter("classroomId", classroomId)
                .list();
    }

    @Override
    public Optional<Material> findByIdWithClassroom(Integer materialId) {
        if (materialId == null) return Optional.empty();
        String hql = """
                SELECT m
                FROM Material m
                JOIN FETCH m.classroom c
                LEFT JOIN FETCH c.teacher
                JOIN FETCH m.uploadedBy
                WHERE m.id = :materialId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Material.class)
                .setParameter("materialId", materialId)
                .uniqueResultOptional();
    }

    @Override
    public Material save(Material material) {
        if (material == null) return null;
        Session session = sessionFactory.getCurrentSession();
        if (material.getId() == null) {
            session.persist(material);
            return material;
        }
        return (Material) session.merge(material);
    }

    @Override
    public void delete(Material material) {
        if (material == null || material.getId() == null) return;
        Session session = sessionFactory.getCurrentSession();
        Material managed = session.get(Material.class, material.getId());
        if (managed != null) {
            session.remove(managed);
        }
    }
}
