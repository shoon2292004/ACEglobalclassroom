package com.globalclassroom.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Flat page DTO for /assignment/detail?id={assignmentId}.
 */
public class AssignmentDetailPageDto {

    private ClassroomStreamDto classroom;
    private Integer assignmentId;
    private String title;
    private String description;
    private List<ClassworkAttachmentDto> attachments;
    private String authorName;
    private String postedAtFormatted;
    private String dueFormatted;
    private String dueDateLocal;
    private String dueTimeLocal;
    private String viewerTimezone;
    private boolean hasDueDate;
    private boolean pastDue;
    private boolean dueWithin24Hours;
    private long remainingCountdownSeconds;
    private BigDecimal maxScore;
    private Integer maxAttempts;
    private boolean allowLateSubmission;

    private boolean teacherOrOwner;
    private boolean canManage;
    private boolean student;

    // Student state
    private Integer recordId;
    private String studentStatus;
    private String studentStatusLabel;
    private boolean locked;
    private boolean canSubmit;
    private boolean canUnsubmit;
    private boolean canRequestExtension;
    private String eligibilityMessage;
    private String requestType;
    private String requestStatus;
    private String requestStatusLabel;
    private String requestReason;
    private String extendedDueFormatted;
    private boolean extensionExpired;
    private int attemptCount;
    private SubmissionAttemptDto latestStudentSubmission;
    private List<SubmissionAttemptDto> studentSubmissions;

    // Teacher counters & roster
    private long turnedInCount;
    private long notSubmittedCount;
    private long missingCount;
    private long excusedCount;
    private long gradedCount;
    private long pendingRequestCount;
    private List<TeacherStudentRecordDto> rosterRecords;
    private List<ClassroomStudentDto> classroomStudents;
    private List<Integer> assignedStudentIds;
    private String assignedStudentIdsCsv;

    public ClassroomStreamDto getClassroom() {
        return classroom;
    }

