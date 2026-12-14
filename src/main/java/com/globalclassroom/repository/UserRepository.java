package com.globalclassroom.repository;

import com.globalclassroom.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findById(Integer id);

    Optional<User> findById(Long id);

    List<User> searchActiveUsers(String query, int limit);

    User save(User user);
}
