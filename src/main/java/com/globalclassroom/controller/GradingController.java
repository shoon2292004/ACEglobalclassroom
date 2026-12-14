package com.globalclassroom.controller;

import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.dto.GradeHistoryEntryDto;
import com.globalclassroom.dto.GradesPageDto;
import com.globalclassroom.dto.GradingPeriodFormModel;
import com.globalclassroom.dto.LeaderboardPageDto;
import com.globalclassroom.dto.ReportCardDto;
import com.globalclassroom.dto.ReportCardUpdateFormModel;
import com.globalclassroom.dto.ReportCardsPageDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.exception.IncompleteGradesException;
import com.globalclassroom.model.ClassroomReportBrandingFormModel;
import com.globalclassroom.service.DashboardService;
import com.globalclassroom.service.GradingService;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Controller
public class GradingController {

    private final GradingService gradingService;
    private final DashboardService dashboardService;

    @Autowired
    public GradingController(GradingService gradingService,
                             DashboardService dashboardService) {
        this.gradingService = gradingService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/classroom/grades")
    public String showGradesTab(@RequestParam("id") Integer classroomId,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            GradesPageDto page = gradingService.getGradesPage(classroomId, userId);
            populateSidebarAndBanner(model, userId, page.getClassroom());
            model.addAttribute("page", page);
            model.addAttribute("classroom", page.getClassroom());
            model.addAttribute("isTeacherOrOwner", page.isTeacherOrOwner());
            model.addAttribute("isOwner", page.isOwner());
            model.addAttribute("isStudent", page.getClassroom().isStudent());
            model.addAttribute("activeTab", "grades");
            model.addAttribute("pageTitle", page.getClassroom().getClassName() + " — Grades");
            return "grading/grades";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/classroom/grades/history")
    @ResponseBody
    public ResponseEntity<List<GradeHistoryEntryDto>> getGradeHistory(@RequestParam(value = "submissionId", required = false) Integer submissionId,
                                                                      @RequestParam(value = "recordId", required = false) Integer recordId,
                                                                      HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.emptyList());
        }
        try {
            if (recordId != null) return ResponseEntity.ok(gradingService.getRecordGradeHistory(recordId, userId));
            if (submissionId == null) return ResponseEntity.badRequest().body(Collections.emptyList());
            return ResponseEntity.ok(gradingService.getGradeHistory(submissionId, userId));
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.emptyList());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
    }

