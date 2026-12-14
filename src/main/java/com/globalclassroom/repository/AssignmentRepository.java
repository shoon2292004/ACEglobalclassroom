package com.globalclassroom.repository;

import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.GradeChangeHistory;
import com.globalclassroom.entity.Submission;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository {

    List<Assignment> findByClassroomId(Integer classroomId);

    List<Assignment> findByClassroomIds(List<Integer> classroomIds);

    Optional<Assignment> findByIdWithClassroom(Integer assignmentId);

    Assignment save(Assignment assignment);

    void delete(Assignment assignment);

    List<AssignmentStudentRecord> findRecordsByAssignmentId(Integer assignmentId);

    List<AssignmentStudentRecord> findRecordsByAssignmentIds(List<Integer> assignmentIds);

    List<AssignmentStudentRecord> findRecordsByClassroomAndStudent(Integer classroomId, Integer studentId);

    List<AssignmentStudentRecord> findRecordsByClassroomIdsAndStudent(List<Integer> classroomIds, Integer studentId);

    Optional<AssignmentStudentRecord> findRecordByAssignmentAndStudent(Integer assignmentId, Integer studentId);

    Optional<AssignmentStudentRecord> findRecordByIdForUpdate(Integer recordId);

    Optional<AssignmentStudentRecord> findRecordById(Integer recordId);

    Optional<AssignmentStudentRecord> findRecordByAssignmentAndStudentForUpdate(Integer assignmentId, Integer studentId);

    AssignmentStudentRecord saveRecord(AssignmentStudentRecord record);

    void deleteRecord(AssignmentStudentRecord record);

    List<Submission> findSubmissionsByAssignmentAndStudent(Integer assignmentId, Integer studentId);

    Optional<Submission> findSubmissionByIdWithAssignment(Integer submissionId);

    int findMaxAttemptNo(Integer assignmentId, Integer studentId);

    Submission saveSubmission(Submission submission);

    void saveGradeHistory(GradeChangeHistory history);

    List<AssignmentStudentRecord> findNotSubmittedOverdueRecords(Instant now);
}
