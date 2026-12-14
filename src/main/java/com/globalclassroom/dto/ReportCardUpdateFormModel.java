package com.globalclassroom.dto;

public class ReportCardUpdateFormModel {

    private Integer reportCardId;
    private Integer classroomId;
    private Integer periodId;
    private String overallGrade;
    private String teacherComment;

    public Integer getReportCardId() {
        return reportCardId;
    }

    public void setReportCardId(Integer reportCardId) {
        this.reportCardId = reportCardId;
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Integer classroomId) {
        this.classroomId = classroomId;
    }

    public Integer getPeriodId() {
        return periodId;
    }

    public void setPeriodId(Integer periodId) {
        this.periodId = periodId;
    }

    public String getOverallGrade() {
        return overallGrade;
    }

    public void setOverallGrade(String overallGrade) {
        this.overallGrade = overallGrade;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }
}