    @GetMapping("/classroom/grades/export")
    public ResponseEntity<byte[]> exportGradesCsv(@RequestParam("id") Integer classroomId,
                                                  HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            String csv = gradingService.exportGradesCsv(classroomId, userId);
            byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename("classroom-" + classroomId + "-grades.csv", StandardCharsets.UTF_8)
                    .build());
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/classroom/leaderboard")
    public String showLeaderboardTab(@RequestParam("id") Integer classroomId,
                                     @RequestParam(value = "periodId", required = false) Integer periodId,
                                     HttpSession session,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            LeaderboardPageDto page = gradingService.getLeaderboardPage(classroomId, periodId, userId);
            populateSidebarAndBanner(model, userId, page.getClassroom());
            model.addAttribute("page", page);
            model.addAttribute("classroom", page.getClassroom());
            model.addAttribute("isTeacherOrOwner", page.isTeacherOrOwner());
            model.addAttribute("activeTab", "leaderboard");
            model.addAttribute("pageTitle", page.getClassroom().getClassName() + " — Leaderboard");
            return "classroom/leaderboard";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/classroom/reportcard")
    public String showReportCardsPage(@RequestParam("id") Integer classroomId,
                                      @RequestParam(value = "periodId", required = false) Integer periodId,
                                      HttpSession session,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            ReportCardsPageDto page = gradingService.getReportCardsPage(classroomId, periodId, userId);
            populateSidebarAndBanner(model, userId, page.getClassroom());
            model.addAttribute("page", page);
            model.addAttribute("classroom", page.getClassroom());
            model.addAttribute("isTeacherOrOwner", page.isTeacherOrOwner());
            model.addAttribute("isOwner", page.isOwner());
            model.addAttribute("activeTab", "grades");
            model.addAttribute("pageTitle", page.getClassroom().getClassName() + " — Report Cards");
            return "reportcard/report-cards";
        } catch (Exception ex) {
            if (ex instanceof SecurityException) return "redirect:/classroom/grades?id=" + classroomId;
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/classroom/reportcard/period/create")
    public String createGradingPeriod(@ModelAttribute GradingPeriodFormModel form,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer cid = form != null ? form.getClassroomId() : null;
        try {
            Integer newPeriodId = gradingService.createGradingPeriod(form, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Grading period created.");
            return "redirect:/classroom/reportcard?id=" + cid + "&periodId=" + newPeriodId;
        } catch (Exception ex) {
            if (ex instanceof SecurityException && cid != null) return "redirect:/classroom/grades?id=" + cid;
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return cid != null ? "redirect:/classroom/reportcard?id=" + cid : "redirect:/dashboard";
        }
    }

    @PostMapping("/classroom/reportcard/period/status")
    public String togglePeriodStatus(@RequestParam("periodId") Integer periodId,
                                     @RequestParam("classroomId") Integer classroomId,
                                     @RequestParam("status") String status,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            gradingService.togglePeriodStatus(periodId, status, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Grading period status updated.");
        } catch (Exception ex) {
            if (ex instanceof SecurityException) return "redirect:/classroom/grades?id=" + classroomId;
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/classroom/reportcard?id=" + classroomId + "&periodId=" + periodId;
    }

    @PostMapping("/classroom/reportcard/generate")
    public String generateReportCards(@RequestParam("classroomId") Integer classroomId,
                                      @RequestParam("periodId") Integer periodId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            int count = gradingService.generateReportCards(classroomId, periodId, userId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Generated/refreshed " + count + " draft report card(s).");
        } catch (IncompleteGradesException ex) {
            redirectAttributes.addFlashAttribute("incompleteAssignments", ex.getIncompleteAssignments());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (SecurityException ex) {
            return "redirect:/classroom/grades?id=" + classroomId;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/classroom/reportcard?id=" + classroomId + "&periodId=" + periodId;
    }

    @PostMapping("/classroom/reportcard/update")
    public String updateReportCardDraft(@ModelAttribute ReportCardUpdateFormModel form,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Integer cid = form != null ? form.getClassroomId() : null;
        Integer pid = form != null ? form.getPeriodId() : null;
        try {
            Integer resolvedPeriodId = gradingService.updateReportCardDraft(form, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Report card draft saved.");
            return "redirect:/classroom/reportcard?id=" + cid + "&periodId=" + resolvedPeriodId;
        } catch (Exception ex) {
            if (ex instanceof SecurityException && cid != null) return "redirect:/classroom/grades?id=" + cid;
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return cid != null
                    ? "redirect:/classroom/reportcard?id=" + cid + (pid != null ? "&periodId=" + pid : "")
                    : "redirect:/dashboard";
        }
    }

    @PostMapping("/classroom/reportcard/remarks")
    public String updateReportCardRemarks(@RequestParam("reportCardId") Integer reportCardId,
                                          @RequestParam(value = "teacherComment", required = false) String teacherComment,
                                          @RequestParam("classroomId") Integer classroomId,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) return "redirect:/login";
        try {
            Integer periodId = gradingService.updateReportCardTeacherComment(reportCardId, teacherComment, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Teacher remarks saved.");
            return "redirect:/classroom/reportcard?id=" + classroomId + "&periodId=" + periodId;
        } catch (Exception ex) {
            if (ex instanceof SecurityException) return "redirect:/classroom/grades?id=" + classroomId;
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/classroom/reportcard?id=" + classroomId;
        }
    }

    @PostMapping("/classroom/reportcard/publish")
    public String publishPeriodReportCards(@RequestParam("classroomId") Integer classroomId,
                                           @RequestParam("periodId") Integer periodId,
                                           HttpSession session,
                                           RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            int count = gradingService.publishPeriodReportCards(classroomId, periodId, userId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Published " + count + " report card(s) and notified students.");
        } catch (IncompleteGradesException ex) {
            redirectAttributes.addFlashAttribute("incompleteAssignments", ex.getIncompleteAssignments());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (SecurityException ex) {
            return "redirect:/classroom/grades?id=" + classroomId;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/classroom/reportcard?id=" + classroomId + "&periodId=" + periodId;
    }

    @PostMapping("/classroom/reportcard/unpublish")
    public String unpublishReportCard(@RequestParam("reportCardId") Integer reportCardId,
                                      @RequestParam("classroomId") Integer classroomId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) return "redirect:/login";
        try {
            Integer periodId = gradingService.unpublishReportCard(reportCardId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Report card moved back to draft.");
            return "redirect:/classroom/reportcard?id=" + classroomId + "&periodId=" + periodId;
        } catch (SecurityException ex) {
            return "redirect:/classroom/grades?id=" + classroomId;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/classroom/reportcard?id=" + classroomId;
        }
    }

    @GetMapping("/classroom/reportcard/{reportCardId}/history")
    @ResponseBody
    public ResponseEntity<List<GradeHistoryEntryDto>> getReportCardGradeHistory(@PathVariable Integer reportCardId,
                                                                                 HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.emptyList());
        try {
            return ResponseEntity.ok(gradingService.getReportCardGradeHistory(reportCardId, userId));
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.emptyList());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
    }

    @GetMapping("/classroom/reportcard/{reportCardId}/certificate")
    public String viewCertificate(@PathVariable("reportCardId") Integer reportCardId,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            ReportCardDto card = gradingService.getCertificate(reportCardId, userId);
            if ((card.getOverallLetterGrade() != null
                    && card.getOverallLetterGrade().toUpperCase(Locale.ROOT).startsWith("F"))
                    || (card.getOverallPercentageValue() != null && card.getOverallPercentageValue() < 50.0d)) {
                redirectAttributes.addFlashAttribute("errorMessage", "No certificate is available for a failing report card.");
                return "redirect:/classroom/reportcard?id=" + card.getClassroomId() + "&periodId=" + card.getPeriodId();
            }
            ReportCardsPageDto viewerPage = gradingService.getReportCardsPage(card.getClassroomId(), card.getPeriodId(), userId);
            model.addAttribute("card", card);
            model.addAttribute("branding", gradingService.findByClassroomId(card.getClassroomId()));
            model.addAttribute("isTeacherOrOwner", viewerPage.isTeacherOrOwner());
            model.addAttribute("isOwner", viewerPage.isOwner());
            model.addAttribute("pageTitle", card.getStudentName() + " — " + card.getPeriodName() + " Certificate");
            return "reportcard/certificate";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/classroom/reportcard/{reportCardId}/report")
    public String viewOfficialReportCard(@PathVariable("reportCardId") Integer reportCardId,
                                         HttpSession session,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        Integer userId = extractUserId(session);
        if (userId == null) return "redirect:/login";
        try {
            ReportCardDto card = gradingService.getCertificate(reportCardId, userId);
            ReportCardsPageDto page = gradingService.getReportCardsPage(card.getClassroomId(), card.getPeriodId(), userId);
            model.addAttribute("card", card);
            model.addAttribute("branding", gradingService.findByClassroomId(card.getClassroomId()));
            model.addAttribute("isOwner", page.isOwner());
            model.addAttribute("pageTitle", card.getStudentName() + " — " + card.getPeriodName() + " Report Card");
            return "reportcard/official-report-card";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping(value = "/classroom/reportcard/{classroomId}/branding", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<String> saveReportCardBranding(@PathVariable("classroomId") Integer classroomId,
                                                           @RequestBody ClassroomReportBrandingFormModel form,
                                                           HttpSession session) {
        Integer userId = extractUserId(session);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sign in to save branding.");
        try {
            gradingService.saveOrUpdateBranding(classroomId, form, userId);
            return ResponseEntity.ok("Branding saved.");
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    private void populateSidebarAndBanner(Model model, Integer userId, ClassroomStreamDto classroom) {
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
