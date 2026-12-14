package com.globalclassroom.dto;

public class ReportCardItemDto {

    private Integer id;
    private Integer assignmentId;
    private String assignmentTitle;
    private String pointsEarnedDisplay;
    private String pointsPossibleDisplay;
    private String percentageDisplay;
    private String feedback;
    private String dueDateDisplay;
    private String status;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public String getPointsEarnedDisplay() {
        return pointsEarnedDisplay;
    }

    public void setPointsEarnedDisplay(String pointsEarnedDisplay) {
        this.pointsEarnedDisplay = pointsEarnedDisplay;
    }

    public String getPointsPossibleDisplay() {
        return pointsPossibleDisplay;
    }

    public void setPointsPossibleDisplay(String pointsPossibleDisplay) {
        this.pointsPossibleDisplay = pointsPossibleDisplay;
    }

    public String getPercentageDisplay() {
        return percentageDisplay;
    }

    public void setPercentageDisplay(String percentageDisplay) {
        this.percentageDisplay = percentageDisplay;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getDueDateDisplay() { return dueDateDisplay; }
    public void setDueDateDisplay(String dueDateDisplay) { this.dueDateDisplay = dueDateDisplay; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
