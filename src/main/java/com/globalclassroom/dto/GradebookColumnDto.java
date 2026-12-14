package com.globalclassroom.dto;

public class GradebookColumnDto {

    private Integer assignmentId;
    private String title;
    private String dueFormatted;
    private String maxScoreDisplay;
    private String classAverageDisplay;
    private String classAveragePercent;
    private boolean canManage;
    private String authorName;

    public Integer getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDueFormatted() {
        return dueFormatted;
    }

    public void setDueFormatted(String dueFormatted) {
        this.dueFormatted = dueFormatted;
    }

    public String getMaxScoreDisplay() {
        return maxScoreDisplay;
    }

    public void setMaxScoreDisplay(String maxScoreDisplay) {
        this.maxScoreDisplay = maxScoreDisplay;
    }

    public String getClassAverageDisplay() {
        return classAverageDisplay;
    }

    public void setClassAverageDisplay(String classAverageDisplay) {
        this.classAverageDisplay = classAverageDisplay;
    }

    public String getClassAveragePercent() {
        return classAveragePercent;
    }

    public void setClassAveragePercent(String classAveragePercent) {
        this.classAveragePercent = classAveragePercent;
    }

    public boolean isCanManage() {
        return canManage;
    }

    public void setCanManage(boolean canManage) {
        this.canManage = canManage;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }
}
