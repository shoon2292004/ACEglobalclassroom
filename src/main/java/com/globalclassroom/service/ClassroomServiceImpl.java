package com.globalclassroom.service;

import com.globalclassroom.dto.ClassroomAppearanceDto;
import com.globalclassroom.dto.ClassroomAppearanceSaveDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.ClassroomCreateDto;
import com.globalclassroom.dto.ClassroomEditDto;
import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.dto.StreamActivityDto;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.GradingPeriod;
import com.globalclassroom.entity.ReportCard;
import com.globalclassroom.entity.ReportCardStatus;
import com.globalclassroom.mapper.ClassroomMapper;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.UserRepository;
import com.globalclassroom.repository.GradingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class ClassroomServiceImpl implements ClassroomService {

    private static final String CODE_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int CODE_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Path BANNER_UPLOAD_ROOT = Paths.get("C:/ACE_GlobalClassroom/uploads/banners")
            .toAbsolutePath().normalize();
    private static final long MAX_BANNER_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_BANNER_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> ALLOWED_BANNER_MIMES = Set.of("image/jpeg", "image/jpg", "image/png", "image/webp");
    private static final Set<String> ALLOWED_PRESET_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".svg");

    private final ClassroomRepository classroomRepository;
    private final ClassroomMemberRepository classroomMemberRepository;
    private final UserRepository userRepository;
    private final ClassroomMapper classroomMapper;
    private final NotificationService notificationService;
    private final GradingRepository gradingRepository;

    @Autowired
    public ClassroomServiceImpl(ClassroomRepository classroomRepository,
                                ClassroomMemberRepository classroomMemberRepository,
                                UserRepository userRepository,
                                ClassroomMapper classroomMapper,
                                NotificationService notificationService,
                                GradingRepository gradingRepository) {
        this.classroomRepository = classroomRepository;
        this.classroomMemberRepository = classroomMemberRepository;
        this.userRepository = userRepository;
        this.classroomMapper = classroomMapper;
        this.notificationService = notificationService;
        this.gradingRepository = gradingRepository;
    }

    @Override
    public ClassroomCardDto createClassroom(ClassroomCreateDto dto, Integer creatorId) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("Class name is required.");
        }
        if (dto.getCourseCode() == null || dto.getCourseCode().isBlank()) {
            throw new IllegalArgumentException("Subject / Course code is required.");
        }
        if (creatorId == null) {
            throw new IllegalArgumentException("Session expired or user not found. Please log in again.");
        }

        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new IllegalArgumentException("Session expired or user not found. Please log in again."));

        String classCode = generateUniqueClassCode();
        Classroom classroom = classroomMapper.toEntity(dto, creator, classCode);
        classroom = classroomRepository.saveClassroom(classroom);

        ClassroomMember ownerMember = classroomMapper.toMemberEntity(classroom, creator, ClassroomMemberRole.OWNER);
        classroomRepository.saveMember(ownerMember);

        return classroomMapper.toCardDto(classroom, "teaching", ClassroomMemberRole.OWNER.name(), "0 Students Enrolled");
    }

    @Override
    public ClassroomCardDto joinClassroom(String classCode, Integer studentId) {
        if (classCode == null || classCode.isBlank()) {
            throw new IllegalArgumentException("Please enter a valid class code.");
        }
        if (studentId == null) {
            throw new IllegalArgumentException("Session expired or user not found. Please log in again.");
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Session expired or user not found. Please log in again."));

        String normalizedCode = classCode.trim().toUpperCase();

        Classroom classroom = classroomRepository.findByClassCode(normalizedCode)
                .orElseThrow(() -> new IllegalArgumentException("No class found with code: " + normalizedCode + ". Check the code and try again."));

        boolean alreadyMember = classroomRepository.isUserAlreadyMember(
                classroom.getId().longValue(),
                student.getId().longValue()
        );

        if (alreadyMember) {
            throw new IllegalArgumentException("You are already enrolled in this class (\"" + classroom.getClassName() + "\").");
        }

        ClassroomMember existingInactive = classroomMemberRepository
                .findMembershipAnyStatus(classroom.getId(), student.getId())
                .orElse(null);

        if (existingInactive != null) {
            existingInactive.setStatus("active");
            existingInactive.setRole(ClassroomMemberRole.STUDENT);
            existingInactive.setMuted(false);
            existingInactive.setJoinedAtUtc(Instant.now());
            classroomMemberRepository.save(existingInactive);
        } else {
            ClassroomMember studentMember = classroomMapper.toMemberEntity(classroom, student, ClassroomMemberRole.STUDENT);
            classroomRepository.saveMember(studentMember);
        }

        if (classroom.getTeacher() != null && !classroom.getTeacher().getId().equals(student.getId())) {
            notificationService.notifyUser(
                    classroom.getTeacher().getId(),
                    classroom.getId(),
                    null,
                    null,
                    "MEMBER_JOINED",
                    "Student joined class",
                    "**" + student.getFullName() + "** joined **" + classroom.getClassName() + "** using the class code.",
                    "/classroom/people?id=" + classroom.getId()
            );
        }

        String teacherName = (classroom.getTeacher() != null && classroom.getTeacher().getFullName() != null)
                ? classroom.getTeacher().getFullName()
                : "Teacher";
        return classroomMapper.toCardDto(classroom, "enrolled", ClassroomMemberRole.STUDENT.name(), teacherName);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassroomStreamDto getClassroomStream(Integer classroomId, Integer viewerUserId) {
        if (classroomId == null || viewerUserId == null) {
            return null;
        }
        Classroom classroom = classroomRepository.findById(classroomId.longValue()).orElse(null);
        if (classroom == null) {
            return null;
        }

        ClassroomMemberRole memberRole = resolveActiveRole(classroom, viewerUserId);
        if (memberRole == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }

        if (classroom.getTeacher() != null) {
            classroom.getTeacher().getFullName();
        }
        ClassroomStreamDto streamDto = classroomMapper.toStreamDto(classroom, memberRole);
        if (memberRole == ClassroomMemberRole.STUDENT && streamDto != null) {
            boolean isMuted = classroomMemberRepository.findActiveMembership(classroomId, viewerUserId)
                    .map(ClassroomMember::isMuted)
                    .orElse(false);
            streamDto.setMutedStudent(isMuted);
        }
        return streamDto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StreamActivityDto> getPublishedReportCardActivities(Integer classroomId, Integer viewerUserId) {
        if (classroomId == null || viewerUserId == null) return List.of();
        Classroom classroom = classroomRepository.findById(classroomId.longValue()).orElse(null);
        if (classroom == null) return List.of();
        ClassroomMemberRole role = resolveActiveRole(classroom, viewerUserId);
        if (role == null) throw new SecurityException("You are not an active member of this classroom.");

        Map<Integer, StreamActivityDto> activitiesByPeriod = new HashMap<>();
        if (role == ClassroomMemberRole.STUDENT) {
            for (ReportCard reportCard : gradingRepository.findPublishedReportCardsByClassroomAndStudent(classroomId, viewerUserId)) {
                addReportCardActivity(activitiesByPeriod, classroom, reportCard);
            }
        } else {
            for (GradingPeriod period : gradingRepository.findPeriodsByClassroomId(classroomId)) {
                for (ReportCard reportCard : gradingRepository.findReportCardsByPeriodId(period.getId())) {
                    if (reportCard.getStatus() == ReportCardStatus.PUBLISHED) {
                        addReportCardActivity(activitiesByPeriod, classroom, reportCard);
                    }
                }
            }
        }
        return new ArrayList<>(activitiesByPeriod.values());
    }

    private void addReportCardActivity(Map<Integer, StreamActivityDto> activities,
                                       Classroom classroom,
                                       ReportCard reportCard) {
        if (reportCard == null || reportCard.getStatus() != ReportCardStatus.PUBLISHED
                || reportCard.getGradingPeriod() == null || reportCard.getGradingPeriod().getId() == null) return;
        Instant publishedAt = reportCard.getPublishedAtUtc() != null ? reportCard.getPublishedAtUtc() : reportCard.getCreatedAtUtc();
        if (publishedAt == null) return;
        Integer periodId = reportCard.getGradingPeriod().getId();
        StreamActivityDto existing = activities.get(periodId);
        if (existing != null && existing.getCreatedAt() != null && !publishedAt.isAfter(existing.getCreatedAt())) return;
        StreamActivityDto activity = new StreamActivityDto();
        activity.setActivityType("REPORT_CARD");
        activity.setAuthorName(classroom.getTeacher() != null && classroom.getTeacher().getFullName() != null
                ? classroom.getTeacher().getFullName() : "Teacher");
        activity.setTitle(reportCard.getGradingPeriod().getPeriodName());
        activity.setCreatedAt(publishedAt);
        activity.setPostedAt(DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a")
                .withZone(ZoneId.of("Asia/Yangon")).format(publishedAt));
        activity.setUrl("/classroom/reportcard?id=" + classroom.getId() + "&periodId=" + periodId);
        activities.put(periodId, activity);
    }

    @Override
    @Transactional
    public void setArchiveStatus(Integer classroomId, Integer userId, boolean archived) {
        if (classroomId == null || userId == null) {
            throw new IllegalArgumentException("Invalid classroom or user ID.");
        }

        Classroom classroom = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new RuntimeException("Classroom not found."));

        if (classroom.getTeacher() == null || !classroom.getTeacher().getId().equals(userId)) {
            throw new SecurityException("Only the class owner can archive or restore this class.");
        }

        classroomRepository.updateArchiveStatus(classroomId, archived);
    }

    @Override
    @Transactional
    public void unenrollClassroom(Integer classroomId, Integer userId) {
        if (classroomId == null || userId == null) {
            throw new IllegalArgumentException("Invalid classroom or user ID.");
        }

        Classroom classroom = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMember member = classroomMemberRepository.findActiveMembership(classroomId, userId)
                .orElseThrow(() -> new SecurityException("You are not an active member of this classroom."));

        if (member.getRole() == ClassroomMemberRole.OWNER
                || (classroom.getTeacher() != null && classroom.getTeacher().getId().equals(userId))) {
            throw new SecurityException("The class owner cannot unenroll. Transfer ownership or archive/delete the class instead.");
        }

        member.setStatus("inactive");
        classroomMemberRepository.save(member);
    }

    @Override
    @Transactional
    public void editClassroom(ClassroomEditDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid edit classroom request.");
        }

        String cleanName = dto.getClassName() != null ? dto.getClassName().trim() : "";
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Class name is required.");
        }
        if (cleanName.length() > 100) {
            cleanName = cleanName.substring(0, 100);
        }

        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole role = resolveActiveRole(classroom, actorUserId);
        if (role != ClassroomMemberRole.OWNER && role != ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Only teachers or the class owner can edit class details.");
        }

        classroom.setClassName(cleanName);
        classroom.setSection(trimToNullMax(dto.getSection(), 100));
        classroom.setSubject(trimToNullMax(dto.getSubject(), 100));
        classroomRepository.saveClassroom(classroom);
    }

    @Override
    @Transactional
    public ClassroomCardDto copyClassroom(Integer classroomId, Integer actorUserId) {
        if (classroomId == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid copy classroom request.");
        }

        Classroom original = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole role = resolveActiveRole(original, actorUserId);
        if (role != ClassroomMemberRole.OWNER && role != ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Only teachers or the class owner can copy this class.");
        }

        User creator = userRepository.findById(actorUserId)
                .orElseThrow(() -> new IllegalArgumentException("Session expired or user not found. Please log in again."));

        String copyName = "Copy of " + (original.getClassName() != null ? original.getClassName().trim() : "Classroom");
        if (copyName.length() > 100) {
            copyName = copyName.substring(0, 100);
        }

        Classroom copy = new Classroom();
        copy.setTeacher(creator);
        copy.setClassName(copyName);
        copy.setSection(original.getSection());
        copy.setSubject(original.getSubject());
        copy.setBannerTheme(original.getBannerTheme());
        if (original.getBannerImageUrl() != null
                && original.getBannerImageUrl().startsWith(ClassroomMapper.PRESET_BANNER_PREFIX)) {
            copy.setBannerImageUrl(original.getBannerImageUrl());
        }
        copy.setClassCode(generateUniqueClassCode());
        copy.setArchived(false);

        copy = classroomRepository.saveClassroom(copy);

        ClassroomMember ownerMember = classroomMapper.toMemberEntity(copy, creator, ClassroomMemberRole.OWNER);
        classroomRepository.saveMember(ownerMember);

        return classroomMapper.toCardDto(copy, "teaching", ClassroomMemberRole.OWNER.name(), "0 Students Enrolled");
    }

    @Override
    @Transactional
    public void deleteClassroom(Integer classroomId, Integer actorUserId) {
        if (classroomId == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid delete classroom request.");
        }

        Classroom classroom = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        boolean isTeacherOwner = classroom.getTeacher() != null && classroom.getTeacher().getId().equals(actorUserId);
        if (actorRole != ClassroomMemberRole.OWNER || !isTeacherOwner) {
            throw new SecurityException("Only the class owner can delete this classroom.");
        }

        String className = (classroom.getClassName() != null && !classroom.getClassName().isBlank())
                ? classroom.getClassName().trim()
                : "Classroom";
        String ownerName = userRepository.findById(actorUserId)
                .map(User::getFullName)
                .filter(name -> name != null && !name.isBlank())
                .orElseGet(() -> classroom.getTeacher().getFullName() != null
                        ? classroom.getTeacher().getFullName()
                        : "the classroom owner");

        List<ClassroomMember> activeMembers = classroomMemberRepository.findActiveMembersByClassroomId(classroomId);
        Set<Integer> recipientIds = new LinkedHashSet<>();
        for (ClassroomMember member : activeMembers) {
            if (member == null || member.getUser() == null || member.getUser().getId() == null) {
                continue;
            }
            Integer memberUserId = member.getUser().getId();
            if (memberUserId.equals(actorUserId)) {
                continue;
            }
            if (member.getRole() == ClassroomMemberRole.STUDENT || member.getRole() == ClassroomMemberRole.TEACHER) {
                recipientIds.add(memberUserId);
            }
        }

        String bannerImg = classroom.getBannerImageUrl();
        classroomRepository.deleteClassroom(classroom);

        if (bannerImg != null && bannerImg.startsWith(ClassroomMapper.UPLOADED_PREFIX)) {
            deleteStoredBannerQuietly(bannerImg.substring(ClassroomMapper.UPLOADED_PREFIX.length()));
        }

        if (!recipientIds.isEmpty()) {
            notificationService.notifyUsers(
                    new ArrayList<>(recipientIds),
                    null,
                    null,
                    null,
                    "CLASSROOM_DELETED",
                    "[" + className + "] Classroom deleted",
                    "**" + className + "** was deleted by the classroom owner (**" + ownerName
                            + "**). This classroom is no longer available.",
                    "/dashboard"
            );
        }
    }

    @Override
    @Transactional
    public void deleteArchivedClassroom(Integer classroomId, Integer actorUserId) {
        deleteClassroom(classroomId, actorUserId);
    }

    private String trimToNullMax(String value, int maxLen) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.isEmpty()) return null;
        return trimmed.length() > maxLen ? trimmed.substring(0, maxLen) : trimmed;
    }

    @Override
    @Transactional
    public String resetClassCode(Integer classroomId, Integer actorUserId) {
        if (classroomId == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid classroom or user ID.");
        }

        Classroom classroom = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole role = resolveActiveRole(classroom, actorUserId);
        if (role != ClassroomMemberRole.OWNER && role != ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Only teachers or the class owner can reset the class code.");
        }

        String newCode = generateUniqueClassCode();
        classroom.setClassCode(newCode);
        classroomRepository.saveClassroom(classroom);
        return newCode;
    }

    @Override
    @Transactional
    public ClassroomAppearanceDto updateAppearance(ClassroomAppearanceSaveDto dto, Integer userId) {
        if (dto == null || dto.getClassroomId() == null || userId == null) {
            throw new IllegalArgumentException("Invalid classroom or user ID.");
        }

        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole role = resolveActiveRole(classroom, userId);
        if (role != ClassroomMemberRole.OWNER && role != ClassroomMemberRole.TEACHER) {
            throw new SecurityException("Only instructors can customize the classroom appearance.");
        }

        String nextTheme = classroom.getBannerTheme();
        if (dto.getBannerTheme() != null && !dto.getBannerTheme().isBlank()) {
            if (!classroomMapper.isValidBannerTheme(dto.getBannerTheme())) {
                throw new IllegalArgumentException("Invalid banner theme selected.");
            }
            nextTheme = classroomMapper.normalizeBannerTheme(dto.getBannerTheme());
        }

        String oldImageUrl = classroom.getBannerImageUrl();
        String nextImageUrl = oldImageUrl;
        Path newlyWrittenPath = null;

        try {
            MultipartFile bannerFile = dto.getBannerFile();
            if (bannerFile != null && !bannerFile.isEmpty()) {
                String ext = validateUploadedBannerImage(bannerFile);
                if (!Files.exists(BANNER_UPLOAD_ROOT)) {
                    Files.createDirectories(BANNER_UPLOAD_ROOT);
                }
                String storedName = UUID.randomUUID() + ext;
                Path destination = BANNER_UPLOAD_ROOT.resolve(storedName).normalize();
                if (!destination.startsWith(BANNER_UPLOAD_ROOT)) {
                    throw new SecurityException("Invalid banner upload destination.");
                }
                Files.write(destination, bannerFile.getBytes());
                newlyWrittenPath = destination;
                nextImageUrl = ClassroomMapper.UPLOADED_PREFIX + storedName;
            } else if (dto.isClearImage()) {
                nextImageUrl = null;
            } else if (dto.getPresetImageUrl() != null && !dto.getPresetImageUrl().isBlank()) {
                nextImageUrl = validatePresetBannerUrl(dto.getPresetImageUrl());
            }

            classroomRepository.updateAppearance(dto.getClassroomId(), nextTheme, nextImageUrl);
            classroom.setBannerTheme(nextTheme);
            classroom.setBannerImageUrl(nextImageUrl);

            if (oldImageUrl != null && oldImageUrl.startsWith(ClassroomMapper.UPLOADED_PREFIX)
                    && !oldImageUrl.equals(nextImageUrl)) {
                deleteStoredBannerQuietly(oldImageUrl.substring(ClassroomMapper.UPLOADED_PREFIX.length()));
            }

            return classroomMapper.toAppearanceSuccessDto(classroom);
        } catch (RuntimeException | IOException ex) {
            if (newlyWrittenPath != null) {
                try {
                    Files.deleteIfExists(newlyWrittenPath);
                } catch (IOException ignored) {
                }
            }
            if (ex instanceof RuntimeException runtimeEx) {
                throw runtimeEx;
            }
            throw new IllegalStateException("Failed to save banner image.", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorizedBannerFile getAuthorizedBannerImage(Integer classroomId, Integer userId) {
        if (classroomId == null || userId == null) {
            throw new IllegalArgumentException("Invalid banner request.");
        }

        Classroom classroom = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole role = resolveActiveRole(classroom, userId);
        if (role == null) {
            throw new SecurityException("You do not have access to this classroom.");
        }

        String storedVal = classroom.getBannerImageUrl();
        if (storedVal == null || !storedVal.startsWith(ClassroomMapper.UPLOADED_PREFIX)) {
            throw new IllegalArgumentException("No custom uploaded banner found for this classroom.");
        }

        String storedName = storedVal.substring(ClassroomMapper.UPLOADED_PREFIX.length()).trim();
        if (storedName.isEmpty() || storedName.contains("/") || storedName.contains("\\") || storedName.contains("..")) {
            throw new SecurityException("Invalid banner filename.");
        }

        Path path = BANNER_UPLOAD_ROOT.resolve(storedName).normalize();
        if (!path.startsWith(BANNER_UPLOAD_ROOT) || !Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Banner image file is missing on server.");
        }

        String lower = storedName.toLowerCase(Locale.ROOT);
        String mimeType = "image/jpeg";
        if (lower.endsWith(".png")) {
            mimeType = "image/png";
        } else if (lower.endsWith(".webp")) {
            mimeType = "image/webp";
        }

        return new AuthorizedBannerFile(mimeType, path);
    }

    private String validateUploadedBannerImage(MultipartFile file) {
        if (file.getSize() > MAX_BANNER_BYTES) {
            throw new IllegalArgumentException("Banner image must not exceed 5 MB.");
        }
        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String baseName = Paths.get(rawName).getFileName().toString().trim();
        int dotIdx = baseName.lastIndexOf('.');
        String ext = dotIdx >= 0 ? baseName.substring(dotIdx).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_BANNER_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Only JPG, PNG, and WebP images are allowed.");
        }
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase(Locale.ROOT) : "";
        if (!contentType.isBlank() && !ALLOWED_BANNER_MIMES.contains(contentType)) {
            throw new IllegalArgumentException("Invalid image MIME type. Only JPG, PNG, and WebP are allowed.");
        }
        return ext;
    }

    private String validatePresetBannerUrl(String rawUrl) {
        String trimmed = rawUrl.trim();
        if (!trimmed.startsWith(ClassroomMapper.PRESET_BANNER_PREFIX) || trimmed.contains("..") || trimmed.contains("\\")) {
            throw new IllegalArgumentException("Invalid preset banner selection.");
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        boolean validExt = ALLOWED_PRESET_EXTENSIONS.stream().anyMatch(lower::endsWith);
        if (!validExt) {
            throw new IllegalArgumentException("Unsupported preset banner file type.");
        }
        return trimmed;
    }

    private void deleteStoredBannerQuietly(String storedName) {
        if (storedName == null || storedName.isBlank() || storedName.contains("..")) {
            return;
        }
        try {
            Path p = BANNER_UPLOAD_ROOT.resolve(storedName).normalize();
            if (p.startsWith(BANNER_UPLOAD_ROOT)) {
                Files.deleteIfExists(p);
            }
        } catch (IOException ignored) {
        }
    }

    private ClassroomMemberRole resolveActiveRole(Classroom classroom, Integer userId) {
        Optional<ClassroomMember> membership = classroomMemberRepository.findActiveMembership(classroom.getId(), userId);
        if (membership.isPresent()) {
            return membership.get().getRole();
        }
        if (classroom.getTeacher() != null && classroom.getTeacher().getId().equals(userId)) {
            return ClassroomMemberRole.OWNER;
        }
        return null;
    }

    private String generateUniqueClassCode() {
        for (int attempts = 0; attempts < 50; attempts++) {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            String candidate = sb.toString();
            if (classroomRepository.findByClassCode(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Failed to generate a unique class code after multiple attempts.");
    }
}
