package com.globalclassroom.dto;

import java.util.List;

/**
 * Flat page DTO for the Classwork tab.
 */
public class ClassworkPageDto {

    private ClassroomStreamDto classroom;
    private List<ClassworkItemDto> items;
    private List<ClassworkItemDto> studentWorkItems;
    private int assignmentCount;
    private int materialCount;
    private long pendingRequestTotal;
    private boolean teacherOrOwner;
    private boolean student;
    private String viewerTimezone;
    private List<ClassroomStudentDto> classroomStudents;
    private List<ClassroomCardDto> teachingClasses;

    public ClassroomStreamDto getClassroom() {
        return classroom;
    }

    public void setClassroom(ClassroomStreamDto classroom) {
        this.classroom = classroom;
    }

    public List<ClassworkItemDto> getItems() {
        return items;
    }

    public void setItems(List<ClassworkItemDto> items) {
        this.items = items;
    }

    public List<ClassworkItemDto> getStudentWorkItems() {
        return studentWorkItems;
    }

    public void setStudentWorkItems(List<ClassworkItemDto> studentWorkItems) {
        this.studentWorkItems = studentWorkItems;
    }

    public int getAssignmentCount() {
        return assignmentCount;
    }

    public void setAssignmentCount(int assignmentCount) {
        this.assignmentCount = assignmentCount;
    }

    public int getMaterialCount() {
        return materialCount;
    }

    public void setMaterialCount(int materialCount) {
        this.materialCount = materialCount;
    }

    public long getPendingRequestTotal() {
        return pendingRequestTotal;
    }

    public void setPendingRequestTotal(long pendingRequestTotal) {
        this.pendingRequestTotal = pendingRequestTotal;
    }

    public boolean isTeacherOrOwner() {
        return teacherOrOwner;
    }

    public void setTeacherOrOwner(boolean teacherOrOwner) {
        this.teacherOrOwner = teacherOrOwner;
    }

    public boolean isStudent() {
        return student;
    }

    public void setStudent(boolean student) {
        this.student = student;
    }

    public String getViewerTimezone() {
        return viewerTimezone;
    }

    public void setViewerTimezone(String viewerTimezone) {
        this.viewerTimezone = viewerTimezone;
    }

    public List<ClassroomStudentDto> getClassroomStudents() {
        return classroomStudents;
    }

    public void setClassroomStudents(List<ClassroomStudentDto> classroomStudents) {
        this.classroomStudents = classroomStudents;
    }

    public List<ClassroomCardDto> getTeachingClasses() {
        return teachingClasses;
    }

    public void setTeachingClasses(List<ClassroomCardDto> teachingClasses) {
        this.teachingClasses = teachingClasses;
    }
}
