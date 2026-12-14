package com.globalclassroom.repository;

import com.globalclassroom.entity.UserPreference;

import java.util.Optional;

public interface UserPreferenceRepository {

    Optional<UserPreference> findByUserId(Integer userId);

    UserPreference save(UserPreference preference);
}
