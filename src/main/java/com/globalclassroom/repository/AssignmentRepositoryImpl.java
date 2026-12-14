package com.globalclassroom.repository;

import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.GradeChangeHistory;
import com.globalclassroom.entity.RecordStatus;
import com.globalclassroom.entity.Submission;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class AssignmentRepositoryImpl implements AssignmentRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public AssignmentRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<Assignment> findByClassroomId(Integer classroomId) {
        if (classroomId == null) return Collections.emptyList();
        String hql = """
                SELECT a
                FROM Assignment a
                JOIN FETCH a.createdBy
                WHERE a.classroom.id = :classroomId
                ORDER BY a.createdAtUtc DESC, a.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Assignment.class)
                .setParameter("classroomId", classroomId)
                .list();
    }

    @Override
    public List<Assignment> findByClassroomIds(List<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) return Collections.emptyList();
        String hql = """
                SELECT a
                FROM Assignment a
                JOIN FETCH a.classroom c
                WHERE c.id IN (:classroomIds)
                ORDER BY a.dueAtUtc ASC, a.createdAtUtc DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Assignment.class)
                .setParameter("classroomIds", classroomIds)
                .list();
    }

    @Override
    public Optional<Assignment> findByIdWithClassroom(Integer assignmentId) {
        if (assignmentId == null) return Optional.empty();
        String hql = """
                SELECT a
                FROM Assignment a
                JOIN FETCH a.classroom c
                LEFT JOIN FETCH c.teacher
                JOIN FETCH a.createdBy
                WHERE a.id = :assignmentId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Assignment.class)
                .setParameter("assignmentId", assignmentId)
                .uniqueResultOptional();
    }

    @Override
    public Assignment save(Assignment assignment) {
        if (assignment == null) return null;
        Session session = sessionFactory.getCurrentSession();
        if (assignment.getId() == null) {
            session.persist(assignment);
            return assignment;
        }
        return (Assignment) session.merge(assignment);
    }

    @Override
    public void delete(Assignment assignment) {
        if (assignment == null || assignment.getId() == null) return;
        Session session = sessionFactory.getCurrentSession();
        Integer assignmentId = assignment.getId();

        session.createQuery("UPDATE AssignmentStudentRecord r SET r.finalSubmission = null WHERE r.assignment.id = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
        session.createQuery("DELETE FROM Notification n WHERE n.assignment.id = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();

        Assignment managed = session.get(Assignment.class, assignmentId);
        if (managed != null) {
            session.remove(managed);
        }
    }

    @Override
    public List<AssignmentStudentRecord> findRecordsByAssignmentId(Integer assignmentId) {
        if (assignmentId == null) return Collections.emptyList();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.student s
                LEFT JOIN FETCH r.finalSubmission fs
                WHERE r.assignment.id = :assignmentId
                ORDER BY LOWER(s.fullName) ASC, r.id ASC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("assignmentId", assignmentId)
                .list();
    }

    @Override
    public List<AssignmentStudentRecord> findRecordsByAssignmentIds(List<Integer> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) return Collections.emptyList();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.assignment a
                WHERE a.id IN (:assignmentIds)
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("assignmentIds", assignmentIds)
                .list();
    }

    @Override
    public List<AssignmentStudentRecord> findRecordsByClassroomAndStudent(Integer classroomId, Integer studentId) {
        if (classroomId == null || studentId == null) return Collections.emptyList();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.assignment a
                LEFT JOIN FETCH r.finalSubmission fs
                WHERE a.classroom.id = :classroomId
                  AND r.student.id = :studentId
                ORDER BY a.createdAtUtc DESC, a.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("classroomId", classroomId)
                .setParameter("studentId", studentId)
                .list();
    }

    @Override
    public List<AssignmentStudentRecord> findRecordsByClassroomIdsAndStudent(List<Integer> classroomIds, Integer studentId) {
        if (classroomIds == null || classroomIds.isEmpty() || studentId == null) return Collections.emptyList();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.assignment a
                JOIN FETCH a.classroom c
                LEFT JOIN FETCH r.finalSubmission fs
                WHERE c.id IN (:classroomIds)
                  AND r.student.id = :studentId
                ORDER BY a.dueAtUtc ASC, a.createdAtUtc DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("classroomIds", classroomIds)
                .setParameter("studentId", studentId)
                .list();
    }

    @Override
    public Optional<AssignmentStudentRecord> findRecordByAssignmentAndStudent(Integer assignmentId, Integer studentId) {
        if (assignmentId == null || studentId == null) return Optional.empty();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.student s
                LEFT JOIN FETCH r.finalSubmission fs
                WHERE r.assignment.id = :assignmentId
                  AND r.student.id = :studentId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .uniqueResultOptional();
    }

    @Override
    public Optional<AssignmentStudentRecord> findRecordByIdForUpdate(Integer recordId) {
        if (recordId == null) return Optional.empty();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.student s
                JOIN FETCH r.assignment a
                JOIN FETCH a.classroom c
                WHERE r.id = :recordId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("recordId", recordId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .uniqueResultOptional();
    }

    @Override
    public Optional<AssignmentStudentRecord> findRecordById(Integer recordId) {
        if (recordId == null) return Optional.empty();
        String hql = """
                SELECT rec FROM AssignmentStudentRecord rec
                JOIN FETCH rec.assignment a
                JOIN FETCH rec.student s
                LEFT JOIN FETCH rec.finalSubmission fs
                WHERE rec.id = :recordId
                """;
        return sessionFactory.getCurrentSession().createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("recordId", recordId).uniqueResultOptional();
    }

    @Override
    public Optional<AssignmentStudentRecord> findRecordByAssignmentAndStudentForUpdate(Integer assignmentId, Integer studentId) {
        if (assignmentId == null || studentId == null) return Optional.empty();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.student s
                LEFT JOIN FETCH r.finalSubmission fs
                WHERE r.assignment.id = :assignmentId
                  AND r.student.id = :studentId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .uniqueResultOptional();
    }

    @Override
    public AssignmentStudentRecord saveRecord(AssignmentStudentRecord record) {
        if (record == null) return null;
        Session session = sessionFactory.getCurrentSession();
        if (record.getId() == null) {
            session.persist(record);
            return record;
        }
        return (AssignmentStudentRecord) session.merge(record);
    }

    @Override
    public void deleteRecord(AssignmentStudentRecord record) {
        if (record == null || record.getId() == null) return;
        Session session = sessionFactory.getCurrentSession();
        Integer recordId = record.getId();
        Integer assignmentId = record.getAssignment() != null ? record.getAssignment().getId() : null;
        Integer studentId = record.getStudent() != null ? record.getStudent().getId() : null;

        session.createQuery("UPDATE GradeChangeHistory g SET g.assignmentRecord = null WHERE g.assignmentRecord.id = :rid")
                .setParameter("rid", recordId)
                .executeUpdate();
        if (assignmentId != null && studentId != null) {
            session.createQuery("DELETE FROM Notification n WHERE n.assignment.id = :aid AND n.user.id = :uid")
                    .setParameter("aid", assignmentId)
                    .setParameter("uid", studentId)
                    .executeUpdate();
        }
        AssignmentStudentRecord managed = session.get(AssignmentStudentRecord.class, recordId);
        if (managed != null) {
            session.remove(managed);
        }
    }

    @Override
    public List<Submission> findSubmissionsByAssignmentAndStudent(Integer assignmentId, Integer studentId) {
        if (assignmentId == null || studentId == null) return Collections.emptyList();
        String hql = """
                SELECT s
                FROM Submission s
                JOIN FETCH s.student st
                LEFT JOIN FETCH s.gradedBy gb
                WHERE s.assignment.id = :assignmentId
                  AND s.student.id = :studentId
                ORDER BY s.attemptNo DESC, s.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Submission.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .list();
    }

    @Override
    public Optional<Submission> findSubmissionByIdWithAssignment(Integer submissionId) {
        if (submissionId == null) return Optional.empty();
        String hql = """
                SELECT s
                FROM Submission s
                JOIN FETCH s.student st
                JOIN FETCH s.assignment a
                JOIN FETCH a.classroom c
                LEFT JOIN FETCH c.teacher
                WHERE s.id = :submissionId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, Submission.class)
                .setParameter("submissionId", submissionId)
                .uniqueResultOptional();
    }

    @Override
    public int findMaxAttemptNo(Integer assignmentId, Integer studentId) {
        if (assignmentId == null || studentId == null) return 0;
        String hql = """
                SELECT COALESCE(MAX(s.attemptNo), 0)
                FROM Submission s
                WHERE s.assignment.id = :assignmentId
                  AND s.student.id = :studentId
                """;
        Integer maxVal = sessionFactory.getCurrentSession()
                .createQuery(hql, Integer.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .uniqueResult();
        return maxVal != null ? maxVal : 0;
    }

    @Override
    public Submission saveSubmission(Submission submission) {
        if (submission == null) return null;
        Session session = sessionFactory.getCurrentSession();
        if (submission.getId() == null) {
            session.persist(submission);
            return submission;
        }
        return (Submission) session.merge(submission);
    }

    @Override
    public void saveGradeHistory(GradeChangeHistory history) {
        if (history != null) {
            sessionFactory.getCurrentSession().persist(history);
        }
    }

    @Override
    public List<AssignmentStudentRecord> findNotSubmittedOverdueRecords(Instant now) {
        if (now == null) return Collections.emptyList();
        String hql = """
                SELECT r
                FROM AssignmentStudentRecord r
                JOIN FETCH r.student s
                JOIN FETCH r.assignment a
                JOIN FETCH a.classroom c
                WHERE r.status = :notSubmitted
                  AND a.dueAtUtc IS NOT NULL
                  AND a.dueAtUtc <= :now
                  AND c.archived = false
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("notSubmitted", RecordStatus.NOT_SUBMITTED)
                .setParameter("now", now)
                .list();
    }
}
