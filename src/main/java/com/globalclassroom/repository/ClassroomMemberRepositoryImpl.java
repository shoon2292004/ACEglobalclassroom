package com.globalclassroom.repository;

import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ClassroomMemberRepositoryImpl implements ClassroomMemberRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public ClassroomMemberRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<ClassroomMember> findByUserIdAndRoles(Long userId, List<String> roles) {
        if (userId == null || roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }

        List<ClassroomMemberRole> enumRoles = new ArrayList<>();
        for (String r : roles) {
            if (r != null && !r.isBlank()) {
                try {
                    enumRoles.add(ClassroomMemberRole.valueOf(r.trim().toUpperCase()));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        return findByUserIdAndRoleEnums(userId, enumRoles);
    }

    @Override
    public List<ClassroomMember> findByUserIdAndRoleEnums(Long userId, List<ClassroomMemberRole> roles) {
        if (userId == null || roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }

        String hql = """
                SELECT DISTINCT cm
                FROM ClassroomMember cm
                JOIN FETCH cm.classroom c
                LEFT JOIN FETCH c.teacher t
                WHERE cm.user.id = :userId
                  AND cm.role IN (:roles)
                  AND LOWER(cm.status) = 'active'
                ORDER BY c.id DESC
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("userId", userId.intValue())
                .setParameterList("roles", roles)
                .list();
    }

    @Override
    public long countStudentsByClassroomId(Long classroomId) {
        if (classroomId == null) {
            return 0L;
        }

        String hql = """
                SELECT COUNT(cm.id)
                FROM ClassroomMember cm
                WHERE cm.classroom.id = :classroomId
                  AND cm.role = :studentRole
                  AND LOWER(cm.status) = 'active'
                """;

        Long count = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("classroomId", classroomId.intValue())
                .setParameter("studentRole", ClassroomMemberRole.STUDENT)
                .uniqueResult();

        return count != null ? count : 0L;
    }

    @Override
    public Map<Integer, Long> countStudentsByClassroomIds(List<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyMap();
        }

        String hql = """
                SELECT cm.classroom.id, COUNT(cm.id)
                FROM ClassroomMember cm
                WHERE cm.classroom.id IN (:classroomIds)
                  AND cm.role = :studentRole
                  AND LOWER(cm.status) = 'active'
                GROUP BY cm.classroom.id
                """;

        List<Object[]> rows = sessionFactory.getCurrentSession()
                .createQuery(hql, Object[].class)
                .setParameterList("classroomIds", classroomIds)
                .setParameter("studentRole", ClassroomMemberRole.STUDENT)
                .list();

        Map<Integer, Long> counts = new HashMap<>(rows.size());
        for (Object[] row : rows) {
            if (row[0] instanceof Integer cid && row[1] instanceof Long cnt) {
                counts.put(cid, cnt);
            }
        }
        return counts;
    }

    @Override
    public Optional<ClassroomMember> findActiveMembership(Integer classroomId, Integer userId) {
        if (classroomId == null || userId == null) {
            return Optional.empty();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                WHERE cm.classroom.id = :classroomId
                  AND cm.user.id = :userId
                  AND LOWER(cm.status) = 'active'
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .setParameter("userId", userId)
                .uniqueResultOptional();
    }

    @Override
    public boolean existsActiveMember(Integer classroomId, Integer userId) {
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

        Long count = sessionFactory.getCurrentSession()
                .createQuery(hql, Long.class)
                .setParameter("classroomId", classroomId)
                .setParameter("userId", userId)
                .uniqueResult();

        return count != null && count > 0;
    }

    @Override
    public Optional<ClassroomMember> findMembershipAnyStatus(Integer classroomId, Integer userId) {
        if (classroomId == null || userId == null) {
            return Optional.empty();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                WHERE cm.classroom.id = :classroomId
                  AND cm.user.id = :userId
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .setParameter("userId", userId)
                .uniqueResultOptional();
    }

    @Override
    public List<ClassroomMember> findActiveStudentsByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                JOIN FETCH cm.user u
                WHERE cm.classroom.id = :classroomId
                  AND cm.role = :studentRole
                  AND LOWER(cm.status) = 'active'
                ORDER BY u.fullName ASC
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .setParameter("studentRole", ClassroomMemberRole.STUDENT)
                .list();
    }

    @Override
    public List<ClassroomMember> findActiveMembersByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                JOIN FETCH cm.user u
                WHERE cm.classroom.id = :classroomId
                  AND LOWER(cm.status) = 'active'
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .list();
    }

    @Override
    public List<ClassroomMember> findActiveMembersOrdered(Integer classroomId, boolean sortByNameAsc) {
        if (classroomId == null) {
            return Collections.emptyList();
        }

        String orderBy = sortByNameAsc
                ? "ORDER BY LOWER(u.fullName) ASC, cm.id ASC"
                : "ORDER BY cm.joinedAtUtc ASC, cm.id ASC";

        String hql = "SELECT cm FROM ClassroomMember cm " +
                     "JOIN FETCH cm.user u " +
                     "WHERE cm.classroom.id = :classroomId " +
                     "AND LOWER(cm.status) = 'active' " +
                     orderBy;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .list();
    }

    @Override
    public Optional<ClassroomMember> findByIdAndClassroomId(Integer memberId, Integer classroomId) {
        if (memberId == null || classroomId == null) {
            return Optional.empty();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                JOIN FETCH cm.user u
                WHERE cm.id = :memberId
                  AND cm.classroom.id = :classroomId
                  AND LOWER(cm.status) = 'active'
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("memberId", memberId)
                .setParameter("classroomId", classroomId)
                .uniqueResultOptional();
    }

    @Override
    public List<ClassroomMember> findActiveStudentsByMemberIds(Integer classroomId, List<Integer> memberIds) {
        if (classroomId == null || memberIds == null || memberIds.isEmpty()) {
            return Collections.emptyList();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                JOIN FETCH cm.user u
                WHERE cm.classroom.id = :classroomId
                  AND cm.id IN (:memberIds)
                  AND cm.role = :studentRole
                  AND LOWER(cm.status) = 'active'
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .setParameterList("memberIds", memberIds)
                .setParameter("studentRole", ClassroomMemberRole.STUDENT)
                .list();
    }

    @Override
    public Optional<ClassroomMember> findActiveMemberByClassroomIdAndEmailIgnoreCase(Integer classroomId, String email) {
        if (classroomId == null || email == null || email.isBlank()) {
            return Optional.empty();
        }

        String hql = """
                SELECT cm
                FROM ClassroomMember cm
                JOIN FETCH cm.user u
                WHERE cm.classroom.id = :classroomId
                  AND LOWER(u.email) = LOWER(:email)
                  AND LOWER(cm.status) = 'active'
                """;

        return sessionFactory.getCurrentSession()
                .createQuery(hql, ClassroomMember.class)
                .setParameter("classroomId", classroomId)
                .setParameter("email", email.trim())
                .uniqueResultOptional();
    }

    @Override
    public void save(ClassroomMember member) {
        if (member == null) return;
        if (member.getId() == null) {
            sessionFactory.getCurrentSession().persist(member);
        } else {
            sessionFactory.getCurrentSession().merge(member);
        }
    }
}
