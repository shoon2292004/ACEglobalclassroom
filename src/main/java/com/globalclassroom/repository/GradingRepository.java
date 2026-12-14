package com.globalclassroom.repository;

import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.GradeChangeHistory;
import com.globalclassroom.entity.GradingPeriod;
import com.globalclassroom.entity.ReportCard;

import java.util.List;
import java.util.Optional;

public interface GradingRepository {

    List<GradingPeriod> findPeriodsByClassroomId(Integer classroomId);

    Optional<GradingPeriod> findPeriodById(Integer periodId);

    GradingPeriod savePeriod(GradingPeriod period);

    List<ReportCard> findReportCardsByPeriodId(Integer periodId);

    List<ReportCard> findPublishedReportCardsByClassroomAndStudent(Integer classroomId, Integer studentId);

    Optional<ReportCard> findReportCardByIdWithItems(Integer reportCardId);

    Optional<ReportCard> findReportCardByPeriodAndStudent(Integer periodId, Integer studentId);

    ReportCard saveReportCard(ReportCard reportCard);

    void deleteReportCardItems(Integer reportCardId);

    List<GradeChangeHistory> findGradeHistoryBySubmissionId(Integer submissionId);

    List<GradeChangeHistory> findGradeHistoryByRecordId(Integer recordId);

    List<Integer> findGradeHistoryRecordIdsByClassroomId(Integer classroomId);

    List<AssignmentStudentRecord> findRecordsByClassroomId(Integer classroomId);
}
