package com.globalclassroom.mapper;

import com.globalclassroom.dto.AssignmentSaveDto;
import com.globalclassroom.dto.ClassroomStudentDto;
import com.globalclassroom.dto.ClassworkItemDto;
import com.globalclassroom.dto.GradeSubmissionDto;
import com.globalclassroom.dto.MaterialSaveDto;
import com.globalclassroom.dto.RequestReviewDto;
import com.globalclassroom.dto.StudentRequestDto;
import com.globalclassroom.dto.SubmissionAttemptDto;
import com.globalclassroom.dto.SubmissionCreateDto;
import com.globalclassroom.dto.SubmissionFileDto;
import com.globalclassroom.dto.TeacherStudentRecordDto;
import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.Material;
import com.globalclassroom.entity.RecordStatus;
import com.globalclassroom.entity.RequestStatus;
import com.globalclassroom.entity.RequestType;
import com.globalclassroom.entity.Submission;
import com.globalclassroom.entity.User;
import com.globalclassroom.model.AssignmentFormModel;
import com.globalclassroom.model.GradeSubmissionFormModel;
import com.globalclassroom.model.MaterialFormModel;
import com.globalclassroom.model.RequestReviewFormModel;
import com.globalclassroom.model.StudentRequestFormModel;
import com.globalclassroom.model.SubmissionFormModel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class ClassworkMapper {

    private static final DateTimeFormatter DISPLAY_DT_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a");
    private static final DateTimeFormatter LOCAL_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter LOCAL_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // ----------------------------------------------------------------
    // FormModel -> Input DTO
    // ----------------------------------------------------------------

    public AssignmentSaveDto toAssignmentSaveDto(AssignmentFormModel form) {
        if (form == null) {
            return null;
        }
        AssignmentSaveDto dto = new AssignmentSaveDto();
        dto.setAssignmentId(form.getAssignmentId());
        dto.setClassroomId(form.getClassroomId());
        dto.setTitle(form.getTitle());
        dto.setDescription(form.getDescription());
        dto.setMaxScore(form.getMaxScore());
        dto.setMaxAttempts(form.getMaxAttempts());
        dto.setAllowLateSubmission(form.isAllowLateSubmission());
        dto.setDueDateLocal(form.getDueDateLocal());
        dto.setDueTimeLocal(form.getDueTimeLocal());
        dto.setAssignToAll(form.isAssignToAll());
        dto.setSelectedStudentIds(form.getSelectedStudentIds());
        dto.setTargetClassroomIds(form.getTargetClassroomIds());
        dto.setFiles(form.getFiles());
        dto.setAttachmentTypes(form.getAttachmentTypes());
        dto.setAttachmentUrls(form.getAttachmentUrls());
        dto.setAttachmentTitles(form.getAttachmentTitles());
        dto.setAttachmentIdsToRemove(form.getAttachmentIdsToRemove());
        return dto;
    }

    public MaterialSaveDto toMaterialSaveDto(MaterialFormModel form) {
        if (form == null) {
            return null;
        }
        MaterialSaveDto dto = new MaterialSaveDto();
        dto.setMaterialId(form.getMaterialId());
        dto.setClassroomId(form.getClassroomId());
        dto.setTitle(form.getTitle());
        dto.setDescription(form.getDescription());
        dto.setSourceType(form.getSourceType());
        dto.setExternalUrl(form.getExternalUrl());
        dto.setFile(form.getFile());
        dto.setFiles(form.getFiles());
        dto.setAttachmentTypes(form.getAttachmentTypes());
        dto.setAttachmentUrls(form.getAttachmentUrls());
        dto.setAttachmentTitles(form.getAttachmentTitles());
        return dto;
    }

    public SubmissionCreateDto toSubmissionCreateDto(SubmissionFormModel form) {
        if (form == null) {
            return null;
        }
        SubmissionCreateDto dto = new SubmissionCreateDto();
        dto.setAssignmentId(form.getAssignmentId());
        dto.setSubmissionText(form.getSubmissionText());
        dto.setFile(form.getFile());
        dto.setFiles(form.getFiles());
        return dto;
    }

    public GradeSubmissionDto toGradeSubmissionDto(GradeSubmissionFormModel form) {
        if (form == null) {
            return null;
        }
        GradeSubmissionDto dto = new GradeSubmissionDto();
        dto.setRecordId(form.getRecordId());
        dto.setAssignmentId(form.getAssignmentId());
        dto.setPointsEarned(form.getPointsEarned());
        dto.setGradeFeedback(form.getGradeFeedback());
        return dto;
    }

    public StudentRequestDto toStudentRequestDto(StudentRequestFormModel form) {
        if (form == null) {
            return null;
        }
        StudentRequestDto dto = new StudentRequestDto();
        dto.setAssignmentId(form.getAssignmentId());
        dto.setRequestType(form.getRequestType());
        dto.setReason(form.getReason());
        dto.setProposedDueDateLocal(form.getProposedDueDateLocal());
        dto.setProposedDueTimeLocal(form.getProposedDueTimeLocal());
        return dto;
    }

    public RequestReviewDto toRequestReviewDto(RequestReviewFormModel form) {
        if (form == null) {
            return null;
        }
        RequestReviewDto dto = new RequestReviewDto();
        dto.setRecordId(form.getRecordId());
        dto.setAssignmentId(form.getAssignmentId());
        dto.setDecision(form.getDecision());
        dto.setExtendedDueDateLocal(form.getExtendedDueDateLocal());
        dto.setExtendedDueTimeLocal(form.getExtendedDueTimeLocal());
        return dto;
    }

    // ----------------------------------------------------------------
    // Entity -> Output DTO
    // ----------------------------------------------------------------

    public ClassworkItemDto toAssignmentItemDto(Assignment a,
                                                AssignmentStudentRecord studentRecord,
                                                long turnedInCount,
                                                long notSubmittedCount,
                                                long pendingRequestCount,
                                                ZoneId viewerZone) {
        ClassworkItemDto dto = new ClassworkItemDto();
        dto.setId(a.getId());
        dto.setItemType("ASSIGNMENT");
        dto.setTitle(a.getTitle());
        dto.setDescription(a.getDescription());
        dto.setAuthorName(a.getCreatedBy() != null ? a.getCreatedBy().getFullName() : "Teacher");
        dto.setPostedAtFormatted(formatInstant(a.getCreatedAtUtc(), viewerZone));
        dto.setCreatedAt(a.getCreatedAtUtc());
        dto.setMaxScore(a.getMaxScore());
        dto.setMaxAttempts(a.getMaxAttempts());
        dto.setAllowLateSubmission(Boolean.TRUE.equals(a.getAllowLateSubmission()));
        dto.setDetailUrl("/assignment/detail?id=" + a.getId());

        if (a.getDueAtUtc() != null) {
            dto.setHasDueDate(true);
            ZonedDateTime dueLocal = ZonedDateTime.ofInstant(a.getDueAtUtc(), viewerZone);
            dto.setDueDateLocal(LOCAL_DATE_FMT.format(dueLocal));
            dto.setDueTimeLocal(LOCAL_TIME_FMT.format(dueLocal));
            dto.setDueFormatted("Due " + DISPLAY_DT_FMT.format(dueLocal));
            long secondsLeft = Duration.between(Instant.now(), a.getDueAtUtc()).getSeconds();
            dto.setDueWithin24Hours(secondsLeft > 0 && secondsLeft <= 86400);
        } else {
            dto.setHasDueDate(false);
            dto.setDueFormatted("No due date");
        }

        dto.setTurnedInCount(turnedInCount);
        dto.setNotSubmittedCount(notSubmittedCount);
        dto.setPendingRequestCount(pendingRequestCount);

        if (studentRecord != null) {
            RecordStatus status = studentRecord.getStatus() != null ? studentRecord.getStatus() : RecordStatus.NOT_SUBMITTED;
            dto.setStudentStatus(status.name());
            dto.setStudentStatusLabel(resolveStatusLabel(status));
            if (studentRecord.getFinalSubmission() != null && studentRecord.getFinalSubmission().getPointsEarned() != null) {
                dto.setStudentScoreText(formatScore(studentRecord.getFinalSubmission().getPointsEarned(), a.getMaxScore()));
            } else if (status == RecordStatus.EXCUSED) {
                dto.setStudentScoreText("Excused");
            }
        } else {
            dto.setStudentStatus(RecordStatus.NOT_SUBMITTED.name());
            dto.setStudentStatusLabel(resolveStatusLabel(RecordStatus.NOT_SUBMITTED));
        }

        return dto;
    }

    public ClassworkItemDto toMaterialItemDto(Material m, ZoneId viewerZone) {
        ClassworkItemDto dto = new ClassworkItemDto();
        dto.setId(m.getId());
        dto.setItemType("MATERIAL");
        dto.setTitle(m.getTitle());
        dto.setDescription(m.getDescription());
        dto.setAuthorName(m.getUploadedBy() != null ? m.getUploadedBy().getFullName() : "Teacher");
        dto.setPostedAtFormatted(formatInstant(m.getCreatedAtUtc(), viewerZone));
        dto.setCreatedAt(m.getCreatedAtUtc());
        dto.setMaterialFileName(m.getFileName());
        dto.setMaterialFileType(m.getFileType());

        List<SubmissionFileDto> matFiles = new ArrayList<>();
        if ("LINK".equalsIgnoreCase(m.getFileType()) && m.getFilePath() != null && !m.getFilePath().isBlank()) {
            dto.setLinkMaterial(true);
            dto.setMaterialExternalUrl(m.getFilePath().trim());
        } else if (m.getFilePath() != null && !m.getFilePath().isBlank()) {
            String[] segments = m.getFilePath().split("\\|");
            int idx = 0;
            for (String rawSeg : segments) {
                String seg = rawSeg != null ? rawSeg.trim() : "";
                if (seg.isEmpty()) continue;
                if (seg.startsWith("LINK::") || seg.startsWith("ATTACHMENTS::")) {
                    dto.setLinkMaterial(true);
                    dto.setMaterialExternalUrl(seg.substring(6));
                } else {
                    SubmissionFileDto f = new SubmissionFileDto();
                    f.setIndex(idx);
                    f.setFileName(extractDisplayFileName(seg));
                    f.setViewUrl("/files/materials/" + m.getId() + "/view?index=" + idx);
                    f.setDownloadUrl("/files/materials/" + m.getId() + "/download?index=" + idx);
                    matFiles.add(f);
                    idx++;
                }
            }
        }
        dto.setMaterialFiles(matFiles);
        if (!matFiles.isEmpty()) {
            dto.setMaterialDownloadUrl(matFiles.get(0).getDownloadUrl());
            dto.setMaterialFileName(matFiles.get(0).getFileName());
        }
        return dto;
    }

    public SubmissionAttemptDto toSubmissionAttemptDto(Submission s,
                                                       Integer finalSubmissionId,
                                                       BigDecimal maxScore,
                                                       ZoneId viewerZone) {
        SubmissionAttemptDto dto = new SubmissionAttemptDto();
        dto.setId(s.getId());
        dto.setAttemptNo(s.getAttemptNo());
        dto.setSubmissionText(s.getSubmissionText());
        dto.setSubmittedAtFormatted(formatInstant(s.getSubmittedAtUtc(), viewerZone));
        dto.setGradeStatus(s.getGradeStatus() != null ? s.getGradeStatus().name() : "PENDING");
        dto.setGradeFeedback(s.getGradeFeedback());
        dto.setFinalSubmission(finalSubmissionId != null && finalSubmissionId.equals(s.getId()));

        if (s.getPointsEarned() != null) {
            dto.setPointsEarnedText(formatScore(s.getPointsEarned(), maxScore));
            dto.setPointsEarnedValue(s.getPointsEarned().stripTrailingZeros().toPlainString());
        }

        List<SubmissionFileDto> fileDtos = new ArrayList<>();
        if (s.getFilePath() != null && !s.getFilePath().isBlank()) {
            String[] segments = s.getFilePath().split("\\|");
            int idx = 0;
            for (String rawSeg : segments) {
                String seg = rawSeg != null ? rawSeg.trim() : "";
                if (seg.isEmpty()) continue;
                SubmissionFileDto f = new SubmissionFileDto();
                f.setIndex(idx);
                f.setFileName(extractDisplayFileName(seg));
                f.setViewUrl("/files/submissions/" + s.getId() + "/view?index=" + idx);
                f.setDownloadUrl("/files/submissions/" + s.getId() + "/download?index=" + idx);
                fileDtos.add(f);
                idx++;
            }
        }
        dto.setFiles(fileDtos);
        dto.setHasFile(!fileDtos.isEmpty());
        if (!fileDtos.isEmpty()) {
            dto.setFileName(fileDtos.get(0).getFileName());
            dto.setDownloadUrl(fileDtos.get(0).getDownloadUrl());
        }
        return dto;
    }

    public TeacherStudentRecordDto toTeacherStudentRecordDto(AssignmentStudentRecord record,
                                                             List<SubmissionAttemptDto> attempts,
                                                             BigDecimal maxScore,
                                                             ZoneId viewerZone) {
        TeacherStudentRecordDto dto = new TeacherStudentRecordDto();
        dto.setRecordId(record.getId());

        User student = record.getStudent();
        if (student != null) {
            dto.setStudentId(student.getId());
            dto.setStudentName(student.getFullName());
            dto.setStudentEmail(student.getEmail());
            String name = student.getFullName() != null ? student.getFullName().trim() : "";
            dto.setStudentInitial(name.isEmpty() ? "S" : name.substring(0, 1).toUpperCase());
        }

        RecordStatus status = record.getStatus() != null ? record.getStatus() : RecordStatus.NOT_SUBMITTED;
        dto.setStatus(status.name());
        dto.setStatusLabel(resolveStatusLabel(status));
        dto.setLocked(record.isLocked());

        RequestType reqType = record.getRequestType() != null ? record.getRequestType() : RequestType.NONE;
        RequestStatus reqStatus = record.getRequestStatus() != null ? record.getRequestStatus() : RequestStatus.NONE;
        dto.setRequestType(reqType.name());
        dto.setRequestStatus(reqStatus.name());
        dto.setRequestStatusLabel(resolveRequestStatusLabel(reqType, reqStatus));
        dto.setRequestReason(record.getRequestReason());
        dto.setRequestPending(reqStatus == RequestStatus.PENDING);

        ZoneId safeZone = viewerZone != null ? viewerZone : ZoneId.of("Asia/Yangon");
        Instant extRef = record.getExtendedDueAtUtc();
        if (extRef != null) {
            ZonedDateTime zdt = ZonedDateTime.ofInstant(extRef, safeZone);
            dto.setExtendedDueFormatted(DISPLAY_DT_FMT.format(zdt));
            dto.setExtendedDueDateLocal(LOCAL_DATE_FMT.format(zdt));
            dto.setExtendedDueTimeLocal(LOCAL_TIME_FMT.format(zdt));
        } else if (reqStatus == RequestStatus.PENDING && reqType == RequestType.LATE_SUBMISSION) {
            ZonedDateTime defaultExt = ZonedDateTime.ofInstant(Instant.now().plus(Duration.ofHours(2)), safeZone);
            dto.setExtendedDueDateLocal(LOCAL_DATE_FMT.format(defaultExt));
            dto.setExtendedDueTimeLocal(LOCAL_TIME_FMT.format(defaultExt));
        }

        if (record.getFinalSubmission() != null) {
            Submission fin = record.getFinalSubmission();
            if (fin.getSubmittedAtUtc() != null) {
                dto.setLatestSubmittedAtFormatted(formatInstant(fin.getSubmittedAtUtc(), viewerZone));
            }
            if (fin.getPointsEarned() != null) {
                dto.setPointsEarnedText(formatScore(fin.getPointsEarned(), maxScore));
                dto.setPointsEarnedValue(fin.getPointsEarned().stripTrailingZeros().toPlainString());
            }
            dto.setGradeFeedback(fin.getGradeFeedback());
            dto.setFinalSubmission(toSubmissionAttemptDto(fin, fin.getId(), maxScore, viewerZone));
        } else if (attempts != null && !attempts.isEmpty()) {
            dto.setLatestSubmittedAtFormatted(attempts.get(0).getSubmittedAtFormatted());
        }

        dto.setAttemptCount(attempts != null ? attempts.size() : 0);
        dto.setSubmissions(attempts);
        return dto;
    }

    // ----------------------------------------------------------------
    // Label & Formatting Helpers
    // ----------------------------------------------------------------

    public ClassroomStudentDto toClassroomStudentDto(ClassroomMember member) {
        if (member == null || member.getUser() == null) {
            return null;
        }
        User u = member.getUser();
        ClassroomStudentDto dto = new ClassroomStudentDto();
        dto.setId(u.getId());
        dto.setFullName(u.getFullName());
        dto.setEmail(u.getEmail());
        String name = u.getFullName() != null ? u.getFullName().trim() : "";
        dto.setInitial(name.isEmpty() ? "S" : name.substring(0, 1).toUpperCase());
        return dto;
    }

    public String resolveStatusLabel(RecordStatus status) {
        if (status == null) {
            return "Not Submitted";
        }
        return switch (status) {
            case NOT_SUBMITTED -> "Not Submitted";
            case TURNED_IN, SUBMITTED -> "Turned In";
            case TURNED_IN_LATE -> "Turned In Late";
            case MISSING -> "Missing";
            case GRADED -> "Graded";
            case EXCUSED -> "Excused";
        };
    }

    public String resolveRequestStatusLabel(RequestType type, RequestStatus status) {
        if (status == null || status == RequestStatus.NONE) {
            return "None";
        }
        String typeWord = (type == RequestType.EXCUSE) ? "Excuse" : "Late Submission";
        return switch (status) {
            case PENDING -> typeWord + " Pending";
            case APPROVED -> typeWord + " Approved";
            case REJECTED -> typeWord + " Rejected";
            default -> "None";
        };
    }

    public String formatInstant(Instant instant, ZoneId zone) {
        if (instant == null) {
            return "";
        }
        ZoneId safeZone = zone != null ? zone : ZoneId.of("Asia/Yangon");
        return DISPLAY_DT_FMT.format(ZonedDateTime.ofInstant(instant, safeZone));
    }

    public String formatScore(BigDecimal earned, BigDecimal max) {
        if (earned == null) {
            return "";
        }
        String earnedStr = earned.stripTrailingZeros().toPlainString();
        if (max != null) {
            return earnedStr + " / " + max.stripTrailingZeros().toPlainString();
        }
        return earnedStr;
    }

    private String extractDisplayFileName(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return "";
        }
        Path p = Paths.get(filePath);
        String name = p.getFileName() != null ? p.getFileName().toString() : filePath;
        int sep = name.indexOf("__");
        if (sep > 0 && sep + 2 < name.length()) {
            return name.substring(sep + 2);
        }
        return name;
    }
}
