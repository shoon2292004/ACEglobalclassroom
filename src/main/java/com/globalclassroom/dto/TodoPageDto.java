package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class TodoPageDto {
    private List<TodoItemDto> assignedItems;
    private List<TodoItemDto> missingItems;
    private List<TodoItemDto> doneItems;
    private List<ClassroomCardDto> enrolledClasses;
    private Integer selectedClassroomId;
}
