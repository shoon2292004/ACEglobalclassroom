package com.globalclassroom.controller;

import com.globalclassroom.dto.CalendarPageDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.service.CalendarService;
import com.globalclassroom.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
public class CalendarController {

    private final CalendarService calendarService;
    private final DashboardService dashboardService;

    @Autowired
    public CalendarController(CalendarService calendarService,
                              DashboardService dashboardService) {
        this.calendarService = calendarService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/calendar")
    public String showCalendar(@RequestParam(value = "classroomId", required = false) Integer classroomId,
                               HttpSession session,
                               Model model) {
        Integer userId = extractUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        Long userLongId = userId.longValue();
        CalendarPageDto page = calendarService.getCalendarPage(userId, classroomId);

        model.addAttribute("teachingClasses", dashboardService.getTeachingClasses(userLongId));
        model.addAttribute("enrolledClasses", dashboardService.getEnrolledClasses(userLongId));
        model.addAttribute("archivedCount", dashboardService.getArchivedClasses(userLongId).size());
        model.addAttribute("activePage", "calendar");
        model.addAttribute("page", page);
        return "calendar/calendar";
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