    public void setClassroom(ClassroomStreamDto classroom) {
        this.classroom = classroom;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ClassworkAttachmentDto> getAttachments() { return attachments; }
    public void setAttachments(List<ClassworkAttachmentDto> attachments) { this.attachments = attachments; }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getPostedAtFormatted() {
        return postedAtFormatted;
    }

    public void setPostedAtFormatted(String postedAtFormatted) {
        this.postedAtFormatted = postedAtFormatted;
    }

    public String getDueFormatted() {
        return dueFormatted;
    }

    public void setDueFormatted(String dueFormatted) {
        this.dueFormatted = dueFormatted;
    }

    public String getDueDateLocal() {
        return dueDateLocal;
    }

    public void setDueDateLocal(String dueDateLocal) {
        this.dueDateLocal = dueDateLocal;
    }

    public String getDueTimeLocal() {
        return dueTimeLocal;
    }

    public void setDueTimeLocal(String dueTimeLocal) {
        this.dueTimeLocal = dueTimeLocal;
    }

    public String getViewerTimezone() {
        return viewerTimezone;
    }

    public void setViewerTimezone(String viewerTimezone) {
        this.viewerTimezone = viewerTimezone;
    }

    public boolean isHasDueDate() {
        return hasDueDate;
    }

    public void setHasDueDate(boolean hasDueDate) {
        this.hasDueDate = hasDueDate;
    }

    public boolean isPastDue() {
        return pastDue;
    }

    public void setPastDue(boolean pastDue) {
        this.pastDue = pastDue;
    }

    public boolean isDueWithin24Hours() {
        return dueWithin24Hours;
    }

    public void setDueWithin24Hours(boolean dueWithin24Hours) {
        this.dueWithin24Hours = dueWithin24Hours;
    }

    public long getRemainingCountdownSeconds() {
        return remainingCountdownSeconds;
    }

    public void setRemainingCountdownSeconds(long remainingCountdownSeconds) {
        this.remainingCountdownSeconds = remainingCountdownSeconds;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public Integer getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public boolean isAllowLateSubmission() {
        return allowLateSubmission;
    }

    public void setAllowLateSubmission(boolean allowLateSubmission) {
        this.allowLateSubmission = allowLateSubmission;
    }

    public boolean isTeacherOrOwner() {
        return teacherOrOwner;
    }

    public void setTeacherOrOwner(boolean teacherOrOwner) {
        this.teacherOrOwner = teacherOrOwner;
    }

    public boolean isCanManage() {
        return canManage;
    }

    public void setCanManage(boolean canManage) {
        this.canManage = canManage;
    }

    public boolean isStudent() {
        return student;
    }

    public void setStudent(boolean student) {
        this.student = student;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public String getStudentStatus() {
        return studentStatus;
    }

    public void setStudentStatus(String studentStatus) {
        this.studentStatus = studentStatus;
    }

    public String getStudentStatusLabel() {
        return studentStatusLabel;
    }

    public void setStudentStatusLabel(String studentStatusLabel) {
        this.studentStatusLabel = studentStatusLabel;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean isCanSubmit() {
        return canSubmit;
    }

    public void setCanSubmit(boolean canSubmit) {
        this.canSubmit = canSubmit;
    }

    public boolean isCanUnsubmit() {
        return canUnsubmit;
    }

    public void setCanUnsubmit(boolean canUnsubmit) {
        this.canUnsubmit = canUnsubmit;
    }

    public boolean isCanRequestExtension() {
        return canRequestExtension;
    }

    public void setCanRequestExtension(boolean canRequestExtension) {
        this.canRequestExtension = canRequestExtension;
    }

    public String getEligibilityMessage() {
        return eligibilityMessage;
    }

    public void setEligibilityMessage(String eligibilityMessage) {
        this.eligibilityMessage = eligibilityMessage;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public String getRequestStatusLabel() {
        return requestStatusLabel;
    }

    public void setRequestStatusLabel(String requestStatusLabel) {
        this.requestStatusLabel = requestStatusLabel;
    }

    public String getRequestReason() {
        return requestReason;
    }

    public void setRequestReason(String requestReason) {
        this.requestReason = requestReason;
    }

    public String getExtendedDueFormatted() {
        return extendedDueFormatted;
    }

    public void setExtendedDueFormatted(String extendedDueFormatted) {
        this.extendedDueFormatted = extendedDueFormatted;
    }

    public boolean isExtensionExpired() { return extensionExpired; }

    public void setExtensionExpired(boolean extensionExpired) { this.extensionExpired = extensionExpired; }

    public int getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(int attemptCount) {
        this.attemptCount = attemptCount;
    }

    public SubmissionAttemptDto getLatestStudentSubmission() {
        return latestStudentSubmission;
    }

    public void setLatestStudentSubmission(SubmissionAttemptDto latestStudentSubmission) {
        this.latestStudentSubmission = latestStudentSubmission;
    }

    public List<SubmissionAttemptDto> getStudentSubmissions() {
        return studentSubmissions;
    }

    public void setStudentSubmissions(List<SubmissionAttemptDto> studentSubmissions) {
        this.studentSubmissions = studentSubmissions;
    }

    public long getTurnedInCount() {
        return turnedInCount;
    }

    public void setTurnedInCount(long turnedInCount) {
        this.turnedInCount = turnedInCount;
    }

    public long getNotSubmittedCount() {
        return notSubmittedCount;
    }

    public void setNotSubmittedCount(long notSubmittedCount) {
        this.notSubmittedCount = notSubmittedCount;
    }

    public long getMissingCount() {
        return missingCount;
    }

    public void setMissingCount(long missingCount) {
        this.missingCount = missingCount;
    }

    public long getExcusedCount() {
        return excusedCount;
    }

    public void setExcusedCount(long excusedCount) {
        this.excusedCount = excusedCount;
    }

    public long getGradedCount() {
        return gradedCount;
    }

    public void setGradedCount(long gradedCount) {
        this.gradedCount = gradedCount;
    }

    public long getPendingRequestCount() {
        return pendingRequestCount;
    }

    public void setPendingRequestCount(long pendingRequestCount) {
        this.pendingRequestCount = pendingRequestCount;
    }

    public List<TeacherStudentRecordDto> getRosterRecords() {
        return rosterRecords;
    }

    public void setRosterRecords(List<TeacherStudentRecordDto> rosterRecords) {
        this.rosterRecords = rosterRecords;
    }

    public List<ClassroomStudentDto> getClassroomStudents() {
        return classroomStudents;
    }

    public void setClassroomStudents(List<ClassroomStudentDto> classroomStudents) {
        this.classroomStudents = classroomStudents;
    }

    public List<Integer> getAssignedStudentIds() {
        return assignedStudentIds;
    }

    public void setAssignedStudentIds(List<Integer> assignedStudentIds) {
        this.assignedStudentIds = assignedStudentIds;
    }

    public String getAssignedStudentIdsCsv() {
        return assignedStudentIdsCsv;
    }

    public void setAssignedStudentIdsCsv(String assignedStudentIdsCsv) {
        this.assignedStudentIdsCsv = assignedStudentIdsCsv;
    }
}
