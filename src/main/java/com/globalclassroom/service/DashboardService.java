package com.globalclassroom.service;

import com.globalclassroom.dto.ClassroomCardDto;

import java.util.List;

public interface DashboardService {

    List<ClassroomCardDto> getTeachingClasses(Long userId);

    List<ClassroomCardDto> getEnrolledClasses(Long userId);
    
    List<ClassroomCardDto> getArchivedClasses(Long userId);
}
