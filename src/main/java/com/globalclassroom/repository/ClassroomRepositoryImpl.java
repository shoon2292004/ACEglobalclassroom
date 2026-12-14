package com.globalclassroom.repository;

import com.globalclassroom.entity.Announcement;
import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ClassroomRepositoryImpl implements ClassroomRepository {

	private final SessionFactory sessionFactory;

	@Autowired
	public ClassroomRepositoryImpl(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	@Override
	public Classroom saveClassroom(Classroom classroom) {
		if (classroom.getId() == null) {
			sessionFactory.getCurrentSession().persist(classroom);
			return classroom;
		}
		return (Classroom) sessionFactory.getCurrentSession().merge(classroom);
	}

	@Override
	public ClassroomMember saveMember(ClassroomMember member) {
		if (member.getId() == null) {
			sessionFactory.getCurrentSession().persist(member);
			return member;
		}
		return (ClassroomMember) sessionFactory.getCurrentSession().merge(member);
	}

	@Override
	public Optional<Classroom> findByClassCode(String classCode) {
		if (classCode == null || classCode.isBlank()) {
			return Optional.empty();
		}

		String hql = """
				SELECT c
				FROM Classroom c
				LEFT JOIN FETCH c.teacher t
				WHERE LOWER(c.classCode) = LOWER(:classCode)
				""";

		return sessionFactory.getCurrentSession().createQuery(hql, Classroom.class)
				.setParameter("classCode", classCode.trim()).uniqueResultOptional();
	}

	@Override
	public boolean isUserAlreadyMember(Long classroomId, Long userId) {
		if (classroomId == null || userId == null) {
			return false;
		}

		String hql = """
				SELECT COUNT(cm.id)
				FROM ClassroomMember cm
				WHERE cm.classroom.id = :classroomId
				  AND cm.user.id = :userId
				  AND LOWER(cm.status) = 'active'
				""";

		Long count = sessionFactory.getCurrentSession().createQuery(hql, Long.class)
				.setParameter("classroomId", classroomId.intValue()).setParameter("userId", userId.intValue())
				.uniqueResult();

		return count != null && count > 0;
	}

	@Override
	public Optional<Classroom> findById(Long classroomId) {
		if (classroomId == null) {
			return Optional.empty();
		}
		Classroom classroom = sessionFactory.getCurrentSession().get(Classroom.class, classroomId.intValue());
		return Optional.ofNullable(classroom);
	}

	@Override
	public void updateArchiveStatus(Integer classroomId, boolean archived) {
		if (classroomId == null) {
			return;
		}

		String hql = """
				UPDATE Classroom c
				SET c.archived = :archived
				WHERE c.id = :classroomId
				""";

		sessionFactory.getCurrentSession().createQuery(hql).setParameter("archived", archived)
				.setParameter("classroomId", classroomId).executeUpdate();
	}

	@Override
	public void updateAppearance(Integer classroomId, String bannerTheme, String bannerImageUrl) {
		if (classroomId == null) {
			return;
		}

		String hql = """
				UPDATE Classroom c
				SET c.bannerTheme = :bannerTheme,
				    c.bannerImageUrl = :bannerImageUrl
				WHERE c.id = :classroomId
				""";

		sessionFactory.getCurrentSession().createQuery(hql)
				.setParameter("bannerTheme", bannerTheme)
				.setParameter("bannerImageUrl", bannerImageUrl)
				.setParameter("classroomId", classroomId)
				.executeUpdate();
	}

	@Override
	public void deleteClassroom(Classroom classroom) {
		if (classroom == null || classroom.getId() == null) {
			return;
		}
		Integer classroomId = classroom.getId();
		Session session = sessionFactory.getCurrentSession();

		List<Integer> announcementIds = session.createQuery(
				"SELECT a.id FROM Announcement a WHERE a.classroom.id = :classroomId", Integer.class)
				.setParameter("classroomId", classroomId)
				.list();

		List<Integer> assignmentIds = session.createQuery(
				"SELECT asg.id FROM Assignment asg WHERE asg.classroom.id = :classroomId", Integer.class)
				.setParameter("classroomId", classroomId)
				.list();

		List<Integer> materialIds = session.createQuery(
				"SELECT m.id FROM Material m WHERE m.classroom.id = :classroomId", Integer.class)
				.setParameter("classroomId", classroomId)
				.list();

		List<Integer> periodIds = session.createQuery(
				"SELECT gp.id FROM GradingPeriod gp WHERE gp.classroom.id = :classroomId", Integer.class)
				.setParameter("classroomId", classroomId)
				.list();

		// Remove existing notifications tied to this classroom or its announcements/assignments
		session.createQuery("DELETE FROM Notification n WHERE n.classroom.id = :classroomId")
				.setParameter("classroomId", classroomId)
				.executeUpdate();
		if (!announcementIds.isEmpty()) {
			session.createQuery("DELETE FROM Notification n WHERE n.announcement.id IN (:ids)")
					.setParameterList("ids", announcementIds)
					.executeUpdate();
		}
		if (!assignmentIds.isEmpty()) {
			session.createQuery("DELETE FROM Notification n WHERE n.assignment.id IN (:ids)")
					.setParameterList("ids", assignmentIds)
					.executeUpdate();
		}

		session.createQuery("DELETE FROM ClassroomInvitation ci WHERE ci.classroom.id = :classroomId")
				.setParameter("classroomId", classroomId)
				.executeUpdate();

		session.createQuery("DELETE FROM ClassroomMember cm WHERE cm.classroom.id = :classroomId")
				.setParameter("classroomId", classroomId)
				.executeUpdate();

		// Delete report card snapshots before assignments (ReportCardItem references Assignment)
		if (!periodIds.isEmpty()) {
			List<Integer> reportCardIds = session.createQuery(
					"SELECT rc.id FROM ReportCard rc WHERE rc.gradingPeriod.id IN (:pids)", Integer.class)
					.setParameterList("pids", periodIds)
					.list();
			if (!reportCardIds.isEmpty()) {
				session.createQuery("DELETE FROM ReportCardItem rci WHERE rci.reportCard.id IN (:rcIds)")
						.setParameterList("rcIds", reportCardIds)
						.executeUpdate();
			}
			session.createQuery("DELETE FROM ReportCard rc WHERE rc.gradingPeriod.id IN (:pids)")
					.setParameterList("pids", periodIds)
					.executeUpdate();
			session.createQuery("DELETE FROM GradingPeriod gp WHERE gp.classroom.id = :classroomId")
					.setParameter("classroomId", classroomId)
					.executeUpdate();
		}

		// Unlink/delete classwork dependencies before removing assignments and materials
		if (!assignmentIds.isEmpty()) {
			session.createQuery("DELETE FROM ClassworkAttachment ca WHERE ca.assignment.id IN (:aids)")
					.setParameterList("aids", assignmentIds)
					.executeUpdate();

			session.createQuery("UPDATE AssignmentStudentRecord r SET r.finalSubmission = null WHERE r.assignment.id IN (:aids)")
					.setParameterList("aids", assignmentIds)
					.executeUpdate();

			List<Integer> recordIds = session.createQuery(
					"SELECT r.id FROM AssignmentStudentRecord r WHERE r.assignment.id IN (:aids)", Integer.class)
					.setParameterList("aids", assignmentIds)
					.list();
			if (!recordIds.isEmpty()) {
				session.createQuery("UPDATE GradeChangeHistory g SET g.assignmentRecord = null WHERE g.assignmentRecord.id IN (:recIds)")
						.setParameterList("recIds", recordIds)
						.executeUpdate();
			}

			List<Integer> submissionIds = session.createQuery(
					"SELECT s.id FROM Submission s WHERE s.assignment.id IN (:aids)", Integer.class)
					.setParameterList("aids", assignmentIds)
					.list();
			if (!submissionIds.isEmpty()) {
				session.createQuery("DELETE FROM GradeChangeHistory g WHERE g.submission.id IN (:subIds)")
						.setParameterList("subIds", submissionIds)
						.executeUpdate();
			}
		}

		if (!materialIds.isEmpty()) {
			session.createQuery("DELETE FROM ClassworkAttachment ca WHERE ca.material.id IN (:mids)")
					.setParameterList("mids", materialIds)
					.executeUpdate();
		}

		if (!announcementIds.isEmpty()) {
			List<Announcement> announcements = session.createQuery(
					"FROM Announcement a WHERE a.classroom.id = :classroomId", Announcement.class)
					.setParameter("classroomId", classroomId)
					.list();
			for (Announcement ann : announcements) {
				session.remove(ann);
			}
		}

		if (!assignmentIds.isEmpty()) {
			List<Assignment> assignments = session.createQuery(
					"FROM Assignment a WHERE a.classroom.id = :classroomId", Assignment.class)
					.setParameter("classroomId", classroomId)
					.list();
			for (Assignment assignment : assignments) {
				session.remove(assignment);
			}
		}

		if (!materialIds.isEmpty()) {
			session.createQuery("DELETE FROM Material m WHERE m.classroom.id = :classroomId")
					.setParameter("classroomId", classroomId)
					.executeUpdate();
		}

		session.flush();
		Classroom managed = session.get(Classroom.class, classroomId);
		if (managed != null) {
			session.remove(managed);
		}
		session.flush();
	}
}
