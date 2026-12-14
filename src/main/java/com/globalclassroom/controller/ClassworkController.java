package com.globalclassroom.controller;

import com.globalclassroom.dto.AssignmentDetailPageDto;
import com.globalclassroom.dto.AssignmentSaveDto;
import com.globalclassroom.dto.ClassworkPageDto;
import com.globalclassroom.dto.FileDownloadDto;
import com.globalclassroom.dto.ToReviewPageDto;
import com.globalclassroom.dto.TodoPageDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.mapper.ClassworkMapper;
import com.globalclassroom.model.AssignmentFormModel;
import com.globalclassroom.model.GradeSubmissionFormModel;
import com.globalclassroom.model.MaterialFormModel;
import com.globalclassroom.model.RequestReviewFormModel;
import com.globalclassroom.model.StudentRequestFormModel;
import com.globalclassroom.model.SubmissionFormModel;
import com.globalclassroom.service.ClassworkService;
import com.globalclassroom.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.nio.charset.StandardCharsets;

@Controller
public class ClassworkController {

    private final ClassworkService classworkService;
    private final DashboardService dashboardService;
    private final ClassworkMapper classworkMapper;

    @Autowired
    public ClassworkController(ClassworkService classworkService,
                               DashboardService dashboardService,
                               ClassworkMapper classworkMapper) {
        this.classworkService = classworkService;
        this.dashboardService = dashboardService;
        this.classworkMapper = classworkMapper;
    }

