package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassroomInvitation;

import java.util.List;
import java.util.Optional;

public interface ClassroomInvitationRepository {
    List<ClassroomInvitation> findPendingByClassroomId(Integer classroomId);
    Optional<ClassroomInvitation> findPendingByClassroomAndEmail(Integer classroomId, String email);
    Optional<ClassroomInvitation> findByIdAndClassroomId(Integer invitationId, Integer classroomId);
    Optional<ClassroomInvitation> findByTokenHash(String tokenHash);
    void save(ClassroomInvitation invitation);
}
