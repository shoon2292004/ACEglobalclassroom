package com.globalclassroom.repository;

import com.globalclassroom.entity.PasswordResetToken;

import java.util.Optional;

public interface PasswordResetTokenRepository {

    void save(PasswordResetToken token);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void invalidateActiveTokensForUser(Integer userId);
}
