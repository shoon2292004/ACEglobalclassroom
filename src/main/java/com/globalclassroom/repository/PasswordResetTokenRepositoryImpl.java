package com.globalclassroom.repository;

import com.globalclassroom.entity.PasswordResetToken;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PasswordResetTokenRepositoryImpl implements PasswordResetTokenRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public PasswordResetTokenRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void save(PasswordResetToken token) {
        if (token == null) return;
        if (token.getId() == null) {
            sessionFactory.getCurrentSession().persist(token);
        } else {
            sessionFactory.getCurrentSession().merge(token);
        }
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        if (tokenHash == null || tokenHash.isBlank()) {
            return Optional.empty();
        }
        String hql = """
                SELECT t
                FROM PasswordResetToken t
                JOIN FETCH t.user u
                WHERE t.tokenHash = :tokenHash
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, PasswordResetToken.class)
                .setParameter("tokenHash", tokenHash)
                .uniqueResultOptional();
    }

    @Override
    public void invalidateActiveTokensForUser(Integer userId) {
        if (userId == null) return;
        String hql = """
                UPDATE PasswordResetToken t
                SET t.used = true
                WHERE t.user.id = :userId
                  AND t.used = false
                """;
        sessionFactory.getCurrentSession()
                .createQuery(hql)
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
