package com.globalclassroom.exception;

import com.globalclassroom.dto.IncompleteAssignmentDto;

import java.util.List;

public class IncompleteGradesException extends IllegalStateException {
    private static final long serialVersionUID = 1L;
	private final List<IncompleteAssignmentDto> incompleteAssignments;

    public IncompleteGradesException(List<IncompleteAssignmentDto> incompleteAssignments) {
        super("Cannot generate or publish report cards yet. Please complete grading for all assignments first.");
        this.incompleteAssignments = List.copyOf(incompleteAssignments);
    }

    public List<IncompleteAssignmentDto> getIncompleteAssignments() { return incompleteAssignments; }
}
