package com.globalclassroom.dto;

public class GradeHistoryEntryDto {

    private Integer id;
    private String oldPointsDisplay;
    private String newPointsDisplay;
    private String changedByName;
    private String reason;
    private String changedAtFormatted;
    private String assignmentTitle;
    private String oldStatus;
    private String newStatus;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOldPointsDisplay() {
        return oldPointsDisplay;
    }

    public void setOldPointsDisplay(String oldPointsDisplay) {
        this.oldPointsDisplay = oldPointsDisplay;
    }

    public String getNewPointsDisplay() {
        return newPointsDisplay;
    }

    public void setNewPointsDisplay(String newPointsDisplay) {
        this.newPointsDisplay = newPointsDisplay;
    }

    public String getChangedByName() {
        return changedByName;
    }

    public void setChangedByName(String changedByName) {
        this.changedByName = changedByName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getChangedAtFormatted() {
        return changedAtFormatted;
    }

    public void setChangedAtFormatted(String changedAtFormatted) {
        this.changedAtFormatted = changedAtFormatted;
    }

    public String getAssignmentTitle() { return assignmentTitle; }

    public void setAssignmentTitle(String assignmentTitle) { this.assignmentTitle = assignmentTitle; }

    public String getOldStatus() { return oldStatus; }

    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }

    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
}
