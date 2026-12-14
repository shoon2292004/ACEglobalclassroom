package com.globalclassroom.service;

import com.globalclassroom.dto.GradeHistoryEntryDto;
import com.globalclassroom.dto.GradesPageDto;
import com.globalclassroom.dto.GradingPeriodFormModel;
import com.globalclassroom.dto.LeaderboardPageDto;
import com.globalclassroom.dto.ReportCardDto;
import com.globalclassroom.dto.ReportCardUpdateFormModel;
import com.globalclassroom.dto.ReportCardsPageDto;
import com.globalclassroom.dto.IncompleteAssignmentDto;
import com.globalclassroom.entity.ClassroomReportBranding;
import com.globalclassroom.model.ClassroomReportBrandingFormModel;

import java.util.List;

public interface GradingService {

    GradesPageDto getGradesPage(Integer classroomId, Integer actorUserId);

    String exportGradesCsv(Integer classroomId, Integer actorUserId);

    List<GradeHistoryEntryDto> getGradeHistory(Integer submissionId, Integer actorUserId);

    List<GradeHistoryEntryDto> getRecordGradeHistory(Integer recordId, Integer actorUserId);

    List<GradeHistoryEntryDto> getReportCardGradeHistory(Integer reportCardId, Integer actorUserId);

    List<IncompleteAssignmentDto> getIncompleteAssignments(Integer classroomId, Integer actorUserId);

    LeaderboardPageDto getLeaderboardPage(Integer classroomId, Integer periodId, Integer actorUserId);

    ReportCardsPageDto getReportCardsPage(Integer classroomId, Integer periodId, Integer actorUserId);

    Integer createGradingPeriod(GradingPeriodFormModel form, Integer actorUserId);

    Integer togglePeriodStatus(Integer periodId, String status, Integer actorUserId);

    Integer generateReportCards(Integer classroomId, Integer periodId, Integer actorUserId);

    Integer updateReportCardDraft(ReportCardUpdateFormModel form, Integer actorUserId);

    Integer updateReportCardTeacherComment(Integer reportCardId, String teacherComment, Integer actorUserId);

    Integer publishPeriodReportCards(Integer classroomId, Integer periodId, Integer actorUserId);

    Integer unpublishReportCard(Integer reportCardId, Integer actorUserId);

    ReportCardDto getCertificate(Integer reportCardId, Integer actorUserId);

    ClassroomReportBranding findByClassroomId(Integer classroomId);

    ClassroomReportBranding saveOrUpdateBranding(Integer classroomId, ClassroomReportBrandingFormModel form, Integer actorUserId);
}
