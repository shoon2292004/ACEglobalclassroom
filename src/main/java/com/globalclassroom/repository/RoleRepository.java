package com.globalclassroom.repository;

import com.globalclassroom.entity.Role;
import com.globalclassroom.entity.RoleName;

import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findByRoleName(RoleName roleName);
}
