package com.globalclassroom.service;

import com.globalclassroom.dto.CalendarEventDto;
import com.globalclassroom.dto.CalendarPageDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.RecordStatus;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.mapper.ClassworkMapper;
import com.globalclassroom.repository.AssignmentRepository;
import com.globalclassroom.repository.UserPreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CalendarServiceImpl implements CalendarService {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Yangon");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a");

    private final DashboardService dashboardService;
    private final AssignmentRepository assignmentRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final ClassworkMapper classworkMapper;

    @Autowired
    public CalendarServiceImpl(DashboardService dashboardService,
                               AssignmentRepository assignmentRepository,
                               UserPreferenceRepository userPreferenceRepository,
                               ClassworkMapper classworkMapper) {
        this.dashboardService = dashboardService;
        this.assignmentRepository = assignmentRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.classworkMapper = classworkMapper;
    }

    @Override
    public CalendarPageDto getCalendarPage(Integer viewerUserId, Integer filterClassroomId) {
        Long userLongId = viewerUserId.longValue();
        List<ClassroomCardDto> teachingClasses = dashboardService.getTeachingClasses(userLongId);
        List<ClassroomCardDto> enrolledClasses = dashboardService.getEnrolledClasses(userLongId);

        Map<Integer, ClassroomCardDto> filterClassMap = new LinkedHashMap<>();
        List<Integer> teachingIds = new ArrayList<>();
        for (ClassroomCardDto c : teachingClasses) {
            if (c.getId() == null) continue;
            Integer cid = c.getId().intValue();
            filterClassMap.putIfAbsent(cid, c);
            if (filterClassroomId == null || filterClassroomId.equals(cid)) {
                teachingIds.add(cid);
            }
        }

        List<Integer> enrolledIds = new ArrayList<>();
        for (ClassroomCardDto c : enrolledClasses) {
            if (c.getId() == null) continue;
            Integer cid = c.getId().intValue();
            filterClassMap.putIfAbsent(cid, c);
            if (filterClassroomId == null || filterClassroomId.equals(cid)) {
                enrolledIds.add(cid);
            }
        }

        ZoneId viewerZone = resolveUserZone(viewerUserId);
        Map<String, CalendarEventDto> eventMap = new HashMap<>();

        if (!teachingIds.isEmpty()) {
            List<Assignment> teachingAssignments = assignmentRepository.findByClassroomIds(teachingIds);
            for (Assignment a : teachingAssignments) {
                if (a.getDueAtUtc() == null || a.getClassroom() == null) continue;
                Integer cid = a.getClassroom().getId();
                ClassroomCardDto card = filterClassMap.get(cid);
                ZonedDateTime zdt = ZonedDateTime.ofInstant(a.getDueAtUtc(), viewerZone);

                CalendarEventDto ev = new CalendarEventDto();
                ev.setAssignmentId(a.getId());
                ev.setClassroomId(cid);
                ev.setClassName(a.getClassroom().getClassName());
                ev.setBannerTheme(card != null ? card.getBannerTheme() : "bg-banner-ocean");
                ev.setTitle(a.getTitle());
                ev.setDueDateLocal(DATE_FMT.format(zdt));
                ev.setDueTimeFormatted(TIME_FMT.format(zdt));
                ev.setDueFormatted(classworkMapper.formatInstant(a.getDueAtUtc(), viewerZone));
                ev.setRoleLabel("Teaching");
                ev.setStatus("TEACHING");
                ev.setStatusLabel("Teaching");
                ev.setDetailUrl("/assignment/detail?id=" + a.getId() + "&from=calendar");
                eventMap.put("T_" + a.getId(), ev);
            }
        }

        if (!enrolledIds.isEmpty()) {
            List<AssignmentStudentRecord> studentRecords =
                    assignmentRepository.findRecordsByClassroomIdsAndStudent(enrolledIds, viewerUserId);
            for (AssignmentStudentRecord rec : studentRecords) {
                Assignment a = rec.getAssignment();
                if (a == null || a.getDueAtUtc() == null || a.getClassroom() == null) continue;
                Integer cid = a.getClassroom().getId();
                ClassroomCardDto card = filterClassMap.get(cid);
                ZonedDateTime zdt = ZonedDateTime.ofInstant(a.getDueAtUtc(), viewerZone);
                RecordStatus st = rec.getStatus() != null ? rec.getStatus() : RecordStatus.NOT_SUBMITTED;

                CalendarEventDto ev = new CalendarEventDto();
                ev.setAssignmentId(a.getId());
                ev.setClassroomId(cid);
                ev.setClassName(a.getClassroom().getClassName());
                ev.setBannerTheme(card != null ? card.getBannerTheme() : "bg-banner-ocean");
                ev.setTitle(a.getTitle());
                ev.setDueDateLocal(DATE_FMT.format(zdt));
                ev.setDueTimeFormatted(TIME_FMT.format(zdt));
                ev.setDueFormatted(classworkMapper.formatInstant(a.getDueAtUtc(), viewerZone));
                ev.setRoleLabel("Enrolled");
                ev.setStatus(st.name());
                ev.setStatusLabel(classworkMapper.resolveStatusLabel(st));
                ev.setDetailUrl("/assignment/detail?id=" + a.getId() + "&from=calendar");
                eventMap.put("S_" + a.getId(), ev);
            }
        }

        List<CalendarEventDto> events = new ArrayList<>(eventMap.values());
        events.sort(Comparator.comparing(CalendarEventDto::getDueDateLocal)
                .thenComparing(CalendarEventDto::getDueTimeFormatted)
                .thenComparing(CalendarEventDto::getAssignmentId));

        CalendarPageDto page = new CalendarPageDto();
        page.setViewerTimezone(viewerZone.getId());
        page.setSelectedClassroomId(filterClassroomId);
        page.setFilterClasses(new ArrayList<>(filterClassMap.values()));
        page.setEvents(events);
        return page;
    }

    private ZoneId resolveUserZone(Integer userId) {
        if (userId == null) {
            return DEFAULT_ZONE;
        }
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (pref != null && pref.getTimezone() != null && !pref.getTimezone().isBlank()) {
            try {
                return ZoneId.of(pref.getTimezone().trim());
            } catch (DateTimeException ignored) {
            }
        }
        return DEFAULT_ZONE;
    }
}
