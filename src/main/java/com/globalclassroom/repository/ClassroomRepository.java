package com.globalclassroom.repository;

import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;

import java.util.Optional;

public interface ClassroomRepository {

    Classroom saveClassroom(Classroom classroom);

    ClassroomMember saveMember(ClassroomMember member);

    Optional<Classroom> findByClassCode(String classCode);

    boolean isUserAlreadyMember(Long classroomId, Long userId);

    Optional<Classroom> findById(Long classroomId);
    
    void updateArchiveStatus(Integer classroomId, boolean archived);

    void updateAppearance(Integer classroomId, String bannerTheme, String bannerImageUrl);

    void deleteClassroom(Classroom classroom);
}
