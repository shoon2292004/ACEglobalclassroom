package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class CalendarPageDto {
    private String viewerTimezone;
    private Integer selectedClassroomId;
    private List<ClassroomCardDto> filterClasses;
    private List<CalendarEventDto> events;
}
