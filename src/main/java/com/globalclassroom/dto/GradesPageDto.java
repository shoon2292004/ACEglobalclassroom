package com.globalclassroom.dto;

import java.util.List;

public class GradesPageDto {

    private ClassroomStreamDto classroom;
    private boolean teacherOrOwner;
    private boolean owner;
    private int enrolledCount;
    private List<GradebookColumnDto> columns;
    private List<GradebookRowDto> rows;
    private String overallClassAverageDisplay;

    public ClassroomStreamDto getClassroom() {
        return classroom;
    }

    public void setClassroom(ClassroomStreamDto classroom) {
        this.classroom = classroom;
    }

    public boolean isTeacherOrOwner() {
        return teacherOrOwner;
    }

    public void setTeacherOrOwner(boolean teacherOrOwner) {
        this.teacherOrOwner = teacherOrOwner;
    }

    public boolean isOwner() {
        return owner;
    }

    public void setOwner(boolean owner) {
        this.owner = owner;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    public List<GradebookColumnDto> getColumns() {
        return columns;
    }

    public void setColumns(List<GradebookColumnDto> columns) {
        this.columns = columns;
    }

    public List<GradebookRowDto> getRows() {
        return rows;
    }

    public void setRows(List<GradebookRowDto> rows) {
        this.rows = rows;
    }

    public String getOverallClassAverageDisplay() {
        return overallClassAverageDisplay;
    }

    public void setOverallClassAverageDisplay(String overallClassAverageDisplay) {
        this.overallClassAverageDisplay = overallClassAverageDisplay;
    }
}
