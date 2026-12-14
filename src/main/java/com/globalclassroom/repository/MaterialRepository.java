package com.globalclassroom.repository;

import com.globalclassroom.entity.Material;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository {

    List<Material> findByClassroomId(Integer classroomId);

    Optional<Material> findByIdWithClassroom(Integer materialId);

    Material save(Material material);

    void delete(Material material);
}
