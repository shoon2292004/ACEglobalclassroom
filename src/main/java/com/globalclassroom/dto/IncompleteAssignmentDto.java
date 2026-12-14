package com.globalclassroom.dto;

public class IncompleteAssignmentDto {
    private Integer assignmentId;
    private String assignmentTitle;
    private int missingGradeCount;

    public Integer getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Integer assignmentId) { this.assignmentId = assignmentId; }
    public String getAssignmentTitle() { return assignmentTitle; }
    public void setAssignmentTitle(String assignmentTitle) { this.assignmentTitle = assignmentTitle; }
    public int getMissingGradeCount() { return missingGradeCount; }
    public void setMissingGradeCount(int missingGradeCount) { this.missingGradeCount = missingGradeCount; }
}
