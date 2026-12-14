package com.globalclassroom.dto;

public class LeaderboardEntryDto {

    private int rank;
    private Integer studentId;
    private String studentName;
    private String avatarInitials;
    private int completedCount;
    private int totalAssignments;
    private String completedDisplay;
    private double avgScorePercent;
    private String avgScoreDisplay;
    private String totalPointsDisplay;
    private boolean currentUser;

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getAvatarInitials() {
        return avatarInitials;
    }

    public void setAvatarInitials(String avatarInitials) {
        this.avatarInitials = avatarInitials;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public int getTotalAssignments() {
        return totalAssignments;
    }

    public void setTotalAssignments(int totalAssignments) {
        this.totalAssignments = totalAssignments;
    }

    public String getCompletedDisplay() {
        return completedDisplay;
    }

    public void setCompletedDisplay(String completedDisplay) {
        this.completedDisplay = completedDisplay;
    }

    public double getAvgScorePercent() {
        return avgScorePercent;
    }

    public void setAvgScorePercent(double avgScorePercent) {
        this.avgScorePercent = avgScorePercent;
    }

    public String getAvgScoreDisplay() {
        return avgScoreDisplay;
    }

    public void setAvgScoreDisplay(String avgScoreDisplay) {
        this.avgScoreDisplay = avgScoreDisplay;
    }

    public String getTotalPointsDisplay() {
        return totalPointsDisplay;
    }

    public void setTotalPointsDisplay(String totalPointsDisplay) {
        this.totalPointsDisplay = totalPointsDisplay;
    }

    public boolean isCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(boolean currentUser) {
        this.currentUser = currentUser;
    }
}
