package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class AnnouncementCreateResponseDto {
    private boolean success = true;
    private AnnouncementDto primary;
    private List<AnnouncementDto> announcements = new ArrayList<>();
    private int createdCount;
    private boolean postedToCurrentClass;
}
