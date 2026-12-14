package com.globalclassroom.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter @Setter @NoArgsConstructor
public class StreamFeedItemDto {
    private String type;
    @JsonSerialize(using = InstantIsoSerializer.class)
    private Instant createdAt;
    private AnnouncementDto announcement;
    private StreamActivityDto activity;
}
