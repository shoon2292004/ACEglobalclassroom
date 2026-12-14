package com.globalclassroom.repository;

import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.GradeChangeHistory;
import com.globalclassroom.entity.GradingPeriod;
import com.globalclassroom.entity.ReportCard;
import com.globalclassroom.entity.ReportCardStatus;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class GradingRepositoryImpl implements GradingRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public GradingRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<GradingPeriod> findPeriodsByClassroomId(Integer classroomId) {
        if (classroomId == null) return Collections.emptyList();
        String hql = """
                SELECT gp
                FROM GradingPeriod gp
                JOIN FETCH gp.classroom c
                WHERE c.id = :classroomId
                ORDER BY gp.startDate DESC, gp.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, GradingPeriod.class)
                .setParameter("classroomId", classroomId)
                .list();
    }

    @Override
    public Optional<GradingPeriod> findPeriodById(Integer periodId) {
        if (periodId == null) return Optional.empty();
        String hql = """
                SELECT gp
                FROM GradingPeriod gp
                JOIN FETCH gp.classroom c
                WHERE gp.id = :periodId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, GradingPeriod.class)
                .setParameter("periodId", periodId)
                .uniqueResultOptional();
    }

    @Override
    public GradingPeriod savePeriod(GradingPeriod period) {
        Session session = sessionFactory.getCurrentSession();
        if (period.getId() == null) {
            session.persist(period);
            return period;
        }
        return (GradingPeriod) session.merge(period);
    }

    @Override
    public List<ReportCard> findReportCardsByPeriodId(Integer periodId) {
        if (periodId == null) return Collections.emptyList();
        String hql = """
                SELECT DISTINCT rc
                FROM ReportCard rc
                JOIN FETCH rc.student s
                LEFT JOIN FETCH rc.reviewedBy rb
                JOIN FETCH rc.gradingPeriod gp
                WHERE gp.id = :periodId
                ORDER BY s.fullName ASC, rc.id ASC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ReportCard.class)
                .setParameter("periodId", periodId)
                .list();
    }

    @Override
    public List<ReportCard> findPublishedReportCardsByClassroomAndStudent(Integer classroomId, Integer studentId) {
        if (classroomId == null || studentId == null) return Collections.emptyList();
        String hql = """
                SELECT DISTINCT rc
                FROM ReportCard rc
                JOIN FETCH rc.student s
                LEFT JOIN FETCH rc.reviewedBy rb
                JOIN FETCH rc.gradingPeriod gp
                WHERE gp.classroom.id = :classroomId
                  AND s.id = :studentId
                  AND rc.status = :published
                ORDER BY gp.startDate DESC, rc.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ReportCard.class)
                .setParameter("classroomId", classroomId)
                .setParameter("studentId", studentId)
                .setParameter("published", ReportCardStatus.PUBLISHED)
                .list();
    }

    @Override
    public Optional<ReportCard> findReportCardByIdWithItems(Integer reportCardId) {
        if (reportCardId == null) return Optional.empty();
        String hql = """
                SELECT DISTINCT rc
                FROM ReportCard rc
                JOIN FETCH rc.student s
                LEFT JOIN FETCH rc.reviewedBy rb
                JOIN FETCH rc.gradingPeriod gp
                JOIN FETCH gp.classroom c
                LEFT JOIN FETCH rc.items item
                LEFT JOIN FETCH item.assignment a
                WHERE rc.id = :reportCardId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ReportCard.class)
                .setParameter("reportCardId", reportCardId)
                .uniqueResultOptional();
    }

    @Override
    public Optional<ReportCard> findReportCardByPeriodAndStudent(Integer periodId, Integer studentId) {
        if (periodId == null || studentId == null) return Optional.empty();
        String hql = """
                SELECT rc
                FROM ReportCard rc
                JOIN FETCH rc.student s
                JOIN FETCH rc.gradingPeriod gp
                WHERE gp.id = :periodId
                  AND s.id = :studentId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, ReportCard.class)
                .setParameter("periodId", periodId)
                .setParameter("studentId", studentId)
                .uniqueResultOptional();
    }

    @Override
    public ReportCard saveReportCard(ReportCard reportCard) {
        Session session = sessionFactory.getCurrentSession();
        if (reportCard.getId() == null) {
            session.persist(reportCard);
            return reportCard;
        }
        return (ReportCard) session.merge(reportCard);
    }

    @Override
    public void deleteReportCardItems(Integer reportCardId) {
        if (reportCardId == null) return;
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM ReportCardItem rci WHERE rci.reportCard.id = :rcId")
                .setParameter("rcId", reportCardId)
                .executeUpdate();
    }

    @Override
    public List<GradeChangeHistory> findGradeHistoryBySubmissionId(Integer submissionId) {
        if (submissionId == null) return Collections.emptyList();
        String hql = """
                SELECT gch
                FROM GradeChangeHistory gch
                JOIN FETCH gch.changedBy cb
                JOIN FETCH gch.submission sub
                JOIN FETCH sub.assignment a
                WHERE sub.id = :submissionId
                ORDER BY gch.changedAtUtc DESC, gch.id DESC
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, GradeChangeHistory.class)
                .setParameter("submissionId", submissionId)
                .list();
    }

    @Override
    public List<GradeChangeHistory> findGradeHistoryByRecordId(Integer recordId) {
        if (recordId == null) return Collections.emptyList();
        String hql = """
                SELECT h FROM GradeChangeHistory h
                JOIN FETCH h.changedBy cb
                LEFT JOIN FETCH h.submission sub
                JOIN FETCH h.assignmentRecord rec
                JOIN FETCH rec.assignment a
                WHERE rec.id = :recordId
                ORDER BY h.changedAtUtc DESC, h.id DESC
                """;
        return sessionFactory.getCurrentSession().createQuery(hql, GradeChangeHistory.class)
                .setParameter("recordId", recordId).list();
    }

    @Override
    public List<Integer> findGradeHistoryRecordIdsByClassroomId(Integer classroomId) {
        if (classroomId == null) return Collections.emptyList();
        return sessionFactory.getCurrentSession().createQuery("""
                SELECT DISTINCT h.assignmentRecord.id FROM GradeChangeHistory h
                WHERE h.assignmentRecord.assignment.classroom.id = :classroomId
                """, Integer.class).setParameter("classroomId", classroomId).list();
    }

    @Override
    public List<AssignmentStudentRecord> findRecordsByClassroomId(Integer classroomId) {
        if (classroomId == null) return Collections.emptyList();
        String hql = """
                SELECT DISTINCT rec
                FROM AssignmentStudentRecord rec
                JOIN FETCH rec.assignment a
                JOIN FETCH rec.student s
                LEFT JOIN FETCH rec.finalSubmission fs
                WHERE a.classroom.id = :classroomId
                """;
        return sessionFactory.getCurrentSession()
                .createQuery(hql, AssignmentStudentRecord.class)
                .setParameter("classroomId", classroomId)
                .list();
    }
}
