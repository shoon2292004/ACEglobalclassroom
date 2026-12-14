package com.globalclassroom.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Getter @Setter @NoArgsConstructor
public class StreamActivityDto {
    private String authorName;
    private String activityType;
    private String title;
    private String postedAt;
    private String url;
    @JsonSerialize(using = InstantIsoSerializer.class)
    private Instant createdAt;
}
