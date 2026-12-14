package com.globalclassroom.repository;

import com.globalclassroom.entity.Role;
import com.globalclassroom.entity.RoleName;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RoleRepositoryImpl implements RoleRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public RoleRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Role> findByRoleName(RoleName roleName) {
        String hql = "FROM Role r WHERE r.roleName = :roleName";
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Role.class)
                .setParameter("roleName", roleName)
                .uniqueResultOptional();
    }
}