    @GetMapping("/assignment")
    public String legacyAssignmentRedirect(@RequestParam(value = "classId", required = false) Integer classId) {
        if (classId != null) {
            return "redirect:/classroom/classwork?id=" + classId;
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/classroom/classwork")
    public String showClassworkTab(@RequestParam("id") Integer classroomId,
                                   @RequestParam(value = "materialId", required = false) Integer materialId,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            ClassworkPageDto page = classworkService.getClassworkPage(classroomId, userId);
            populateSidebarAndBanner(model, userId, page.getClassroom());
            model.addAttribute("page", page);
            model.addAttribute("classroom", page.getClassroom());
            model.addAttribute("isTeacherOrOwner", page.isTeacherOrOwner());
            model.addAttribute("isStudent", page.isStudent());
            model.addAttribute("focusMaterialId", materialId);
            return "classroom/classwork";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/classroom/classwork/assignment/save")
    public String saveAssignment(@ModelAttribute AssignmentFormModel form,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer classroomId = form != null ? form.getClassroomId() : null;
        try {
            boolean isNew = form.getAssignmentId() == null;
            classworkService.saveAssignment(classworkMapper.toAssignmentSaveDto(form), userId);
            redirectAttributes.addFlashAttribute("successMessage",
                    isNew ? "Assignment created and students notified." : "Assignment updated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return classroomId != null ? "redirect:/classroom/classwork?id=" + classroomId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/{assignmentId}/edit")
    public String editAssignment(@PathVariable("assignmentId") Integer assignmentId,
                                 @ModelAttribute AssignmentFormModel form,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        if (form == null) {
            return "redirect:/dashboard";
        }
        form.setAssignmentId(assignmentId);
        Integer classroomId = form.getClassroomId();
        try {
            AssignmentSaveDto update = classworkMapper.toAssignmentSaveDto(form);
            update.setAssignmentId(assignmentId);
            classworkService.saveAssignment(update, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment updated");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        if ("detail".equalsIgnoreCase(form.getReturnTo())) {
            return "redirect:/assignment/detail?id=" + assignmentId;
        }
        if (classroomId == null) {
            try {
                AssignmentDetailPageDto detail = classworkService.getAssignmentDetail(assignmentId, userId);
                if (detail != null && detail.getClassroom() != null) {
                    classroomId = detail.getClassroom().getId();
                }
            } catch (Exception ignored) {
            }
        }
        return classroomId != null ? "redirect:/classroom/classwork?id=" + classroomId : "redirect:/assignment/detail?id=" + assignmentId;
    }

    @PostMapping("/classroom/classwork/assignment/delete")
    public String deleteAssignment(@RequestParam("assignmentId") Integer assignmentId,
                                   @RequestParam(value = "classroomId", required = false) Integer classroomId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            Integer resolvedClassroomId = classworkService.deleteAssignment(assignmentId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment deleted.");
            return "redirect:/classroom/classwork?id=" + resolvedClassroomId;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return classroomId != null ? "redirect:/classroom/classwork?id=" + classroomId : "redirect:/dashboard";
        }
    }

    @PostMapping("/classroom/classwork/material/save")
    public String saveMaterial(@ModelAttribute MaterialFormModel form,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer classroomId = form != null ? form.getClassroomId() : null;
        try {
            boolean isNew = form.getMaterialId() == null;
            classworkService.saveMaterial(classworkMapper.toMaterialSaveDto(form), userId);
            redirectAttributes.addFlashAttribute("successMessage",
                    isNew ? "Material posted and students notified." : "Material updated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return classroomId != null ? "redirect:/classroom/classwork?id=" + classroomId : "redirect:/dashboard";
    }

    @PostMapping("/classroom/classwork/material/delete")
    public String deleteMaterial(@RequestParam("materialId") Integer materialId,
                                 @RequestParam(value = "classroomId", required = false) Integer classroomId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            Integer resolvedClassroomId = classworkService.deleteMaterial(materialId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Material removed.");
            return "redirect:/classroom/classwork?id=" + resolvedClassroomId;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return classroomId != null ? "redirect:/classroom/classwork?id=" + classroomId : "redirect:/dashboard";
        }
    }

    @GetMapping({"/files/materials/{materialId}/view", "/files/materials/{materialId}/download",
            "/files/materials/{materialId}", "/classroom/classwork/materials/{materialId}/download"})
    public ResponseEntity<Resource> downloadMaterial(@PathVariable("materialId") Integer materialId,
                                                     @RequestParam(value = "index", required = false) Integer index,
                                                     javax.servlet.http.HttpServletRequest request,
                                                     HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            FileDownloadDto fileDto = classworkService.loadMaterialForDownload(materialId, index, userId);
            boolean inline = request != null && request.getRequestURI().endsWith("/view");
            return buildFileResponse(fileDto, inline);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping({"/files/classwork/attachments/{attachmentId}/view", "/files/classwork/attachments/{attachmentId}/download"})
    public ResponseEntity<Resource> downloadOrViewClassworkAttachment(@PathVariable("attachmentId") Integer attachmentId,
                                                                      javax.servlet.http.HttpServletRequest request,
                                                                      HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        try {
            FileDownloadDto fileDto = classworkService.loadClassworkAttachment(attachmentId, userId);
            boolean inline = request != null && request.getRequestURI().endsWith("/view");
            return buildFileResponse(fileDto, inline);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/assignment/detail")
    public String showAssignmentDetail(@RequestParam("id") Integer assignmentId,
                                       @RequestParam(value = "studentId", required = false) Integer studentId,
                                       @RequestParam(value = "studentName", required = false) String studentName,
                                       @RequestParam(value = "from", required = false) String from,
                                       HttpSession session,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            AssignmentDetailPageDto detail = classworkService.getAssignmentDetail(assignmentId, userId);
            populateSidebarAndBanner(model, userId, detail.getClassroom());
            model.addAttribute("detail", detail);
            model.addAttribute("classroom", detail.getClassroom());
            model.addAttribute("isTeacherOrOwner", detail.isTeacherOrOwner());
            model.addAttribute("isStudent", detail.isStudent());

            Integer selectedRecordId = null;
            if (detail.isTeacherOrOwner() && detail.getRosterRecords() != null) {
                for (com.globalclassroom.dto.TeacherStudentRecordDto rec : detail.getRosterRecords()) {
                    if (studentId != null && studentId.equals(rec.getStudentId())) {
                        selectedRecordId = rec.getRecordId();
                        break;
                    }
                    if (studentName != null && !studentName.isBlank()
                            && rec.getStudentName() != null
                            && rec.getStudentName().trim().equalsIgnoreCase(studentName.trim())) {
                        selectedRecordId = rec.getRecordId();
                        break;
                    }
                }
            }
            model.addAttribute("selectedRecordId", selectedRecordId);

            Integer cid = detail.getClassroom().getId();
            String cname = detail.getClassroom().getClassName();
            String safeFrom = from != null ? from.trim().toLowerCase() : "";
            String backUrl;
            String backLabel;
            switch (safeFrom) {
                case "to-review":
                    backUrl = "/classroom/to-review";
                    backLabel = "Back to To review";
                    break;
                case "to-do":
                    backUrl = "/classroom/to-do";
                    backLabel = "Back to To-do";
                    break;
                case "calendar":
                    backUrl = "/calendar";
                    backLabel = "Back to Calendar";
                    break;
                case "grades":
                    backUrl = "/classroom/grades?id=" + cid;
                    backLabel = cname + " · Grades";
                    break;
                case "stream":
                    backUrl = "/classroom/stream?id=" + cid;
                    backLabel = cname + " · Stream";
                    break;
                default:
                    backUrl = "/classroom/classwork?id=" + cid;
                    backLabel = cname + " · Classwork";
                    break;
            }
            model.addAttribute("backUrl", backUrl);
            model.addAttribute("backLabel", backLabel);

            return "assignment/assignment-detail";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/assignment/submit")
    public String submitWork(@ModelAttribute SubmissionFormModel form,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer assignmentId = form != null ? form.getAssignmentId() : null;
        try {
            classworkService.submitWork(classworkMapper.toSubmissionCreateDto(form), userId);
            redirectAttributes.addFlashAttribute("successMessage", "Work turned in successfully.");
        } catch (SecurityException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/unsubmit")
    public String unsubmitWork(@RequestParam("assignmentId") Integer assignmentId,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            classworkService.unsubmitWork(assignmentId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Submission unsubmitted. You may upload a new attempt.");
        } catch (SecurityException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/assignment/detail?id=" + assignmentId;
    }

    @PostMapping("/assignment/request")
    public String submitStudentRequest(@ModelAttribute StudentRequestFormModel form,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer assignmentId = form != null ? form.getAssignmentId() : null;
        try {
            classworkService.submitStudentRequest(classworkMapper.toStudentRequestDto(form), userId);
            redirectAttributes.addFlashAttribute("successMessage", "Your request has been sent to the teacher.");
        } catch (SecurityException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/request/review")
    public String reviewStudentRequest(@ModelAttribute RequestReviewFormModel form,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer assignmentId = form != null ? form.getAssignmentId() : null;
        try {
            Integer resolvedId = classworkService.reviewStudentRequest(classworkMapper.toRequestReviewDto(form), userId);
            assignmentId = resolvedId;
            redirectAttributes.addFlashAttribute("successMessage", "Student request reviewed.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/lock")
    public String toggleLock(@RequestParam("recordId") Integer recordId,
                             @RequestParam("lock") boolean lock,
                             @RequestParam(value = "assignmentId", required = false) Integer assignmentId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            Integer resolvedId = classworkService.toggleRecordLock(recordId, lock, userId);
            assignmentId = resolvedId;
            redirectAttributes.addFlashAttribute("successMessage",
                    lock ? "Student submission locked for grading." : "Student submission unlocked.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/grade")
    public String gradeSubmission(@ModelAttribute GradeSubmissionFormModel form,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer assignmentId = form != null ? form.getAssignmentId() : null;
        try {
            assignmentId = classworkService.gradeSubmission(classworkMapper.toGradeSubmissionDto(form), userId);
            redirectAttributes.addFlashAttribute("successMessage", "Grade saved and student notified.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/excuse")
    public String markStudentExcused(@RequestParam("recordId") Integer recordId,
                                     @RequestParam(value = "assignmentId", required = false) Integer assignmentId,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            assignmentId = classworkService.markStudentExcused(recordId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Student marked as excused.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @PostMapping("/assignment/unexcuse")
    public String removeStudentExcuse(@RequestParam("recordId") Integer recordId,
                                      @RequestParam(value = "assignmentId", required = false) Integer assignmentId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            assignmentId = classworkService.removeStudentExcuse(recordId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Excused status removed. The student can now be graded.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return assignmentId != null ? "redirect:/assignment/detail?id=" + assignmentId : "redirect:/dashboard";
    }

    @GetMapping({"/files/submissions/{submissionId}/view", "/files/submissions/{submissionId}/download",
            "/files/submissions/{submissionId}", "/assignment/submissions/{submissionId}/download"})
    public ResponseEntity<Resource> downloadOrViewSubmission(@PathVariable("submissionId") Integer submissionId,
                                                             @RequestParam(value = "index", required = false) Integer index,
                                                             javax.servlet.http.HttpServletRequest request,
                                                             HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            FileDownloadDto fileDto = classworkService.loadSubmissionForDownload(submissionId, index, userId);
            boolean inline = request != null && request.getRequestURI().endsWith("/view");
            return buildFileResponse(fileDto, inline);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping({"/classroom/to-review", "/to-review"})
    public String showToReview(@RequestParam(value = "classroomId", required = false) Integer classroomId,
                               HttpSession session,
                               Model model) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Long userLongId = userId.longValue();
        ToReviewPageDto page = classworkService.getToReviewPage(userId, classroomId);
        model.addAttribute("teachingClasses", page.getTeachingClasses());
        model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
        model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
        model.addAttribute("activePage", "to-review");
        model.addAttribute("page", page);
        return "classroom/to-review";
    }

    @GetMapping({"/classroom/to-do", "/to-do", "/todo"})
    public String showTodo(@RequestParam(value = "classroomId", required = false) Integer classroomId,
                           HttpSession session,
                           Model model) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Long userLongId = userId.longValue();
        TodoPageDto page = classworkService.getTodoPage(userId, classroomId);
        model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
        model.addAttribute("enrolledClasses", page.getEnrolledClasses());
        model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
        model.addAttribute("activePage", "to-do");
        model.addAttribute("page", page);
        return "classroom/to-do";
    }

	/*
	 * private ResponseEntity<Resource> buildFileResponse(FileDownloadDto fileDto) {
	 * return buildFileResponse(fileDto, false); }
	 */

    private ResponseEntity<Resource> buildFileResponse(FileDownloadDto fileDto, boolean inline) {
        File file = new File(fileDto.getAbsolutePath());
        FileSystemResource resource = new FileSystemResource(file);
        HttpHeaders headers = new HttpHeaders();
        ContentDisposition disposition = (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(fileDto.getFileName(), StandardCharsets.UTF_8)
                .build();
        headers.setContentDisposition(disposition);
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(fileDto.getContentType());
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(file.length())
                .contentType(mediaType)
                .body(resource);
    }

    private void populateSidebarAndBanner(Model model, Integer userId, com.globalclassroom.dto.ClassroomStreamDto classroom) {
        Long userLongId = userId.longValue();
        model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
        model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
        model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
        if (classroom != null && classroom.getId() != null) {
            model.addAttribute("activeClassId", classroom.getId().longValue());
            model.addAttribute("bannerTheme", classroom.getBannerTheme());
            model.addAttribute("bannerImageUrl", classroom.getBannerImageUrl());
            model.addAttribute("currentMemberRole", classroom.getCurrentMemberRole());
        }
    }

    private Integer extractUserId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object userObj = session.getAttribute("loggedInUser");
        if (userObj instanceof UserResponseDto dto) {
            return dto.getId();
        }
        return null;
    }
}
