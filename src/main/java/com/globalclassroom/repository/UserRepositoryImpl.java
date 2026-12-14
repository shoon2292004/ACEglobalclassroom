package com.globalclassroom.repository;

import com.globalclassroom.entity.AccountStatus;
import com.globalclassroom.entity.User;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public UserRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public boolean existsByEmailIgnoreCase(String email) {
        String hql = "SELECT COUNT(u.id) FROM User u WHERE LOWER(u.email) = LOWER(:email)";
        Long count = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("email", email)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public Optional<User> findByEmailIgnoreCase(String email) {
        String hql = """
                SELECT DISTINCT u
                FROM User u
                LEFT JOIN FETCH u.preference
                LEFT JOIN FETCH u.userRoles ur
                LEFT JOIN FETCH ur.role
                WHERE LOWER(u.email) = LOWER(:email)
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, User.class)
                .setParameter("email", email)
                .uniqueResultOptional();
    }

    @Override
    public Optional<User> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        User user = sessionFactory.getCurrentSession().get(User.class, id);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return findById(id.intValue());
    }

    @Override
    public List<User> searchActiveUsers(String query, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String pattern = "%" + query.trim().toLowerCase() + "%";
        String hql = """
                SELECT u
                FROM User u
                WHERE u.accountStatus = :activeStatus
                  AND (LOWER(u.email) LIKE :pattern OR LOWER(u.fullName) LIKE :pattern)
                ORDER BY u.fullName ASC, u.email ASC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, User.class)
                .setParameter("activeStatus", AccountStatus.ACTIVE)
                .setParameter("pattern", pattern)
                .setMaxResults(Math.max(1, limit))
                .list();
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            sessionFactory.getCurrentSession().persist(user);
            return user;
        }
        return (User) sessionFactory.getCurrentSession().merge(user);
    }
}
