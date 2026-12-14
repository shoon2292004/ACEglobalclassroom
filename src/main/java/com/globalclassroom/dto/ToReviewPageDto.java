package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class ToReviewPageDto {
    private List<ToReviewItemDto> toReviewItems;
    private List<ToReviewItemDto> reviewedItems;
    private List<ClassroomCardDto> teachingClasses;
    private Integer selectedClassroomId;
}
