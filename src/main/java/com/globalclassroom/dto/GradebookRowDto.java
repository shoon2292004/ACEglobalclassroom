package com.globalclassroom.dto;

import java.util.List;

public class GradebookRowDto {

    private Integer studentId;
    private String studentName;
    private String studentEmail;
    private String avatarInitials;
    private Double overallPercentage;
    private String overallPercentDisplay;
    private String overallLetterGrade;
    private String totalEarnedDisplay;
    private String totalPossibleDisplay;
    private int gradedCount;
    private int missingCount;
    private List<GradeCellDto> cells;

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

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getAvatarInitials() {
        return avatarInitials;
    }

    public void setAvatarInitials(String avatarInitials) {
        this.avatarInitials = avatarInitials;
    }

    public Double getOverallPercentage() {
        return overallPercentage;
    }

    public void setOverallPercentage(Double overallPercentage) {
        this.overallPercentage = overallPercentage;
    }

    public String getOverallPercentDisplay() {
        return overallPercentDisplay;
    }

    public void setOverallPercentDisplay(String overallPercentDisplay) {
        this.overallPercentDisplay = overallPercentDisplay;
    }

    public String getOverallLetterGrade() {
        return overallLetterGrade;
    }

    public void setOverallLetterGrade(String overallLetterGrade) {
        this.overallLetterGrade = overallLetterGrade;
    }

    public String getTotalEarnedDisplay() {
        return totalEarnedDisplay;
    }

    public void setTotalEarnedDisplay(String totalEarnedDisplay) {
        this.totalEarnedDisplay = totalEarnedDisplay;
    }

    public String getTotalPossibleDisplay() {
        return totalPossibleDisplay;
    }

    public void setTotalPossibleDisplay(String totalPossibleDisplay) {
        this.totalPossibleDisplay = totalPossibleDisplay;
    }

    public int getGradedCount() {
        return gradedCount;
    }

    public void setGradedCount(int gradedCount) {
        this.gradedCount = gradedCount;
    }

    public int getMissingCount() {
        return missingCount;
    }

    public void setMissingCount(int missingCount) {
        this.missingCount = missingCount;
    }

    public List<GradebookRowDto> getSelf() {
        return null;
    }

    public List<GradeCellDto> getCells() {
        return cells;
    }

    public void setCells(List<GradeCellDto> cells) {
        this.cells = cells;
    }
}
