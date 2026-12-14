package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassroomReportBranding;

import java.util.Optional;

public interface ClassroomReportBrandingRepository {
    Optional<ClassroomReportBranding> findByClassroomId(Integer classroomId);
    ClassroomReportBranding saveOrUpdate(ClassroomReportBranding branding);
}
