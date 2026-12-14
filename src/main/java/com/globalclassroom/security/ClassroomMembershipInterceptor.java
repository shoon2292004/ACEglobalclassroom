package com.globalclassroom.security;

import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.entity.ClassworkAttachment;
import com.globalclassroom.repository.AnnouncementRepository;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.ClassworkAttachmentRepository;
import com.globalclassroom.repository.GradingRepository;
import com.globalclassroom.repository.MaterialRepository;
import com.globalclassroom.repository.AssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Enforces active classroom membership for classroom and classwork resource URLs. */
public class ClassroomMembershipInterceptor implements HandlerInterceptor {
    private static final Pattern CLASSROOM_ID_PATH = Pattern.compile("/classroom/(?:api/banners/|reportcard/)(\\d+)(?:/|$)");
    private static final Pattern REPORT_CARD_PATH = Pattern.compile("/classroom/reportcard/(\\d+)/(?:history|certificate|report)(?:/|$)");
    private static final Pattern ATTACHMENT_PATH = Pattern.compile("/classroom/api/announcements/attachments/(\\d+)(?:/|$)");
    private static final Pattern MATERIAL_PATH = Pattern.compile("/(?:files/materials|classroom/classwork/materials)/(\\d+)(?:/|$)");
    private static final Pattern CLASSWORK_ATTACHMENT_PATH = Pattern.compile("/files/classwork/attachments/(\\d+)(?:/|$)");
    private static final Pattern SUBMISSION_PATH = Pattern.compile("/files/submissions/(\\d+)(?:/|$)");

    private final ClassroomMemberRepository members;
    private final ClassroomRepository classrooms;
    private final AssignmentRepository assignments;
    private final MaterialRepository materials;
    private final ClassworkAttachmentRepository attachments;
    private final AnnouncementRepository announcements;
    private final GradingRepository grading;
    private final TransactionTemplate transactions;

    @Autowired
    public ClassroomMembershipInterceptor(ClassroomMemberRepository members, ClassroomRepository classrooms,
            AssignmentRepository assignments, MaterialRepository materials,
            ClassworkAttachmentRepository attachments, AnnouncementRepository announcements,
            GradingRepository grading, PlatformTransactionManager transactionManager) {
        this.members = members;
        this.classrooms = classrooms;
        this.assignments = assignments;
        this.materials = materials;
        this.attachments = attachments;
        this.announcements = announcements;
        this.grading = grading;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Object loggedIn = session == null ? null : session.getAttribute("loggedInUser");
        if (!(loggedIn instanceof UserResponseDto)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        UserResponseDto user = (UserResponseDto) loggedIn;
        String uri = request.getRequestURI().substring(request.getContextPath().length());
        Integer classroomId;
        try {
            classroomId = resolveClassroomId(request, uri);
        } catch (IllegalArgumentException invalidId) {
            return renderError(request, response, 400, "Invalid Request", "Invalid classroom ID");
        }
        if (classroomId == null) return true; // unrelated /classroom endpoint, e.g. join or create

        final Integer resolvedId = classroomId;
        Boolean exists = inTransaction(() -> classrooms.findById((long) resolvedId).isPresent());
        if (!Boolean.TRUE.equals(exists)) {
            return renderError(request, response, 404, "Classroom Not Found", "The classroom you are looking for could not be found.");
        }
        Boolean member = inTransaction(() -> members.existsActiveMember(resolvedId, user.getId()));
        if (!Boolean.TRUE.equals(member)) {
            return renderError(request, response, 403, "Access Denied", "You are not a member of this class.");
        }
        return true;
    }

    private Integer resolveClassroomId(HttpServletRequest request, String uri) {
        // /assignment/detail?id= refers to an assignment, while classroom tabs use classroom IDs.
        if (uri.endsWith("/assignment/detail")) {
            String assignmentId = request.getParameter("id");
            if (assignmentId == null || assignmentId.trim().isEmpty()) return null;
            Integer id = parseId(assignmentId);
            return inTransaction(() -> assignments.findByIdWithClassroom(id).map(a -> a.getClassroom().getId()).orElse(-1));
        }
        String raw = request.getParameter("id");
        if (raw == null || raw.trim().isEmpty()) raw = request.getParameter("classroomId");
        if (raw != null && !raw.trim().isEmpty()) return parseId(raw);

        Matcher matcher = REPORT_CARD_PATH.matcher(uri);
        if (matcher.find()) {
            Integer reportCardId = parseId(matcher.group(1));
            return inTransaction(() -> grading.findReportCardByIdWithItems(reportCardId)
                    .map(card -> card.getGradingPeriod().getClassroom().getId()).orElse(-1));
        }
        matcher = ATTACHMENT_PATH.matcher(uri);
        if (matcher.find()) {
            Integer attachmentId = parseId(matcher.group(1));
            return inTransaction(() -> announcements.findAttachmentById(attachmentId)
                    .map(a -> a.getAnnouncement().getClassroom().getId()).orElse(-1));
        }
        matcher = MATERIAL_PATH.matcher(uri);
        if (matcher.find()) {
            Integer materialId = parseId(matcher.group(1));
            return inTransaction(() -> materials.findByIdWithClassroom(materialId)
                    .map(m -> m.getClassroom().getId()).orElse(-1));
        }
        matcher = CLASSWORK_ATTACHMENT_PATH.matcher(uri);
        if (matcher.find()) {
            Integer attachmentId = parseId(matcher.group(1));
            return inTransaction(() -> attachments.findByIdWithParents(attachmentId).map(this::classroomId).orElse(-1));
        }
        matcher = SUBMISSION_PATH.matcher(uri);
        if (matcher.find()) {
            Integer submissionId = parseId(matcher.group(1));
            return inTransaction(() -> assignments.findSubmissionByIdWithAssignment(submissionId)
                    .map(s -> s.getAssignment().getClassroom().getId()).orElse(-1));
        }
        matcher = CLASSROOM_ID_PATH.matcher(uri);
        if (matcher.find()) return parseId(matcher.group(1));

        return null;
    }

    private Integer classroomId(ClassworkAttachment attachment) {
        if (attachment.getAssignment() != null) return attachment.getAssignment().getClassroom().getId();
        if (attachment.getMaterial() != null) return attachment.getMaterial().getClassroom().getId();
        return null;
    }

    private Integer parseId(String value) {
        try {
            int id = Integer.parseInt(value.trim());
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid ID", ex);
        }
    }

    private <T> T inTransaction(Supplier<T> work) {
        return transactions.execute(status -> work.get());
    }

    private boolean renderError(HttpServletRequest request, HttpServletResponse response, int status,
                                String title, String message) throws Exception {
        response.setStatus(status);
        request.setAttribute("errorCode", status);
        request.setAttribute("errorTitle", title);
        request.setAttribute("errorMessage", message);
        String jsp = status == 400 ? "/WEB-INF/views/error/400.jsp"
                : status == 404 ? "/WEB-INF/views/error/404.jsp" : "/WEB-INF/views/error/403.jsp";
        request.getRequestDispatcher(jsp).forward(request, response);
        return false;
    }
}
