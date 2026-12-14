package com.globalclassroom.service;

import com.globalclassroom.dto.AssignmentDetailPageDto;
import com.globalclassroom.dto.AssignmentSaveDto;
import com.globalclassroom.dto.ClassworkPageDto;
import com.globalclassroom.dto.FileDownloadDto;
import com.globalclassroom.dto.GradeSubmissionDto;
import com.globalclassroom.dto.MaterialSaveDto;
import com.globalclassroom.dto.RequestReviewDto;
import com.globalclassroom.dto.StudentRequestDto;
import com.globalclassroom.dto.SubmissionCreateDto;
import com.globalclassroom.dto.ToReviewPageDto;
import com.globalclassroom.dto.TodoPageDto;

public interface ClassworkService {

    ClassworkPageDto getClassworkPage(Integer classroomId, Integer viewerUserId);

    Integer saveAssignment(AssignmentSaveDto dto, Integer actorUserId);

    Integer deleteAssignment(Integer assignmentId, Integer actorUserId);

    Integer saveMaterial(MaterialSaveDto dto, Integer actorUserId);

    Integer deleteMaterial(Integer materialId, Integer actorUserId);

    FileDownloadDto loadMaterialForDownload(Integer materialId, Integer fileIndex, Integer viewerUserId);

    FileDownloadDto loadClassworkAttachment(Integer attachmentId, Integer viewerUserId);

    AssignmentDetailPageDto getAssignmentDetail(Integer assignmentId, Integer viewerUserId);

    void submitWork(SubmissionCreateDto dto, Integer studentUserId);

    void unsubmitWork(Integer assignmentId, Integer studentUserId);

    void submitStudentRequest(StudentRequestDto dto, Integer studentUserId);

    Integer reviewStudentRequest(RequestReviewDto dto, Integer teacherUserId);

    Integer toggleRecordLock(Integer recordId, boolean lock, Integer teacherUserId);

    Integer gradeSubmission(GradeSubmissionDto dto, Integer teacherUserId);

    Integer markStudentExcused(Integer recordId, Integer teacherUserId);

    Integer removeStudentExcuse(Integer recordId, Integer teacherUserId);

    FileDownloadDto loadSubmissionForDownload(Integer submissionId, Integer fileIndex, Integer viewerUserId);

    ToReviewPageDto getToReviewPage(Integer viewerUserId, Integer filterClassroomId);

    TodoPageDto getTodoPage(Integer viewerUserId, Integer filterClassroomId);
}
