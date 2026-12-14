package com.globalclassroom.dto;

import java.util.List;

/**
 * Flat DTO representing one student's assignment record in the Teacher Submissions Overview table.
 */
public class TeacherStudentRecordDto {

    private Integer recordId;
    private Integer studentId;
    private String studentName;
    private String studentEmail;
    private String studentInitial;
    private String status;
    private String statusLabel;
    private boolean locked;
    private String latestSubmittedAtFormatted;
    private int attemptCount;
    private String requestType;
    private String requestStatus;
    private String requestStatusLabel;
    private String requestReason;
    private String extendedDueFormatted;
    private boolean extensionExpired;
    private String extendedDueDateLocal;
    private String extendedDueTimeLocal;
    private boolean requestPending;
    private String pointsEarnedText;
    private String pointsEarnedValue;
    private String gradeFeedback;
    private SubmissionAttemptDto finalSubmission;
    private List<SubmissionAttemptDto> submissions;

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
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

    public String getStudentInitial() {
        return studentInitial;
    }

    public void setStudentInitial(String studentInitial) {
        this.studentInitial = studentInitial;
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

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String getLatestSubmittedAtFormatted() {
        return latestSubmittedAtFormatted;
    }

    public void setLatestSubmittedAtFormatted(String latestSubmittedAtFormatted) {
        this.latestSubmittedAtFormatted = latestSubmittedAtFormatted;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(int attemptCount) {
        this.attemptCount = attemptCount;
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

    public String getExtendedDueDateLocal() {
        return extendedDueDateLocal;
    }

    public void setExtendedDueDateLocal(String extendedDueDateLocal) {
        this.extendedDueDateLocal = extendedDueDateLocal;
    }

    public String getExtendedDueTimeLocal() {
        return extendedDueTimeLocal;
    }

    public void setExtendedDueTimeLocal(String extendedDueTimeLocal) {
        this.extendedDueTimeLocal = extendedDueTimeLocal;
    }

    public boolean isRequestPending() {
        return requestPending;
    }

    public void setRequestPending(boolean requestPending) {
        this.requestPending = requestPending;
    }

    public String getPointsEarnedText() {
        return pointsEarnedText;
    }

    public void setPointsEarnedText(String pointsEarnedText) {
        this.pointsEarnedText = pointsEarnedText;
    }

    public String getPointsEarnedValue() {
        return pointsEarnedValue;
    }

    public void setPointsEarnedValue(String pointsEarnedValue) {
        this.pointsEarnedValue = pointsEarnedValue;
    }

    public String getGradeFeedback() {
        return gradeFeedback;
    }

    public void setGradeFeedback(String gradeFeedback) {
        this.gradeFeedback = gradeFeedback;
    }

    public SubmissionAttemptDto getFinalSubmission() {
        return finalSubmission;
    }

    public void setFinalSubmission(SubmissionAttemptDto finalSubmission) {
        this.finalSubmission = finalSubmission;
    }

    public List<SubmissionAttemptDto> getSubmissions() {
        return submissions;
    }

    public void setSubmissions(List<SubmissionAttemptDto> submissions) {
        this.submissions = submissions;
    }
}
