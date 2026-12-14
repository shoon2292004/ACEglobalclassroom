package com.globalclassroom.repository;

import com.globalclassroom.entity.UserPreference;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserPreferenceRepositoryImpl implements UserPreferenceRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public UserPreferenceRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<UserPreference> findByUserId(Integer userId) {
        String hql = "FROM UserPreference up WHERE up.user.id = :userId";
        return sessionFactory.getCurrentSession()
                .createQuery(hql, UserPreference.class)
                .setParameter("userId", userId)
                .uniqueResultOptional();
    }

    @Override
    public UserPreference save(UserPreference preference) {
        if (preference.getId() == null) {
            sessionFactory.getCurrentSession().persist(preference);
            return preference;
        }
        return (UserPreference) sessionFactory.getCurrentSession().merge(preference);
    }
}
