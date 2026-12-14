package com.globalclassroom.service;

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
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.User;
import com.globalclassroom.mapper.AnnouncementMapper;
import com.globalclassroom.repository.AnnouncementRepository;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.NotificationRepository;
import com.globalclassroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class AnnouncementServiceImpl implements AnnouncementService {

    private static final Path UPLOAD_ROOT = Paths.get("C:/ACE_GlobalClassroom/uploads/announcements")
            .toAbsolutePath().normalize();
    private static final long MAX_FILE_SIZE_BYTES = 20L * 1024L * 1024L;
    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            ".exe", ".bat", ".cmd", ".sh", ".jsp", ".jspx", ".js", ".msi", ".vbs", ".ps1", ".php", ".asp", ".aspx"
    );

    private static final Set<String> ALLOWED_HTML_TAGS = Set.of(
            "b", "strong", "i", "em", "u", "ul", "ol", "li", "p", "br", "div"
    );
    private static final Pattern DANGEROUS_BLOCK_PATTERN = Pattern.compile(
            "(?is)<(script|style|iframe|object|embed|svg|math)\\b[^>]*>.*?</\\1>"
    );
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<(/?)([a-zA-Z0-9]+)(?:\\s[^>]*)?>");
    private static final Pattern YOUTUBE_ID_PATTERN = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|embed/|shorts/|live/)|youtu\\.be/)([A-Za-z0-9_-]{11})"
    );

    private final AnnouncementRepository announcementRepository;
    private final ClassroomRepository classroomRepository;
    private final ClassroomMemberRepository classroomMemberRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final AnnouncementMapper announcementMapper;
    private final NotificationService notificationService;

    @Autowired
    public AnnouncementServiceImpl(AnnouncementRepository announcementRepository,
                                   ClassroomRepository classroomRepository,
                                   ClassroomMemberRepository classroomMemberRepository,
                                   UserRepository userRepository,
                                   NotificationRepository notificationRepository,
                                   AnnouncementMapper announcementMapper,
                                   NotificationService notificationService) {
        this.announcementRepository = announcementRepository;
        this.classroomRepository = classroomRepository;
        this.classroomMemberRepository = classroomMemberRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.announcementMapper = announcementMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementDto> getClassroomAnnouncements(Integer classroomId, Integer viewerUserId) {
        Classroom classroom = classroomRepository.findById(classroomId != null ? classroomId.longValue() : null)
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole viewerRole = resolveMemberRole(classroom, viewerUserId);
        if (viewerRole == null) {
            throw new SecurityException("You do not have access to this classroom.");
        }

        boolean isTeacherOrOwner = isTeacherOrOwner(viewerRole);
        List<Announcement> entities = announcementRepository.findVisibleByClassroomId(classroomId, viewerUserId, isTeacherOrOwner);
        if (entities.isEmpty()) {
            return List.of();
        }

        return mapAnnouncementsWithBatchFetch(classroom, entities);
    }

    @Override
    public AnnouncementCreateResponseDto createAnnouncements(AnnouncementCreateDto dto, Integer userId) {
        if (dto == null || userId == null) {
            throw new IllegalArgumentException("Invalid announcement request.");
        }

        User author = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user."));

        Classroom primaryClassroom = classroomRepository.findById(dto.getClassroomId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid classroom."));

        ClassroomMemberRole primaryRole = resolveMemberRole(primaryClassroom, userId);
        if (primaryRole == null) {
            throw new SecurityException("You must be an active member of this classroom to post.");
        }
        if (primaryRole == ClassroomMemberRole.STUDENT && isStudentMuted(primaryClassroom.getId(), userId)) {
            throw new SecurityException("You are muted in this classroom and cannot post announcements.");
        }

        boolean isTeacherOrOwner = isTeacherOrOwner(primaryRole);

        String sanitizedContent = sanitizeHtml(dto.getContent());
        String plainText = sanitizedContent.replaceAll("<[^>]*>", " ").replace("&nbsp;", " ").trim();

        List<ValidatedYoutube> validatedYoutubes = validateYoutubeAttachments(dto.getYoutubeUrls(), dto.getYoutubeTitles());
        List<ValidatedLink> validatedLinks = validateLinkAttachments(dto.getLinkUrls(), dto.getLinkTitles());
        List<ValidatedFile> validatedFiles = validateUploadedFiles(dto.getFiles());

        boolean hasAttachments = !validatedYoutubes.isEmpty() || !validatedLinks.isEmpty() || !validatedFiles.isEmpty();
        if (plainText.isEmpty() && !hasAttachments) {
            throw new IllegalArgumentException("Announcement content or attachment cannot be empty.");
        }

        String title = (dto.getTitle() != null && !dto.getTitle().trim().isEmpty())
                ? dto.getTitle().trim()
                : (plainText.length() > 60 ? plainText.substring(0, 60) + "..." : plainText);
        if (title.isEmpty()) {
            title = "Announcement";
        }
        if (title.length() > 200) {
            title = title.substring(0, 200);
        }

        List<Classroom> targetClassrooms = resolveTargetClassrooms(primaryClassroom, dto.getTargetClassroomIds(), userId, isTeacherOrOwner);

        String targetStatus = (isTeacherOrOwner && "Draft".equalsIgnoreCase(dto.getStatus()))
                ? "Draft"
                : "Published";

        boolean targetAllStudents = true;
        List<User> targetStudents = Collections.emptyList();

        if (isTeacherOrOwner && targetClassrooms.size() == 1 && Boolean.FALSE.equals(dto.getTargetAllStudents())) {
            targetStudents = resolveTargetStudents(targetClassrooms.get(0).getId(), dto.getRecipientStudentIds());
            if (targetStudents.isEmpty()) {
                throw new IllegalArgumentException("Please select at least one student or choose All students.");
            }
            targetAllStudents = false;
        }

        List<Path> writtenFilePaths = new ArrayList<>();
        List<AnnouncementDto> createdDtos = new ArrayList<>();

        try {
            ensureUploadDirectory();

            for (Classroom targetClass : targetClassrooms) {
                Instant publishAt = "Published".equals(targetStatus) ? Instant.now() : null;
                Announcement announcement = announcementMapper.toEntity(
                        targetClass, author, title, sanitizedContent, targetStatus, targetAllStudents, publishAt
                );

                for (ValidatedYoutube yt : validatedYoutubes) {
                    announcement.getAttachments().add(
                            announcementMapper.toYoutubeAttachmentEntity(announcement, yt.title(), yt.normalizedUrl(), yt.videoId())
                    );
                }

                for (ValidatedLink link : validatedLinks) {
                    announcement.getAttachments().add(
                            announcementMapper.toLinkAttachmentEntity(announcement, link.title(), link.url())
                    );
                }

                for (ValidatedFile vf : validatedFiles) {
                    String storedName = UUID.randomUUID() + vf.extension();
                    Path destination = UPLOAD_ROOT.resolve(storedName).normalize();
                    if (!destination.startsWith(UPLOAD_ROOT)) {
                        throw new SecurityException("Invalid file storage path.");
                    }
                    Files.write(destination, vf.bytes());
                    writtenFilePaths.add(destination);

                    announcement.getAttachments().add(
                            announcementMapper.toFileAttachmentEntity(
                                    announcement, vf.originalName(), storedName, destination.toString(), vf.mimeType(), vf.sizeBytes()
                            )
                    );
                }

                if (!targetAllStudents) {
                    for (User student : targetStudents) {
                        announcement.getRecipients().add(announcementMapper.toRecipientEntity(announcement, student));
                    }
                }

                announcementRepository.save(announcement);

                if ("Published".equals(targetStatus)) {
                    String notifTitle = "New announcement in " + targetClass.getClassName();
                    String notifMsg = "**" + author.getFullName() + "** posted a new announcement in **" + targetClass.getClassName() + "**.";
                    if (targetAllStudents) {
                        notificationService.notifyClassroomMembers(
                                targetClass.getId(), userId, "ANNOUNCEMENT",
                                notifTitle, notifMsg, announcement.getId(), null
                        );
                    } else {
                        notificationService.notifySpecificUsers(
                                targetStudents, targetClass, "ANNOUNCEMENT",
                                notifTitle, notifMsg, announcement.getId(), null
                        );
                    }
                }

                ClassroomMemberRole roleInTarget = resolveMemberRole(targetClass, userId);
                boolean postByInstructor = isTeacherOrOwner(roleInTarget);
                String roleStr = roleInTarget != null ? roleInTarget.name() : "STUDENT";
                createdDtos.add(announcementMapper.toDto(
                        announcement,
                        postByInstructor,
                        roleStr,
                        announcement.getComments(),
                        announcement.getAttachments(),
                        announcement.getRecipients()
                ));
            }

            return announcementMapper.toCreateResponseDto(createdDtos, dto.getClassroomId());
        } catch (RuntimeException | IOException ex) {
            for (Path p : writtenFilePaths) {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            }
            if (ex instanceof RuntimeException runtimeEx) {
                throw runtimeEx;
            }
            throw new IllegalStateException("Failed to save uploaded attachment.", ex);
        }
    }

    @Override
    public AnnouncementDto publishAnnouncement(Integer announcementId, Integer userId) {
        if (announcementId == null || userId == null) {
            throw new IllegalArgumentException("Invalid announcement or user.");
        }
        Announcement announcement = announcementRepository.findById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException("Announcement not found.");
        }
        if (!announcement.getCreatedBy().getId().equals(userId)) {
            throw new SecurityException("Only the author can publish this draft.");
        }

        announcement.setStatus("Published");
        announcement.setPublishAtUtc(Instant.now());
        announcementRepository.save(announcement);

        List<AnnouncementDto> mapped = mapAnnouncementsWithBatchFetch(announcement.getClassroom(), List.of(announcement));
        return mapped.get(0);
    }

    @Override
    public AnnouncementDto editAnnouncement(Integer announcementId, String content, Integer userId) {
        if (announcementId == null || userId == null) {
            throw new IllegalArgumentException("Invalid announcement or user.");
        }
        Announcement announcement = announcementRepository.findById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException("Announcement not found.");
        }

        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }
        if (announcement.getCreatedBy() == null || !announcement.getCreatedBy().getId().equals(userId)) {
            throw new SecurityException("Only the author can edit this announcement.");
        }
        if (role == ClassroomMemberRole.STUDENT && isStudentMuted(classroom.getId(), userId)) {
            throw new SecurityException("You are muted in this classroom and cannot edit announcements.");
        }

        String sanitizedContent = sanitizeHtml(content);
        String plainText = sanitizedContent.replaceAll("<[^>]*>", " ").replace("&nbsp;", " ").trim();
        List<AnnouncementAttachment> attachments = announcementRepository.findAttachmentsByAnnouncementIds(List.of(announcementId));
        if (plainText.isEmpty() && attachments.isEmpty()) {
            throw new IllegalArgumentException("Announcement content or attachment cannot be empty.");
        }

        String title = plainText.length() > 60 ? plainText.substring(0, 60) + "..." : plainText;
        if (title.isEmpty()) {
            title = "Announcement";
        }
        if (title.length() > 200) {
            title = title.substring(0, 200);
        }

        announcement.setTitle(title);
        announcement.setContent(sanitizedContent);
        announcementRepository.save(announcement);

        List<AnnouncementDto> mapped = mapAnnouncementsWithBatchFetch(classroom, List.of(announcement));
        return mapped.get(0);
    }

    @Override
    public AnnouncementDto moveAnnouncementToTop(Integer announcementId, Integer userId) {
        if (announcementId == null || userId == null) {
            throw new IllegalArgumentException("Invalid announcement or user.");
        }
        Announcement announcement = announcementRepository.findById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException("Announcement not found.");
        }

        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }
        if (announcement.getCreatedBy() == null || !announcement.getCreatedBy().getId().equals(userId)) {
            throw new SecurityException("Only the author can move this post to the top.");
        }
        if (role == ClassroomMemberRole.STUDENT && isStudentMuted(classroom.getId(), userId)) {
            throw new SecurityException("You are muted in this classroom and cannot modify announcements.");
        }

        announcement.setCreatedAtUtc(Instant.now());
        announcementRepository.save(announcement);

        List<AnnouncementDto> mapped = mapAnnouncementsWithBatchFetch(classroom, List.of(announcement));
        return mapped.get(0);
    }

    @Override
    public CommentDto addComment(CommentCreateDto dto, Integer userId) {
        if (dto == null || dto.getCommentText() == null || dto.getCommentText().trim().isEmpty()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }

        Announcement announcement = announcementRepository.findById(dto.getAnnouncementId());
        User user = userRepository.findById(userId).orElse(null);
        if (announcement == null || user == null) {
            throw new IllegalArgumentException("Announcement or user not found.");
        }

        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }
        if (role == ClassroomMemberRole.STUDENT && isStudentMuted(classroom.getId(), userId)) {
            throw new SecurityException("You are muted in this classroom and cannot post comments.");
        }
        if (!canUserViewAnnouncement(announcement, userId, isTeacherOrOwner(role))) {
            throw new SecurityException("You do not have permission to comment on this announcement.");
        }

        AnnouncementComment comment = announcementMapper.toCommentEntity(announcement, user, dto.getCommentText().trim());
        announcementRepository.saveComment(comment);

        if (announcement.getCreatedBy() != null && !announcement.getCreatedBy().getId().equals(userId)) {
            notificationService.notifyUser(
                    announcement.getCreatedBy().getId(),
                    classroom.getId(),
                    announcement.getId(),
                    null,
                    "COMMENT",
                    "New comment in " + classroom.getClassName(),
                    "**" + user.getFullName() + "** commented on your announcement in **" + classroom.getClassName() + "**.",
                    "/classroom/stream?id=" + classroom.getId()
            );
        }

        return announcementMapper.toCommentDto(comment);
    }

    @Override
    public CommentDto editComment(Integer commentId, String commentText, Integer userId) {
        if (commentId == null || userId == null) {
            throw new IllegalArgumentException("Invalid comment request.");
        }
        if (commentText == null || commentText.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }

        AnnouncementComment comment = announcementRepository.findCommentById(commentId);
        if (comment == null) {
            throw new IllegalArgumentException("Comment not found.");
        }

        Announcement announcement = comment.getAnnouncement();
        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }
        if (comment.getUser() == null || !comment.getUser().getId().equals(userId)) {
            throw new SecurityException("Only the author can edit this comment.");
        }
        if (role == ClassroomMemberRole.STUDENT && isStudentMuted(classroom.getId(), userId)) {
            throw new SecurityException("You are muted in this classroom and cannot edit comments.");
        }

        comment.setCommentText(commentText.trim());
        comment.setUpdatedAtUtc(Instant.now());
        announcementRepository.saveComment(comment);

        return announcementMapper.toCommentDto(comment);
    }

    @Override
    public void deleteComment(Integer commentId, Integer userId) {
        if (commentId == null || userId == null) {
            throw new IllegalArgumentException("Invalid comment request.");
        }
        AnnouncementComment comment = announcementRepository.findCommentById(commentId);
        if (comment == null) {
            throw new IllegalArgumentException("Comment not found.");
        }

        Classroom classroom = comment.getAnnouncement().getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }
        boolean isAuthor = comment.getUser() != null && comment.getUser().getId().equals(userId);
        if (!isAuthor && !isTeacherOrOwner(role)) {
            throw new SecurityException("You are not allowed to delete this comment.");
        }

        announcementRepository.deleteComment(comment);
    }

    @Override
    public void deleteAnnouncement(Integer announcementId, Integer userId) {
        Announcement announcement = announcementRepository.findById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException("Announcement not found.");
        }
        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        boolean isAuthor = announcement.getCreatedBy() != null && announcement.getCreatedBy().getId().equals(userId);
        if (!isAuthor && !isTeacherOrOwner(role)) {
            throw new SecurityException("You are not allowed to delete this post.");
        }

        List<AnnouncementAttachment> attachments = announcementRepository.findAttachmentsByAnnouncementIds(List.of(announcementId));
        List<Path> filesToDelete = new ArrayList<>();
        for (AnnouncementAttachment att : attachments) {
            if (att.getAttachmentType() == AnnouncementAttachmentType.FILE && att.getFilePath() != null) {
                Path p = Paths.get(att.getFilePath()).toAbsolutePath().normalize();
                if (p.startsWith(UPLOAD_ROOT)) {
                    filesToDelete.add(p);
                }
            }
        }

        notificationRepository.unlinkAnnouncement(announcementId);
        announcementRepository.delete(announcement);

        for (Path p : filesToDelete) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public void reportAbuse(Integer announcementId, String reason, String note, Integer userId) {
        if (announcementId == null || userId == null) {
            throw new IllegalArgumentException("Invalid report request.");
        }
        String cleanReason = reason != null ? reason.trim() : "";
        if (cleanReason.isEmpty()) {
            throw new IllegalArgumentException("Please select a reason for reporting this post.");
        }
        if (cleanReason.length() > 100) {
            cleanReason = cleanReason.substring(0, 100);
        }

        Announcement announcement = announcementRepository.findById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException("Announcement not found.");
        }
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole reporterRole = resolveMemberRole(classroom, userId);
        if (reporterRole == null) {
            throw new SecurityException("You must be an active member of this classroom.");
        }
        if (!canUserViewAnnouncement(announcement, userId, isTeacherOrOwner(reporterRole))) {
            throw new SecurityException("You do not have permission to view or report this post.");
        }
        if (announcement.getCreatedBy() != null && announcement.getCreatedBy().getId().equals(userId)) {
            throw new IllegalArgumentException("You cannot report your own post.");
        }

        User ownerUser = resolveClassroomOwner(classroom);
        if (ownerUser == null || ownerUser.getId() == null) {
            throw new IllegalStateException("Class owner could not be found.");
        }

        String reporterPrefix = "**" + reporter.getFullName() + "** reported ";
        if (notificationRepository.existsActiveAbuseReport(ownerUser.getId(), announcement.getId(), reporterPrefix)) {
            throw new IllegalStateException("You have already submitted an active report for this post.");
        }

        String authorName = announcement.getCreatedBy() != null ? announcement.getCreatedBy().getFullName() : "a class member";
        String cleanNote = note != null ? note.trim().replaceAll("\\s+", " ") : "";
        if (cleanNote.length() > 300) {
            cleanNote = cleanNote.substring(0, 300) + "...";
        }

        String title = "[" + classroom.getClassName() + "] Report abuse";
        if (title.length() > 200) {
            title = title.substring(0, 200);
        }
        StringBuilder msg = new StringBuilder();
        msg.append(reporterPrefix)
           .append("**").append(authorName).append("**'s post — Reason: **").append(cleanReason).append("**");
        if (!cleanNote.isEmpty()) {
            msg.append(" · Note: ").append(cleanNote);
        }

        notificationService.notifyUser(
                ownerUser.getId(),
                classroom.getId(),
                announcement.getId(),
                null,
                "REPORT_ABUSE",
                title,
                msg.toString(),
                "/classroom/stream?id=" + classroom.getId() + "#post-" + announcement.getId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassroomStudentDto> getClassroomStudents(Integer classroomId, Integer requesterUserId) {
        Classroom classroom = classroomRepository.findById(classroomId != null ? classroomId.longValue() : null)
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole role = resolveMemberRole(classroom, requesterUserId);
        if (!isTeacherOrOwner(role)) {
            throw new SecurityException("Only instructors can view the student targeting list.");
        }

        List<ClassroomMember> students = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);
        List<ClassroomStudentDto> dtos = new ArrayList<>();
        for (ClassroomMember cm : students) {
            ClassroomStudentDto dto = announcementMapper.toStudentDto(cm);
            if (dto != null) {
                dtos.add(dto);
            }
        }
        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizedAttachmentFile getAuthorizedAttachmentFile(Integer attachmentId, Integer userId) {
        if (attachmentId == null || userId == null) {
            throw new IllegalArgumentException("Invalid attachment request.");
        }

        AnnouncementAttachment att = announcementRepository.findAttachmentById(attachmentId)
                .orElseThrow(() -> new IllegalArgumentException("Attachment not found."));

        if (att.getAttachmentType() != AnnouncementAttachmentType.FILE || att.getFilePath() == null) {
            throw new IllegalArgumentException("Attachment is not a downloadable file.");
        }

        Announcement announcement = att.getAnnouncement();
        Classroom classroom = announcement.getClassroom();
        ClassroomMemberRole role = resolveMemberRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You do not have access to this classroom.");
        }

        if (!canUserViewAnnouncement(announcement, userId, isTeacherOrOwner(role))) {
            throw new SecurityException("You do not have access to this attachment.");
        }

        Path path = Paths.get(att.getFilePath()).toAbsolutePath().normalize();
        if (!path.startsWith(UPLOAD_ROOT) || !Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Uploaded file is missing on server.");
        }

        return new AuthorizedAttachmentFile(att.getOriginalFileName(), att.getMimeType(), path);
    }

    // ----------------------------------------------------------------
    // Internal Helpers
    // ----------------------------------------------------------------

    private List<AnnouncementDto> mapAnnouncementsWithBatchFetch(Classroom classroom, List<Announcement> entities) {
        List<Integer> ids = new ArrayList<>(entities.size());
        for (Announcement a : entities) {
            ids.add(a.getId());
        }

        Map<Integer, List<AnnouncementComment>> commentsByAnnId = new HashMap<>();
        for (AnnouncementComment c : announcementRepository.findCommentsByAnnouncementIds(ids)) {
            commentsByAnnId.computeIfAbsent(c.getAnnouncement().getId(), k -> new ArrayList<>()).add(c);
        }

        Map<Integer, List<AnnouncementAttachment>> attachmentsByAnnId = new HashMap<>();
        for (AnnouncementAttachment att : announcementRepository.findAttachmentsByAnnouncementIds(ids)) {
            attachmentsByAnnId.computeIfAbsent(att.getAnnouncement().getId(), k -> new ArrayList<>()).add(att);
        }

        Map<Integer, List<AnnouncementRecipient>> recipientsByAnnId = new HashMap<>();
        for (AnnouncementRecipient rec : announcementRepository.findRecipientsByAnnouncementIds(ids)) {
            recipientsByAnnId.computeIfAbsent(rec.getAnnouncement().getId(), k -> new ArrayList<>()).add(rec);
        }

        Map<Integer, ClassroomMemberRole> roleByUserId = new HashMap<>();
        for (ClassroomMember cm : classroomMemberRepository.findActiveMembersByClassroomId(classroom.getId())) {
            if (cm.getUser() != null && cm.getRole() != null) {
                roleByUserId.put(cm.getUser().getId(), cm.getRole());
            }
        }
        if (classroom.getTeacher() != null) {
            roleByUserId.putIfAbsent(classroom.getTeacher().getId(), ClassroomMemberRole.OWNER);
        }

        List<AnnouncementDto> dtos = new ArrayList<>(entities.size());
        for (Announcement entity : entities) {
            Integer authorId = entity.getCreatedBy() != null ? entity.getCreatedBy().getId() : null;
            ClassroomMemberRole authorRole = authorId != null ? roleByUserId.get(authorId) : null;
            boolean instructorPost = isTeacherOrOwner(authorRole)
                    || (classroom.getTeacher() != null && classroom.getTeacher().getId().equals(authorId));
            String authorRoleLabel = authorRole != null
                    ? authorRole.name()
                    : (instructorPost ? ClassroomMemberRole.OWNER.name() : ClassroomMemberRole.STUDENT.name());

            dtos.add(announcementMapper.toDto(
                    entity,
                    instructorPost,
                    authorRoleLabel,
                    commentsByAnnId.getOrDefault(entity.getId(), Collections.emptyList()),
                    attachmentsByAnnId.getOrDefault(entity.getId(), Collections.emptyList()),
                    recipientsByAnnId.getOrDefault(entity.getId(), Collections.emptyList())
            ));
        }

        return dtos;
    }

    private User resolveClassroomOwner(Classroom classroom) {
        if (classroom == null) {
            return null;
        }
        for (ClassroomMember cm : classroomMemberRepository.findActiveMembersByClassroomId(classroom.getId())) {
            if (cm.getRole() == ClassroomMemberRole.OWNER && cm.getUser() != null) {
                return cm.getUser();
            }
        }
        return classroom.getTeacher();
    }

    private boolean isStudentMuted(Integer classroomId, Integer userId) {
        return classroomMemberRepository.findActiveMembership(classroomId, userId)
                .map(ClassroomMember::isMuted)
                .orElse(false);
    }

    private ClassroomMemberRole resolveMemberRole(Classroom classroom, Integer userId) {
        if (classroom == null || userId == null) {
            return null;
        }
        Optional<ClassroomMember> membership = classroomMemberRepository.findActiveMembership(classroom.getId(), userId);
        if (membership.isPresent()) {
            return membership.get().getRole();
        }
        if (classroom.getTeacher() != null && classroom.getTeacher().getId().equals(userId)) {
            return ClassroomMemberRole.OWNER;
        }
        return null;
    }

    private boolean isTeacherOrOwner(ClassroomMemberRole role) {
        return role == ClassroomMemberRole.OWNER || role == ClassroomMemberRole.TEACHER;
    }

    private boolean canUserViewAnnouncement(Announcement announcement, Integer userId, boolean isTeacherOrOwner) {
        if (announcement == null || userId == null) {
            return false;
        }
        boolean isAuthor = announcement.getCreatedBy() != null && announcement.getCreatedBy().getId().equals(userId);
        if ("Draft".equalsIgnoreCase(announcement.getStatus())) {
            return isAuthor;
        }
        if (isTeacherOrOwner || isAuthor) {
            return true;
        }
        if (announcement.getTargetAllStudents() == null || announcement.getTargetAllStudents()) {
            return true;
        }
        return announcementRepository.isRecipient(announcement.getId(), userId);
    }

    private List<Classroom> resolveTargetClassrooms(Classroom primaryClassroom,
                                                    List<Integer> requestedIds,
                                                    Integer userId,
                                                    boolean isTeacherOrOwner) {
        if (!isTeacherOrOwner || requestedIds == null || requestedIds.isEmpty()) {
            return List.of(primaryClassroom);
        }

        Set<Integer> uniqueIds = new LinkedHashSet<>();
        for (Integer id : requestedIds) {
            if (id != null && id > 0) {
                uniqueIds.add(id);
            }
        }
        if (uniqueIds.isEmpty()) {
            return List.of(primaryClassroom);
        }

        Map<Integer, Classroom> classrooms = new LinkedHashMap<>();
        for (Integer cid : uniqueIds) {
            Classroom cls = classroomRepository.findById(cid.longValue())
                    .orElseThrow(() -> new IllegalArgumentException("Selected classroom not found (ID: " + cid + ")."));
            if (cls.isArchived()) {
                throw new IllegalArgumentException("Cannot post to archived classroom: " + cls.getClassName());
            }
            ClassroomMemberRole role = resolveMemberRole(cls, userId);
            if (!isTeacherOrOwner(role)) {
                throw new SecurityException("You are not an instructor in classroom: " + cls.getClassName());
            }
            classrooms.put(cid, cls);
        }

        return new ArrayList<>(classrooms.values());
    }

    private List<User> resolveTargetStudents(Integer classroomId, List<Integer> requestedStudentIds) {
        if (requestedStudentIds == null || requestedStudentIds.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Integer> requestedSet = new LinkedHashSet<>();
        for (Integer sid : requestedStudentIds) {
            if (sid != null && sid > 0) {
                requestedSet.add(sid);
            }
        }
        if (requestedSet.isEmpty()) {
            return Collections.emptyList();
        }

        List<ClassroomMember> activeStudents = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);
        Map<Integer, User> validStudentMap = new HashMap<>();
        for (ClassroomMember cm : activeStudents) {
            if (cm.getUser() != null) {
                validStudentMap.put(cm.getUser().getId(), cm.getUser());
            }
        }

        List<User> resolved = new ArrayList<>();
        for (Integer sid : requestedSet) {
            User student = validStudentMap.get(sid);
            if (student != null) {
                resolved.add(student);
            }
        }
        return resolved;
    }

    private String sanitizeHtml(String rawHtml) {
        if (rawHtml == null) {
            return "";
        }
        String cleaned = DANGEROUS_BLOCK_PATTERN.matcher(rawHtml.trim()).replaceAll("");
        Matcher matcher = HTML_TAG_PATTERN.matcher(cleaned);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            boolean isClosing = "/".equals(matcher.group(1));
            String tag = matcher.group(2).toLowerCase(Locale.ROOT);
            String replacement = "";
            if (ALLOWED_HTML_TAGS.contains(tag)) {
                if ("br".equals(tag)) {
                    replacement = isClosing ? "" : "<br>";
                } else {
                    replacement = isClosing ? "</" + tag + ">" : "<" + tag + ">";
                }
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString().trim();
    }

    private List<ValidatedYoutube> validateYoutubeAttachments(List<String> urls, List<String> titles) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyList();
        }
        List<ValidatedYoutube> result = new ArrayList<>();
        for (int i = 0; i < urls.size(); i++) {
            String rawUrl = urls.get(i);
            if (rawUrl == null || rawUrl.trim().isEmpty()) {
                continue;
            }
            String trimmedUrl = rawUrl.trim();
            String videoId = extractYoutubeVideoId(trimmedUrl);
            if (videoId == null) {
                throw new IllegalArgumentException("Invalid YouTube URL: " + trimmedUrl);
            }
            String title = (titles != null && i < titles.size() && titles.get(i) != null && !titles.get(i).isBlank())
                    ? titles.get(i).trim()
                    : "YouTube Video (" + videoId + ")";
            if (title.length() > 255) {
                title = title.substring(0, 255);
            }
            result.add(new ValidatedYoutube(videoId, "https://www.youtube.com/watch?v=" + videoId, title));
        }
        return result;
    }

    private String extractYoutubeVideoId(String url) {
        try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                return null;
            }
        } catch (IllegalArgumentException ex) {
            return null;
        }
        Matcher m = YOUTUBE_ID_PATTERN.matcher(url);
        return m.find() ? m.group(1) : null;
    }

    private List<ValidatedLink> validateLinkAttachments(List<String> urls, List<String> titles) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyList();
        }
        List<ValidatedLink> result = new ArrayList<>();
        for (int i = 0; i < urls.size(); i++) {
            String rawUrl = urls.get(i);
            if (rawUrl == null || rawUrl.trim().isEmpty()) {
                continue;
            }
            String trimmedUrl = rawUrl.trim();
            URI uri;
            try {
                uri = URI.create(trimmedUrl);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Invalid link URL: " + trimmedUrl);
            }
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))
                    || uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("Link URL must start with http:// or https:// and have a valid host.");
            }
            if (trimmedUrl.length() > 1000) {
                throw new IllegalArgumentException("Link URL is too long.");
            }
            String title = (titles != null && i < titles.size() && titles.get(i) != null && !titles.get(i).isBlank())
                    ? titles.get(i).trim()
                    : uri.getHost();
            if (title.length() > 255) {
                title = title.substring(0, 255);
            }
            result.add(new ValidatedLink(trimmedUrl, title));
        }
        return result;
    }

    private List<ValidatedFile> validateUploadedFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return Collections.emptyList();
        }
        List<ValidatedFile> result = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            if (file.getSize() > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("File exceeds maximum allowed size of 20 MB: " + file.getOriginalFilename());
            }
            String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "attachment";
            String baseName = Paths.get(rawName).getFileName().toString().replaceAll("[\\r\\n]", "").trim();
            if (baseName.isEmpty()) {
                baseName = "attachment";
            }
            if (baseName.length() > 255) {
                baseName = baseName.substring(0, 255);
            }

            String ext = "";
            int dotIdx = baseName.lastIndexOf('.');
            if (dotIdx >= 0) {
                ext = baseName.substring(dotIdx).toLowerCase(Locale.ROOT);
                if (!ext.matches("\\.[a-z0-9]{1,12}")) {
                    ext = "";
                }
            }
            if (BLOCKED_EXTENSIONS.contains(ext)) {
                throw new IllegalArgumentException("Unsupported or unsafe file type: " + baseName);
            }

            String mimeType = file.getContentType();
            if (mimeType == null || mimeType.isBlank()) {
                mimeType = "application/octet-stream";
            }
            if (mimeType.length() > 150) {
                mimeType = mimeType.substring(0, 150);
            }

            byte[] bytes;
            try {
                bytes = file.getBytes();
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to read uploaded file: " + baseName, ex);
            }

            result.add(new ValidatedFile(baseName, ext, mimeType, file.getSize(), bytes));
        }
        return result;
    }

    private void ensureUploadDirectory() throws IOException {
        if (!Files.exists(UPLOAD_ROOT)) {
            Files.createDirectories(UPLOAD_ROOT);
        }
    }

    private record ValidatedYoutube(String videoId, String normalizedUrl, String title) {}
    private record ValidatedLink(String url, String title) {}
    private record ValidatedFile(String originalName, String extension, String mimeType, long sizeBytes, byte[] bytes) {}
}
