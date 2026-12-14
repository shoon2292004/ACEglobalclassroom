package com.globalclassroom.controller;

import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.entity.User;
import com.globalclassroom.service.DashboardService;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    @Autowired
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }

        Long userLongId = userId.longValue();
        List<ClassroomCardDto> teachingClasses = dashboardService.getTeachingClasses(userLongId);
        List<ClassroomCardDto> enrolledClasses = dashboardService.getEnrolledClasses(userLongId);
        int archivedCount = dashboardService.getArchivedClasses(userLongId).size();
        int totalCourses = teachingClasses.size() + enrolledClasses.size();

        model.addAttribute("teachingClasses", teachingClasses);
        model.addAttribute("enrolledClasses", enrolledClasses);
        model.addAttribute("archivedCount", archivedCount);
        model.addAttribute("totalCourses", totalCourses);

        return "dashboard/home";
    }

    private Integer extractUserId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object userObj = session.getAttribute("loggedInUser");
        if (userObj instanceof UserResponseDto dto) {
            return dto.getId();
        } else if (userObj instanceof User user) {
            return user.getId();
        }
        return null;
    }
}