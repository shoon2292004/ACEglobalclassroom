package com.globalclassroom.mapper;

import com.globalclassroom.dto.AnnouncementAttachmentDto;
import com.globalclassroom.dto.AnnouncementCreateDto;
import com.globalclassroom.dto.AnnouncementCreateResponseDto;
import com.globalclassroom.dto.AnnouncementDto;
import com.globalclassroom.dto.ClassroomStudentDto;
import com.globalclassroom.dto.CommentCreateDto;
import com.globalclassroom.dto.CommentDto;
import com.globalclassroom.entity.Announcement;
import com.globalclassroom.entity.AnnouncementAttachment;
import com.globalclassroom.entity.AnnouncementAttachmentType;
import com.globalclassroom.entity.AnnouncementComment;
import com.globalclassroom.entity.AnnouncementRecipient;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.User;
import com.globalclassroom.model.AnnouncementFormModel;
import com.globalclassroom.model.CommentFormModel;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class AnnouncementMapper {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a")
                             .withZone(ZoneId.of("Asia/Yangon"));

    // ----------------------------------------------------------------
    // FormModel -> DTO
    // ----------------------------------------------------------------

    public AnnouncementCreateDto toCreateDto(AnnouncementFormModel form) {
        if (form == null) return null;
        AnnouncementCreateDto dto = new AnnouncementCreateDto();
        dto.setClassroomId(form.getClassroomId());
        dto.setTargetClassroomIds(form.getTargetClassroomIds());
        dto.setTitle(form.getTitle());
        dto.setContent(form.getContent());
        dto.setStatus(form.getStatus());
        dto.setTargetAllStudents(form.getTargetAllStudents());
        dto.setRecipientStudentIds(form.getRecipientStudentIds());
        dto.setYoutubeUrls(form.getYoutubeUrls());
        dto.setYoutubeTitles(form.getYoutubeTitles());
        dto.setLinkUrls(form.getLinkUrls());
        dto.setLinkTitles(form.getLinkTitles());
        dto.setFiles(form.getFiles());
        return dto;
    }

    public CommentCreateDto toCommentCreateDto(CommentFormModel form) {
        if (form == null) return null;
        CommentCreateDto dto = new CommentCreateDto();
        dto.setClassroomId(form.getClassroomId());
        dto.setAnnouncementId(form.getAnnouncementId());
        dto.setParentId(form.getParentId());
        dto.setCommentText(form.getCommentText());
        return dto;
    }

    // ----------------------------------------------------------------
    // DTO -> Entity
    // ----------------------------------------------------------------

    public Announcement toEntity(Classroom classroom,
                                 User author,
                                 String title,
                                 String sanitizedContent,
                                 String status,
                                 boolean targetAllStudents,
                                 Instant publishAtUtc) {
        Announcement announcement = new Announcement();
        announcement.setClassroom(classroom);
        announcement.setCreatedBy(author);
        announcement.setTitle(title);
        announcement.setContent(sanitizedContent);
        announcement.setStatus(status);
        announcement.setTargetAllStudents(targetAllStudents);
        announcement.setPublishAtUtc(publishAtUtc);
        return announcement;
    }

    public AnnouncementAttachment toYoutubeAttachmentEntity(Announcement announcement, String title, String url, String videoId) {
        AnnouncementAttachment att = new AnnouncementAttachment();
        att.setAnnouncement(announcement);
        att.setAttachmentType(AnnouncementAttachmentType.YOUTUBE);
        att.setTitle(title);
        att.setUrl(url);
        att.setYoutubeVideoId(videoId);
        return att;
    }

    public AnnouncementAttachment toLinkAttachmentEntity(Announcement announcement, String title, String url) {
        AnnouncementAttachment att = new AnnouncementAttachment();
        att.setAnnouncement(announcement);
        att.setAttachmentType(AnnouncementAttachmentType.LINK);
        att.setTitle(title);
        att.setUrl(url);
        return att;
    }

    public AnnouncementAttachment toFileAttachmentEntity(Announcement announcement,
                                                         String originalName,
                                                         String storedName,
                                                         String filePath,
                                                         String mimeType,
                                                         long sizeBytes) {
        AnnouncementAttachment att = new AnnouncementAttachment();
        att.setAnnouncement(announcement);
        att.setAttachmentType(AnnouncementAttachmentType.FILE);
        att.setTitle(originalName);
        att.setOriginalFileName(originalName);
        att.setStoredFileName(storedName);
        att.setFilePath(filePath);
        att.setMimeType(mimeType);
        att.setFileSizeBytes(sizeBytes);
        return att;
    }

    public AnnouncementRecipient toRecipientEntity(Announcement announcement, User student) {
        AnnouncementRecipient recipient = new AnnouncementRecipient();
        recipient.setAnnouncement(announcement);
        recipient.setStudent(student);
        return recipient;
    }

    public AnnouncementComment toCommentEntity(Announcement announcement, User user, String commentText) {
        AnnouncementComment comment = new AnnouncementComment();
        comment.setAnnouncement(announcement);
        comment.setUser(user);
        comment.setCommentText(commentText);
        return comment;
    }

    // ----------------------------------------------------------------
    // Entity -> DTO
    // ----------------------------------------------------------------

    public AnnouncementCreateResponseDto toCreateResponseDto(List<AnnouncementDto> createdList, long primaryClassroomId) {
        AnnouncementCreateResponseDto response = new AnnouncementCreateResponseDto();
        response.setAnnouncements(createdList != null ? createdList : List.of());
        response.setCreatedCount(response.getAnnouncements().size());

        AnnouncementDto currentClassPost = response.getAnnouncements().stream()
                .filter(a -> a.getClassroomId() != null && a.getClassroomId().longValue() == primaryClassroomId)
                .findFirst()
                .orElse(null);

        response.setPostedToCurrentClass(currentClassPost != null);
        response.setPrimary(currentClassPost != null
                ? currentClassPost
                : (response.getAnnouncements().isEmpty() ? null : response.getAnnouncements().get(0)));
        return response;
    }

    public AnnouncementDto toDto(Announcement entity) {
        return toDto(entity, false, "STUDENT");
    }

    public AnnouncementDto toDto(Announcement entity, boolean instructorPost, String authorRole) {
        if (entity == null) return null;
        return toDto(entity, instructorPost, authorRole,
                entity.getComments(), entity.getAttachments(), entity.getRecipients());
    }

    public AnnouncementDto toDto(Announcement entity,
                                 boolean instructorPost,
                                 String authorRole,
                                 List<AnnouncementComment> comments,
                                 List<AnnouncementAttachment> attachments,
                                 List<AnnouncementRecipient> recipients) {
        if (entity == null) return null;

        AnnouncementDto dto = new AnnouncementDto();
        dto.setId(entity.getId());
        dto.setClassroomId(entity.getClassroom().getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setStatus(entity.getStatus());
        dto.setTargetAllStudents(entity.getTargetAllStudents() == null || entity.getTargetAllStudents());
        dto.setInstructorPost(instructorPost);
        dto.setAuthorRole(authorRole);
        dto.setAuthorRoleLabel(resolveAuthorRoleLabel(authorRole, instructorPost));
        dto.setCreatedAtFormatted(formatInstant(entity.getCreatedAtUtc()));
        dto.setCreatedAt(entity.getCreatedAtUtc());

        if (entity.getCreatedBy() != null) {
            dto.setAuthorId(entity.getCreatedBy().getId());
            String fullName = entity.getCreatedBy().getFullName();
            dto.setAuthorName(fullName);
            dto.setAuthorInitial(extractInitial(fullName));
        }

        List<CommentDto> commentDtos = new ArrayList<>();
        if (comments != null) {
            for (AnnouncementComment c : comments) {
                commentDtos.add(toCommentDto(c));
            }
        }
        dto.setComments(commentDtos);
        dto.setCommentCount(commentDtos.size());

        List<AnnouncementAttachmentDto> attachmentDtos = new ArrayList<>();
        if (attachments != null) {
            for (AnnouncementAttachment att : attachments) {
                attachmentDtos.add(toAttachmentDto(att));
            }
        }
        dto.setAttachments(attachmentDtos);

        List<String> recipientNames = new ArrayList<>();
        if (!dto.isTargetAllStudents() && recipients != null) {
            for (AnnouncementRecipient rec : recipients) {
                if (rec.getStudent() != null && rec.getStudent().getFullName() != null) {
                    recipientNames.add(rec.getStudent().getFullName());
                }
            }
        }
        dto.setRecipientNames(recipientNames);
        dto.setRecipientCount(recipientNames.size());

        return dto;
    }

    public AnnouncementAttachmentDto toAttachmentDto(AnnouncementAttachment entity) {
        if (entity == null) return null;

        AnnouncementAttachmentDto dto = new AnnouncementAttachmentDto();
        dto.setId(entity.getId());
        dto.setAttachmentType(entity.getAttachmentType() != null ? entity.getAttachmentType().name() : "");
        dto.setTitle(entity.getTitle());
        dto.setUrl(entity.getUrl());
        dto.setOriginalFileName(entity.getOriginalFileName());
        dto.setMimeType(entity.getMimeType());
        dto.setFileSizeBytes(entity.getFileSizeBytes());
        dto.setFileSizeFormatted(formatFileSize(entity.getFileSizeBytes()));
        dto.setYoutubeVideoId(entity.getYoutubeVideoId());
        if (entity.getId() != null && entity.getAttachmentType() != null
                && "FILE".equals(entity.getAttachmentType().name())) {
            dto.setDownloadUrl("/classroom/api/announcements/attachments/" + entity.getId());
        }
        return dto;
    }

    public ClassroomStudentDto toStudentDto(ClassroomMember member) {
        if (member == null || member.getUser() == null) return null;
        User u = member.getUser();
        ClassroomStudentDto dto = new ClassroomStudentDto();
        dto.setId(u.getId());
        dto.setFullName(u.getFullName());
        dto.setEmail(u.getEmail());
        dto.setInitial(extractInitial(u.getFullName()));
        return dto;
    }

    public CommentDto toCommentDto(AnnouncementComment entity) {
        if (entity == null) return null;

        CommentDto dto = new CommentDto();
        dto.setId(entity.getId());
        dto.setCommentText(entity.getCommentText());
        dto.setCreatedAtFormatted(formatInstant(entity.getCreatedAtUtc()));
        boolean edited = entity.getCreatedAtUtc() != null
                && entity.getUpdatedAtUtc() != null
                && entity.getUpdatedAtUtc().isAfter(entity.getCreatedAtUtc().plusMillis(500));
        dto.setEdited(edited);

        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
            String fullName = entity.getUser().getFullName();
            dto.setUserName(fullName);
            dto.setUserInitial(extractInitial(fullName));
        }
        return dto;
    }

    private String resolveAuthorRoleLabel(String authorRole, boolean instructorPost) {
        if ("TEACHER".equalsIgnoreCase(authorRole)) {
            return "Co-teacher";
        }
        if ("OWNER".equalsIgnoreCase(authorRole) || instructorPost) {
            return "Teacher";
        }
        return "Student";
    }

    private String formatInstant(Instant instant) {
        return instant != null ? FORMATTER.format(instant) : "";
    }

    private String extractInitial(String name) {
        if (name == null || name.trim().isEmpty()) return "U";
        return name.trim().substring(0, 1).toUpperCase();
    }

    private String formatFileSize(Long bytes) {
        if (bytes == null || bytes < 0) return "";
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        return String.format(Locale.US, "%.1f MB", mb);
    }
}
