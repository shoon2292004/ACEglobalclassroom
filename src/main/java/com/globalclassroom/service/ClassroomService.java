package com.globalclassroom.service;

import com.globalclassroom.dto.ClassroomAppearanceDto;
import com.globalclassroom.dto.ClassroomAppearanceSaveDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.ClassroomCreateDto;
import com.globalclassroom.dto.ClassroomEditDto;
import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.dto.StreamActivityDto;

import java.nio.file.Path;
import java.util.List;

public interface ClassroomService {

    ClassroomCardDto createClassroom(ClassroomCreateDto dto, Integer creatorId);

    ClassroomCardDto joinClassroom(String classCode, Integer studentId);

    ClassroomStreamDto getClassroomStream(Integer classroomId, Integer viewerUserId);

    List<StreamActivityDto> getPublishedReportCardActivities(Integer classroomId, Integer viewerUserId);

    void setArchiveStatus(Integer classroomId, Integer userId, boolean archived);

    void unenrollClassroom(Integer classroomId, Integer userId);

    void editClassroom(ClassroomEditDto dto, Integer actorUserId);

    ClassroomCardDto copyClassroom(Integer classroomId, Integer actorUserId);

    void deleteClassroom(Integer classroomId, Integer actorUserId);

    void deleteArchivedClassroom(Integer classroomId, Integer actorUserId);

    String resetClassCode(Integer classroomId, Integer actorUserId);

    ClassroomAppearanceDto updateAppearance(ClassroomAppearanceSaveDto dto, Integer userId);

    AuthorizedBannerFile getAuthorizedBannerImage(Integer classroomId, Integer userId);

    record AuthorizedBannerFile(String mimeType, Path filePath) {}
}
