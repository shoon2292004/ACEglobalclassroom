package com.globalclassroom.service;

import com.globalclassroom.dto.CalendarPageDto;

public interface CalendarService {

    CalendarPageDto getCalendarPage(Integer viewerUserId, Integer filterClassroomId);
}
