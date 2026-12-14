package com.globalclassroom.dto;

import java.util.List;

public class ReportCardDto {

    private Integer id;
    private Integer periodId;
    private String periodName;
    private String periodDateRange;
    private Integer classroomId;
    private String className;
    private String classSection;
    private String classOwnerName;
    private Integer studentId;
    private String studentName;
    private String studentEmail;
    private String avatarInitials;
    private String totalPointsEarnedDisplay;
    private String totalPointsPossibleDisplay;
    private String overallPercentageDisplay;
    private Double overallPercentageValue;
    private String overallLetterGrade;
    private String teacherComment;
    private String status;
    private boolean published;
    private String reviewedByName;
    private String publishedAtFormatted;
    private List<ReportCardItemDto> items;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPeriodId() {
        return periodId;
    }

    public void setPeriodId(Integer periodId) {
        this.periodId = periodId;
    }

    public String getPeriodName() {
        return periodName;
    }

    public void setPeriodName(String periodName) {
        this.periodName = periodName;
    }

    public String getPeriodDateRange() {
        return periodDateRange;
    }

    public void setPeriodDateRange(String periodDateRange) {
        this.periodDateRange = periodDateRange;
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Integer classroomId) {
        this.classroomId = classroomId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getClassSection() {
        return classSection;
    }

    public void setClassSection(String classSection) {
        this.classSection = classSection;
    }

    public String getClassOwnerName() {
        return classOwnerName;
    }

    public void setClassOwnerName(String classOwnerName) {
        this.classOwnerName = classOwnerName;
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

    public String getTotalPointsEarnedDisplay() {
        return totalPointsEarnedDisplay;
    }

    public void setTotalPointsEarnedDisplay(String totalPointsEarnedDisplay) {
        this.totalPointsEarnedDisplay = totalPointsEarnedDisplay;
    }

    public String getTotalPointsPossibleDisplay() {
        return totalPointsPossibleDisplay;
    }

    public void setTotalPointsPossibleDisplay(String totalPointsPossibleDisplay) {
        this.totalPointsPossibleDisplay = totalPointsPossibleDisplay;
    }

    public String getOverallPercentageDisplay() {
        return overallPercentageDisplay;
    }

    public void setOverallPercentageDisplay(String overallPercentageDisplay) {
        this.overallPercentageDisplay = overallPercentageDisplay;
    }

    public Double getOverallPercentageValue() { return overallPercentageValue; }

    public void setOverallPercentageValue(Double overallPercentageValue) { this.overallPercentageValue = overallPercentageValue; }

    public String getOverallLetterGrade() {
        return overallLetterGrade;
    }

    public void setOverallLetterGrade(String overallLetterGrade) {
        this.overallLetterGrade = overallLetterGrade;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public String getReviewedByName() {
        return reviewedByName;
    }

    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }

    public String getPublishedAtFormatted() {
        return publishedAtFormatted;
    }

    public void setPublishedAtFormatted(String publishedAtFormatted) {
        this.publishedAtFormatted = publishedAtFormatted;
    }

    public List<ReportCardItemDto> getItems() {
        return items;
    }

    public void setItems(List<ReportCardItemDto> items) {
        this.items = items;
    }
}
