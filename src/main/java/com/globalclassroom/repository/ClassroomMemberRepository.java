package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ClassroomMemberRepository {

    List<ClassroomMember> findByUserIdAndRoles(Long userId, List<String> roles);

    List<ClassroomMember> findByUserIdAndRoleEnums(Long userId, List<ClassroomMemberRole> roles);

    long countStudentsByClassroomId(Long classroomId);

    Map<Integer, Long> countStudentsByClassroomIds(List<Integer> classroomIds);

    Optional<ClassroomMember> findActiveMembership(Integer classroomId, Integer userId);

    boolean existsActiveMember(Integer classroomId, Integer userId);

    Optional<ClassroomMember> findMembershipAnyStatus(Integer classroomId, Integer userId);

    List<ClassroomMember> findActiveStudentsByClassroomId(Integer classroomId);

    List<ClassroomMember> findActiveMembersByClassroomId(Integer classroomId);

    List<ClassroomMember> findActiveMembersOrdered(Integer classroomId, boolean sortByNameAsc);

    Optional<ClassroomMember> findByIdAndClassroomId(Integer memberId, Integer classroomId);

    List<ClassroomMember> findActiveStudentsByMemberIds(Integer classroomId, List<Integer> memberIds);

    Optional<ClassroomMember> findActiveMemberByClassroomIdAndEmailIgnoreCase(Integer classroomId, String email);

    void save(ClassroomMember member);
}
