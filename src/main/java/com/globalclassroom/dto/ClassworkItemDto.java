package com.globalclassroom.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Flat DTO representing either an assignment or material card in the Classwork tab
 * and student "View your work" modal.
 */
public class ClassworkItemDto {

    private Integer id;
    private String itemType; // "ASSIGNMENT" or "MATERIAL"
    private String title;
    private String description;
    private String authorName;
    private String postedAtFormatted;
    @JsonSerialize(using = InstantIsoSerializer.class)
    private Instant createdAt;

    private String dueDateLocal;
    private String dueTimeLocal;
    private String dueFormatted;
    private boolean dueWithin24Hours;
    private boolean hasDueDate;

    private BigDecimal maxScore;
    private Integer maxAttempts;
    private boolean allowLateSubmission;

    // Student status fields
    private String studentStatus;
    private String studentStatusLabel;
    private String studentScoreText;

    // Teacher counters
    private long turnedInCount;
    private long notSubmittedCount;
    private long pendingRequestCount;
    private List<Integer> assignedStudentIds;
    private String assignedStudentIdsCsv;

    // Material fields
    private String materialFileName;
    private String materialFileType;
    private String materialDownloadUrl;
    private String materialExternalUrl;
    private boolean linkMaterial;
    private boolean canManage;
    private List<SubmissionFileDto> materialFiles;
    private List<ClassworkAttachmentDto> attachments;

    private String detailUrl;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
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

    public Instant getCreatedAt() { return createdAt; }

    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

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

    public String getDueFormatted() {
        return dueFormatted;
    }

    public void setDueFormatted(String dueFormatted) {
        this.dueFormatted = dueFormatted;
    }

    public boolean isDueWithin24Hours() {
        return dueWithin24Hours;
    }

    public void setDueWithin24Hours(boolean dueWithin24Hours) {
        this.dueWithin24Hours = dueWithin24Hours;
    }

    public boolean isHasDueDate() {
        return hasDueDate;
    }

    public void setHasDueDate(boolean hasDueDate) {
        this.hasDueDate = hasDueDate;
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

    public String getStudentScoreText() {
        return studentScoreText;
    }

    public void setStudentScoreText(String studentScoreText) {
        this.studentScoreText = studentScoreText;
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

    public long getPendingRequestCount() {
        return pendingRequestCount;
    }

    public void setPendingRequestCount(long pendingRequestCount) {
        this.pendingRequestCount = pendingRequestCount;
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

    public String getMaterialFileName() {
        return materialFileName;
    }

    public void setMaterialFileName(String materialFileName) {
        this.materialFileName = materialFileName;
    }

    public String getMaterialFileType() {
        return materialFileType;
    }

    public void setMaterialFileType(String materialFileType) {
        this.materialFileType = materialFileType;
    }

    public String getMaterialDownloadUrl() {
        return materialDownloadUrl;
    }

    public void setMaterialDownloadUrl(String materialDownloadUrl) {
        this.materialDownloadUrl = materialDownloadUrl;
    }

    public String getMaterialExternalUrl() {
        return materialExternalUrl;
    }

    public void setMaterialExternalUrl(String materialExternalUrl) {
        this.materialExternalUrl = materialExternalUrl;
    }

    public boolean isLinkMaterial() {
        return linkMaterial;
    }

    public void setLinkMaterial(boolean linkMaterial) {
        this.linkMaterial = linkMaterial;
    }

    public boolean isCanManage() {
        return canManage;
    }

    public void setCanManage(boolean canManage) {
        this.canManage = canManage;
    }

    public List<SubmissionFileDto> getMaterialFiles() {
        return materialFiles;
    }

    public void setMaterialFiles(List<SubmissionFileDto> materialFiles) {
        this.materialFiles = materialFiles;
    }

    public List<ClassworkAttachmentDto> getAttachments() { return attachments; }
    public void setAttachments(List<ClassworkAttachmentDto> attachments) { this.attachments = attachments; }

    public String getDetailUrl() {
        return detailUrl;
    }

    public void setDetailUrl(String detailUrl) {
        this.detailUrl = detailUrl;
    }
}
