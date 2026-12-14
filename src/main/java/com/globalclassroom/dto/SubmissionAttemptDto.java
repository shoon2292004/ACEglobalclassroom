package com.globalclassroom.dto;

import java.util.List;

/**
 * Flat DTO representing a single immutable submission attempt.
 */
public class SubmissionAttemptDto {

    private Integer id;
    private Integer attemptNo;
    private String fileName;
    private String downloadUrl;
    private boolean hasFile;
    private List<SubmissionFileDto> files;
    private String submissionText;
    private String submittedAtFormatted;
    private String gradeStatus;
    private String pointsEarnedText;
    private String pointsEarnedValue;
    private String gradeFeedback;
    private boolean finalSubmission;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAttemptNo() {
        return attemptNo;
    }

    public void setAttemptNo(Integer attemptNo) {
        this.attemptNo = attemptNo;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public boolean isHasFile() {
        return hasFile;
    }

    public void setHasFile(boolean hasFile) {
        this.hasFile = hasFile;
    }

    public List<SubmissionFileDto> getFiles() {
        return files;
    }

    public void setFiles(List<SubmissionFileDto> files) {
        this.files = files;
    }

    public String getPointsEarnedValue() {
        return pointsEarnedValue;
    }

    public void setPointsEarnedValue(String pointsEarnedValue) {
        this.pointsEarnedValue = pointsEarnedValue;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public void setSubmissionText(String submissionText) {
        this.submissionText = submissionText;
    }

    public String getSubmittedAtFormatted() {
        return submittedAtFormatted;
    }

    public void setSubmittedAtFormatted(String submittedAtFormatted) {
        this.submittedAtFormatted = submittedAtFormatted;
    }

    public String getGradeStatus() {
        return gradeStatus;
    }

    public void setGradeStatus(String gradeStatus) {
        this.gradeStatus = gradeStatus;
    }

    public String getPointsEarnedText() {
        return pointsEarnedText;
    }

    public void setPointsEarnedText(String pointsEarnedText) {
        this.pointsEarnedText = pointsEarnedText;
    }

    public String getGradeFeedback() {
        return gradeFeedback;
    }

    public void setGradeFeedback(String gradeFeedback) {
        this.gradeFeedback = gradeFeedback;
    }

    public boolean isFinalSubmission() {
        return finalSubmission;
    }

    public void setFinalSubmission(boolean finalSubmission) {
        this.finalSubmission = finalSubmission;
    }
}
