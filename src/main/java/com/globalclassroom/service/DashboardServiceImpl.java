package com.globalclassroom.service;

import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.mapper.ClassroomMapper;
import com.globalclassroom.repository.ClassroomMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final ClassroomMemberRepository classroomMemberRepository;
    private final ClassroomMapper classroomMapper;

    @Autowired
    public DashboardServiceImpl(ClassroomMemberRepository classroomMemberRepository,
                                ClassroomMapper classroomMapper) {
        this.classroomMemberRepository = classroomMemberRepository;
        this.classroomMapper = classroomMapper;
    }

    @Override
    public List<ClassroomCardDto> getTeachingClasses(Long userId) {
        if (userId == null) {
            return List.of();
        }

        List<ClassroomMember> members = classroomMemberRepository.findByUserIdAndRoleEnums(
                userId,
                List.of(ClassroomMemberRole.OWNER, ClassroomMemberRole.TEACHER)
        );

        List<ClassroomMember> activeTeaching = new ArrayList<>();
        List<Integer> classroomIds = new ArrayList<>();
        for (ClassroomMember cm : members) {
            if (cm.getClassroom() == null || cm.getClassroom().isArchived()) {
                continue;
            }
            activeTeaching.add(cm);
            classroomIds.add(cm.getClassroom().getId());
        }

        Map<Integer, Long> studentCounts = classroomMemberRepository.countStudentsByClassroomIds(classroomIds);
        List<ClassroomCardDto> dtos = new ArrayList<>(activeTeaching.size());
        for (ClassroomMember cm : activeTeaching) {
            long studentCount = studentCounts.getOrDefault(cm.getClassroom().getId(), 0L);
            dtos.add(classroomMapper.toTeachingCardDto(cm, studentCount));
        }

        return dtos;
    }

    @Override
    public List<ClassroomCardDto> getEnrolledClasses(Long userId) {
        if (userId == null) {
            return List.of();
        }

        List<ClassroomMember> members = classroomMemberRepository.findByUserIdAndRoleEnums(
                userId,
                List.of(ClassroomMemberRole.STUDENT)
        );

        List<ClassroomCardDto> dtos = new ArrayList<>();
        for (ClassroomMember cm : members) {
            if (cm.getClassroom() == null || cm.getClassroom().isArchived()) {
                continue;
            }
            dtos.add(classroomMapper.toEnrolledCardDto(cm));
        }

        return dtos;
    }

    @Override
    public List<ClassroomCardDto> getArchivedClasses(Long userId) {
        if (userId == null) {
            return List.of();
        }

        List<ClassroomMember> members = classroomMemberRepository.findByUserIdAndRoleEnums(
                userId,
                List.of(ClassroomMemberRole.OWNER, ClassroomMemberRole.TEACHER)
        );

        List<ClassroomMember> archivedTeaching = new ArrayList<>();
        List<Integer> classroomIds = new ArrayList<>();
        for (ClassroomMember cm : members) {
            if (cm.getClassroom() == null || !cm.getClassroom().isArchived()) {
                continue;
            }
            archivedTeaching.add(cm);
            classroomIds.add(cm.getClassroom().getId());
        }

        Map<Integer, Long> studentCounts = classroomMemberRepository.countStudentsByClassroomIds(classroomIds);
        List<ClassroomCardDto> dtos = new ArrayList<>(archivedTeaching.size());
        for (ClassroomMember cm : archivedTeaching) {
            long studentCount = studentCounts.getOrDefault(cm.getClassroom().getId(), 0L);
            dtos.add(classroomMapper.toTeachingCardDto(cm, studentCount));
        }

        return dtos;
    }
}