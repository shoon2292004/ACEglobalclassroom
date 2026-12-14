package com.globalclassroom.dto;

public class GradeCellDto {

    private Integer assignmentId;
    private Integer recordId;
    private Integer submissionId;
    private String status;
    private String statusLabel;
    private String scoreDisplay;
    private String pointsEarnedDisplay;
    private String maxScoreDisplay;
    private Double percentage;
    private boolean graded;
    private boolean excused;
    private boolean missing;
    private boolean turnedIn;
    private boolean canManage;
    private boolean hasHistory;
    private String gradeFeedback;

    public Integer getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Integer getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Integer submissionId) {
        this.submissionId = submissionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public String getScoreDisplay() {
        return scoreDisplay;
    }

    public void setScoreDisplay(String scoreDisplay) {
        this.scoreDisplay = scoreDisplay;
    }

    public String getPointsEarnedDisplay() {
        return pointsEarnedDisplay;
    }

    public void setPointsEarnedDisplay(String pointsEarnedDisplay) {
        this.pointsEarnedDisplay = pointsEarnedDisplay;
    }

    public String getMaxScoreDisplay() {
        return maxScoreDisplay;
    }

    public void setMaxScoreDisplay(String maxScoreDisplay) {
        this.maxScoreDisplay = maxScoreDisplay;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public boolean isGraded() {
        return graded;
    }

    public void setGraded(boolean graded) {
        this.graded = graded;
    }

    public boolean isExcused() {
        return excused;
    }

    public void setExcused(boolean excused) {
        this.excused = excused;
    }

    public boolean isMissing() {
        return missing;
    }

    public void setMissing(boolean missing) {
        this.missing = missing;
    }

    public boolean isTurnedIn() {
        return turnedIn;
    }

    public void setTurnedIn(boolean turnedIn) {
        this.turnedIn = turnedIn;
    }

    public boolean isCanManage() {
        return canManage;
    }

    public void setCanManage(boolean canManage) {
        this.canManage = canManage;
    }

    public boolean isHasHistory() {
        return hasHistory;
    }

    public void setHasHistory(boolean hasHistory) {
        this.hasHistory = hasHistory;
    }

    public String getGradeFeedback() {
        return gradeFeedback;
    }

    public void setGradeFeedback(String gradeFeedback) {
        this.gradeFeedback = gradeFeedback;
    }
}
