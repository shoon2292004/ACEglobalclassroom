package com.globalclassroom.service;

import com.globalclassroom.dto.AssignmentDetailPageDto;
import com.globalclassroom.dto.ClassworkAttachmentDto;
import com.globalclassroom.dto.AssignmentSaveDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.ClassroomStudentDto;
import com.globalclassroom.dto.ClassworkItemDto;
import com.globalclassroom.dto.ClassworkPageDto;
import com.globalclassroom.dto.FileDownloadDto;
import com.globalclassroom.dto.GradeSubmissionDto;
import com.globalclassroom.dto.MaterialSaveDto;
import com.globalclassroom.dto.RequestReviewDto;
import com.globalclassroom.dto.StudentRequestDto;
import com.globalclassroom.dto.SubmissionAttemptDto;
import com.globalclassroom.dto.SubmissionCreateDto;
import com.globalclassroom.dto.TeacherStudentRecordDto;
import com.globalclassroom.dto.ToReviewItemDto;
import com.globalclassroom.dto.ToReviewPageDto;
import com.globalclassroom.dto.TodoItemDto;
import com.globalclassroom.dto.TodoPageDto;
import com.globalclassroom.entity.Assignment;
import com.globalclassroom.entity.AssignmentStudentRecord;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassworkAttachment;
import com.globalclassroom.entity.AnnouncementAttachmentType;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.GradeChangeHistory;
import com.globalclassroom.entity.GradeStatus;
import com.globalclassroom.entity.Material;
import com.globalclassroom.entity.RecordStatus;
import com.globalclassroom.entity.RequestStatus;
import com.globalclassroom.entity.RequestType;
import com.globalclassroom.entity.Submission;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.mapper.ClassroomMapper;
import com.globalclassroom.mapper.ClassworkMapper;
import com.globalclassroom.repository.AssignmentRepository;
import com.globalclassroom.repository.ClassworkAttachmentRepository;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.MaterialRepository;
import com.globalclassroom.repository.UserPreferenceRepository;
import com.globalclassroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClassworkServiceImpl implements ClassworkService {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Yangon");
    private static final Set<String> BLOCKED_EXTENSIONS = Set.of("exe", "bat", "cmd", "sh", "msi", "ps1", "vbs", "js");
    private static final long MAX_UPLOAD_BYTES = 25L * 1024L * 1024L;

    private final AssignmentRepository assignmentRepository;
    private final ClassworkAttachmentRepository classworkAttachmentRepository;
    private final MaterialRepository materialRepository;
    private final ClassroomRepository classroomRepository;
    private final ClassroomMemberRepository classroomMemberRepository;
    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final NotificationService notificationService;
    private final DashboardService dashboardService;
    private final ClassroomMapper classroomMapper;
    private final ClassworkMapper classworkMapper;

    @Autowired
    public ClassworkServiceImpl(AssignmentRepository assignmentRepository,
                                ClassworkAttachmentRepository classworkAttachmentRepository,
                                MaterialRepository materialRepository,
                                ClassroomRepository classroomRepository,
                                ClassroomMemberRepository classroomMemberRepository,
                                UserRepository userRepository,
                                UserPreferenceRepository userPreferenceRepository,
                                NotificationService notificationService,
                                DashboardService dashboardService,
                                ClassroomMapper classroomMapper,
                                ClassworkMapper classworkMapper) {
        this.assignmentRepository = assignmentRepository;
        this.classworkAttachmentRepository = classworkAttachmentRepository;
        this.materialRepository = materialRepository;
        this.classroomRepository = classroomRepository;
        this.classroomMemberRepository = classroomMemberRepository;
        this.userRepository = userRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.notificationService = notificationService;
        this.dashboardService = dashboardService;
        this.classroomMapper = classroomMapper;
        this.classworkMapper = classworkMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ClassworkPageDto getClassworkPage(Integer classroomId, Integer viewerUserId) {
        Classroom classroom = requireClassroom(classroomId);
        ClassroomMember membership = requireActiveMember(classroomId, viewerUserId);
        ClassroomMemberRole role = membership.getRole();
        boolean teacherOrOwner = isTeacherOrOwnerRole(role);
        boolean student = role == ClassroomMemberRole.STUDENT;

        ZoneId viewerZone = resolveUserZone(viewerUserId);
        List<Assignment> assignments = assignmentRepository.findByClassroomId(classroomId);
        List<Material> materials = materialRepository.findByClassroomId(classroomId);

        Map<Integer, AssignmentStudentRecord> studentRecordMap = new HashMap<>();
        if (student) {
            List<AssignmentStudentRecord> recs = assignmentRepository.findRecordsByClassroomAndStudent(classroomId, viewerUserId);
            for (AssignmentStudentRecord rec : recs) {
                if (rec.getAssignment() != null && rec.getAssignment().getId() != null) {
                    studentRecordMap.put(rec.getAssignment().getId(), rec);
                }
            }
        }

        List<ClassworkTimelineEntry> merged = new ArrayList<>();
        List<ClassworkItemDto> studentWorkItems = new ArrayList<>();
        long pendingRequestTotal = 0;

        List<ClassroomStudentDto> classroomStudents = List.of();
        if (teacherOrOwner) {
            List<ClassroomMember> activeStudents = classroomMemberRepository.findActiveStudentsByClassroomId(classroomId);
            classroomStudents = toStudentDtoList(activeStudents);
        }

        int visibleAssignmentCount = 0;
        for (Assignment a : assignments) {
            AssignmentStudentRecord studentRec = student ? studentRecordMap.get(a.getId()) : null;
            if (student && studentRec == null) {
                continue;
            }
            visibleAssignmentCount++;

            long turnedIn = 0;
            long notSubmitted = 0;
            long pendingReqs = 0;
            List<Integer> assignedIds = new ArrayList<>();

            if (teacherOrOwner) {
                List<AssignmentStudentRecord> recs = assignmentRepository.findRecordsByAssignmentId(a.getId());
                for (AssignmentStudentRecord r : recs) {
                    if (r.getStudent() != null && r.getStudent().getId() != null) {
                        assignedIds.add(r.getStudent().getId());
                    }
                    if (isSubmittedOrGraded(r.getStatus())) {
                        turnedIn++;
                    } else if (r.getStatus() == RecordStatus.NOT_SUBMITTED || r.getStatus() == RecordStatus.MISSING) {
                        notSubmitted++;
                    }
                    if (r.getRequestStatus() == RequestStatus.PENDING) {
                        pendingReqs++;
                    }
                }
                pendingRequestTotal += pendingReqs;
            }

            ClassworkItemDto itemDto = classworkMapper.toAssignmentItemDto(
                    a,
                    studentRec,
                    turnedIn,
                    notSubmitted,
                    pendingReqs,
                    viewerZone
            );
            itemDto.setAssignedStudentIds(assignedIds);
            itemDto.setAssignedStudentIdsCsv(assignedIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            itemDto.setCanManage(canManageAssignment(a, role, viewerUserId));
            itemDto.setAttachments(toClassworkAttachmentDtos(classworkAttachmentRepository.findByAssignmentId(a.getId())));
            merged.add(new ClassworkTimelineEntry(a.getCreatedAtUtc(), a.getId(), itemDto));
            if (student) {
                studentWorkItems.add(itemDto);
            }
        }

        for (Material m : materials) {
            ClassworkItemDto itemDto = classworkMapper.toMaterialItemDto(m, viewerZone);
            itemDto.setAttachments(toClassworkAttachmentDtos(classworkAttachmentRepository.findByMaterialId(m.getId())));
            merged.add(new ClassworkTimelineEntry(m.getCreatedAtUtc(), m.getId(), itemDto));
        }

        merged.sort(Comparator.comparing(ClassworkTimelineEntry::createdAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ClassworkTimelineEntry::entityId, Comparator.nullsLast(Comparator.reverseOrder())));

        List<ClassworkItemDto> orderedItems = new ArrayList<>(merged.size());
        for (ClassworkTimelineEntry entry : merged) {
            orderedItems.add(entry.item());
        }

        ClassworkPageDto page = new ClassworkPageDto();
        page.setClassroom(classroomMapper.toStreamDto(classroom, role));
        page.setItems(orderedItems);
        page.setStudentWorkItems(studentWorkItems);
        page.setAssignmentCount(visibleAssignmentCount);
        page.setMaterialCount(materials.size());
        page.setPendingRequestTotal(pendingRequestTotal);
        page.setTeacherOrOwner(teacherOrOwner);
        page.setStudent(student);
        page.setViewerTimezone(viewerZone.getId());
        page.setClassroomStudents(classroomStudents);
        page.setTeachingClasses(teacherOrOwner ? dashboardService.getTeachingClasses(viewerUserId.longValue()) : List.of());
        return page;
    }

    @Override
    public Integer saveAssignment(AssignmentSaveDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null) {
            throw new IllegalArgumentException("Classroom is required.");
        }
        Classroom classroom = requireClassroom(dto.getClassroomId());
        ClassroomMember actorMember = requireTeacherOrOwner(dto.getClassroomId(), actorUserId);
        User actor = actorMember.getUser();

        String title = dto.getTitle() != null ? dto.getTitle().trim() : "";
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Assignment title is required.");
        }
        if (title.length() > 150) {
            throw new IllegalArgumentException("Assignment title cannot exceed 150 characters.");
        }

        BigDecimal maxScore = parseMaxScore(dto.getMaxScore());
        Integer maxAttempts = dto.getMaxAttempts();
        if (maxAttempts != null && (maxAttempts < 1 || maxAttempts > 20)) {
            throw new IllegalArgumentException("Maximum attempts must be between 1 and 20.");
        }

        Instant now = Instant.now();
        ZoneId teacherZone = resolveUserZone(actorUserId);
        LocalDateTime dueLocal = null;
        Instant dueUtc = null;
        String dueTimezone = null;
        String dateStr = dto.getDueDateLocal() != null ? dto.getDueDateLocal().trim() : "";
        String timeStr = dto.getDueTimeLocal() != null ? dto.getDueTimeLocal().trim() : "";
        if (!dateStr.isEmpty()) {
            LocalDate date;
            try {
                date = LocalDate.parse(dateStr);
                LocalTime time = timeStr.isEmpty() ? LocalTime.of(23, 59) : LocalTime.parse(timeStr);
                dueLocal = LocalDateTime.of(date, time);
                dueUtc = dueLocal.atZone(teacherZone).toInstant();
                dueTimezone = teacherZone.getId();
            } catch (Exception ex) {
                throw new IllegalArgumentException("Please provide a valid due date and time.");
            }
            if (!date.isAfter(LocalDate.now(teacherZone))) {
                throw new IllegalArgumentException("Due date must be tomorrow or later.");
            }
            if (!dueUtc.isAfter(now)) {
                throw new IllegalArgumentException("Due date and time must be in the future.");
            }
        }

        boolean isCreate = dto.getAssignmentId() == null;
        Assignment assignment;
        if (isCreate) {
            assignment = new Assignment();
            assignment.setClassroom(classroom);
            assignment.setCreatedBy(actor);
            assignment.setCreatedAtUtc(now);
        } else {
            assignment = assignmentRepository.findByIdWithClassroom(dto.getAssignmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
            if (!assignment.getClassroom().getId().equals(classroom.getId())) {
                throw new SecurityException("Assignment does not belong to this classroom.");
            }
            requireCanManageAssignment(assignment, actorMember);
        }

        assignment.setTitle(title);
        assignment.setDescription(sanitizeRichHtml(dto.getDescription()));
        assignment.setMaxScore(maxScore);
        assignment.setMaxAttempts(maxAttempts);
        assignment.setAllowLateSubmission(dto.isAllowLateSubmission());
        assignment.setDueLocalDatetime(dueLocal);
        assignment.setDueTimezone(dueTimezone);
        assignment.setDueAtUtc(dueUtc);
        assignment.setUpdatedAtUtc(now);

        Assignment saved = assignmentRepository.save(assignment);
        removeAssignmentAttachments(saved, dto.getAttachmentIdsToRemove());
        saveClassworkAttachments(saved, null, dto.getFiles(), dto.getAttachmentTypes(), dto.getAttachmentUrls(), dto.getAttachmentTitles(), true);

        List<ClassroomMember> activeStudents = classroomMemberRepository.findActiveStudentsByClassroomId(classroom.getId());
        List<ClassroomMember> targetStudents = resolveTargetStudents(activeStudents, dto.isAssignToAll(), dto.getSelectedStudentIds());

        if (isCreate && !dto.isAssignToAll() && dto.getTargetClassroomIds() != null) {
            for (Integer extraClassId : dto.getTargetClassroomIds()) {
                if (extraClassId != null && !extraClassId.equals(classroom.getId())) {
                    throw new IllegalArgumentException("Specific student targeting is only available when assigning to one class.");
                }
            }
        }

        if (isCreate) {
            List<Integer> studentIds = new ArrayList<>(targetStudents.size());
            for (ClassroomMember sm : targetStudents) {
                if (sm.getUser() == null) continue;
                AssignmentStudentRecord rec = buildDefaultRecord(saved, sm.getUser(), now);
                assignmentRepository.saveRecord(rec);
                studentIds.add(sm.getUser().getId());
            }
            notificationService.notifyUsers(
                    studentIds,
                    classroom.getId(),
                    null,
                    saved.getId(),
                    "ASSIGNMENT_CREATED",
                    "[" + classroom.getClassName() + "] New assignment: " + saved.getTitle(),
                    "**" + actor.getFullName() + "** posted a new assignment **" + saved.getTitle()
                            + "** in **" + classroom.getClassName() + "**.",
                    "/assignment/detail?id=" + saved.getId()
            );
        } else {
            Set<Integer> targetStudentIds = new HashSet<>();
            for (ClassroomMember sm : targetStudents) {
                if (sm.getUser() != null && sm.getUser().getId() != null) {
                    targetStudentIds.add(sm.getUser().getId());
                }
            }

            List<AssignmentStudentRecord> existingRecs = assignmentRepository.findRecordsByAssignmentId(saved.getId());
            Set<Integer> existingStudentIds = new HashSet<>();
            for (AssignmentStudentRecord rec : existingRecs) {
                Integer sId = rec.getStudent() != null ? rec.getStudent().getId() : null;
                if (sId != null && !targetStudentIds.contains(sId)) {
                    boolean hasSubmissions = rec.getFinalSubmission() != null
                            || !assignmentRepository.findSubmissionsByAssignmentAndStudent(saved.getId(), sId).isEmpty();
                    if (hasSubmissions || rec.getStatus() == RecordStatus.GRADED || rec.getStatus() == RecordStatus.EXCUSED) {
                        String stuName = rec.getStudent().getFullName() != null ? rec.getStudent().getFullName() : "this student";
                        throw new IllegalStateException("Cannot unassign " + stuName
                                + " because they already have a submission, grade, or excused status on this assignment.");
                    }
                    assignmentRepository.deleteRecord(rec);
                    continue;
                }
                if (sId != null) {
                    existingStudentIds.add(sId);
                }
                // If deadline was extended into the future (or cleared), reopen unsubmitted MISSING records
                if ((dueUtc == null || dueUtc.isAfter(now))
                        && rec.getStatus() == RecordStatus.MISSING
                        && rec.getFinalSubmission() == null) {
                    rec.setStatus(RecordStatus.NOT_SUBMITTED);
                    rec.setMissingMarkedAtUtc(null);
                    rec.setUpdatedAtUtc(now);
                    assignmentRepository.saveRecord(rec);
                }
            }

            List<Integer> newlyAssignedIds = new ArrayList<>();
            for (ClassroomMember sm : targetStudents) {
                if (sm.getUser() == null || sm.getUser().getId() == null) continue;
                Integer sId = sm.getUser().getId();
                if (!existingStudentIds.contains(sId)) {
                    AssignmentStudentRecord rec = buildDefaultRecord(saved, sm.getUser(), now);
                    assignmentRepository.saveRecord(rec);
                    newlyAssignedIds.add(sId);
                }
            }
            if (!newlyAssignedIds.isEmpty()) {
                notificationService.notifyUsers(
                        newlyAssignedIds,
                        classroom.getId(),
                        null,
                        saved.getId(),
                        "ASSIGNMENT_CREATED",
                        "[" + classroom.getClassName() + "] New assignment: " + saved.getTitle(),
                        "**" + actor.getFullName() + "** assigned **" + saved.getTitle()
                                + "** to you in **" + classroom.getClassName() + "**.",
                        "/assignment/detail?id=" + saved.getId()
                );
            }
        }

        // If creating and teacher selected additional classrooms, publish to those too
        if (isCreate && dto.getTargetClassroomIds() != null && !dto.getTargetClassroomIds().isEmpty()) {
            for (Integer extraClassId : dto.getTargetClassroomIds()) {
                if (extraClassId == null || extraClassId.equals(classroom.getId())) {
                    continue;
                }
                Classroom extraClass = requireClassroom(extraClassId);
                ClassroomMember extraActor = requireTeacherOrOwner(extraClassId, actorUserId);

                Assignment copy = new Assignment();
                copy.setClassroom(extraClass);
                copy.setCreatedBy(extraActor.getUser());
                copy.setCreatedAtUtc(now);
                copy.setTitle(title);
                copy.setDescription(assignment.getDescription());
                copy.setMaxScore(maxScore);
                copy.setMaxAttempts(maxAttempts);
                copy.setAllowLateSubmission(dto.isAllowLateSubmission());
                copy.setDueLocalDatetime(dueLocal);
                copy.setDueTimezone(dueTimezone);
                copy.setDueAtUtc(dueUtc);
                copy.setUpdatedAtUtc(now);
                Assignment savedCopy = assignmentRepository.save(copy);
                saveClassworkAttachments(savedCopy, null, dto.getFiles(), dto.getAttachmentTypes(), dto.getAttachmentUrls(), dto.getAttachmentTitles(), true);

                List<ClassroomMember> extraStudents = classroomMemberRepository.findActiveStudentsByClassroomId(extraClassId);
                List<Integer> extraStudentIds = new ArrayList<>(extraStudents.size());
                for (ClassroomMember sm : extraStudents) {
                    if (sm.getUser() == null) continue;
                    assignmentRepository.saveRecord(buildDefaultRecord(savedCopy, sm.getUser(), now));
                    extraStudentIds.add(sm.getUser().getId());
                }
                notificationService.notifyUsers(
                        extraStudentIds,
                        extraClassId,
                        null,
                        savedCopy.getId(),
                        "ASSIGNMENT_CREATED",
                        "[" + extraClass.getClassName() + "] New assignment: " + savedCopy.getTitle(),
                        "**" + actor.getFullName() + "** posted a new assignment **" + savedCopy.getTitle()
                                + "** in **" + extraClass.getClassName() + "**.",
                        "/assignment/detail?id=" + savedCopy.getId()
                );
            }
        }

        return saved.getId();
    }

    @Override
    public Integer deleteAssignment(Integer assignmentId, Integer actorUserId) {
        Assignment assignment = assignmentRepository.findByIdWithClassroom(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
        Integer classroomId = assignment.getClassroom().getId();
        ClassroomMember actorMember = requireTeacherOrOwner(classroomId, actorUserId);
        requireCanManageAssignment(assignment, actorMember);
        assignmentRepository.delete(assignment);
        return classroomId;
    }

    @Override
    public Integer saveMaterial(MaterialSaveDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null) {
            throw new IllegalArgumentException("Classroom is required.");
        }
        Classroom classroom = requireClassroom(dto.getClassroomId());
        ClassroomMember actorMember = requireTeacherOrOwner(dto.getClassroomId(), actorUserId);
        User actor = actorMember.getUser();

        String title = dto.getTitle() != null ? dto.getTitle().trim() : "";
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Material title is required.");
        }
        if (title.length() > 150) {
            throw new IllegalArgumentException("Material title cannot exceed 150 characters.");
        }

        boolean isCreate = dto.getMaterialId() == null;
        Material material;
        if (isCreate) {
            material = new Material();
            material.setClassroom(classroom);
            material.setUploadedBy(actor);
            material.setCreatedAtUtc(Instant.now());
        } else {
            material = materialRepository.findByIdWithClassroom(dto.getMaterialId())
                    .orElseThrow(() -> new IllegalArgumentException("Material not found."));
            if (!material.getClassroom().getId().equals(classroom.getId())) {
                throw new SecurityException("Material does not belong to this classroom.");
            }
        }

        material.setTitle(title);
        material.setDescription(sanitizeRichHtml(dto.getDescription()));

        String url = dto.getExternalUrl() != null ? dto.getExternalUrl().trim() : "";
        boolean hasLink = !url.isEmpty();
        if (hasLink) {
            String lower = url.toLowerCase(Locale.ROOT);
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
                throw new IllegalArgumentException("External link must start with http:// or https://");
            }
        }

        List<MultipartFile> uploadFiles = new ArrayList<>();
        if (dto.getFiles() != null) {
            for (MultipartFile mf : dto.getFiles()) {
                if (mf != null && !mf.isEmpty()) {
                    uploadFiles.add(mf);
                }
            }
        }
        if (uploadFiles.isEmpty() && dto.getFile() != null && !dto.getFile().isEmpty()) {
            uploadFiles.add(dto.getFile());
        }
        if (uploadFiles.size() > 10) {
            throw new IllegalArgumentException("You can attach at most 10 files per material.");
        }

        List<String> fileDiskSegments = new ArrayList<>();
        List<String> fileDisplayNames = new ArrayList<>();
        if (!uploadFiles.isEmpty()) {
            for (MultipartFile mf : uploadFiles) {
                StoredUpload stored = storeUploadedFile(mf, "materials");
                fileDiskSegments.add(stored.diskName());
                fileDisplayNames.add(stored.originalName());
            }
        } else if (!isCreate && material.getFilePath() != null && !"LINK".equalsIgnoreCase(material.getFileType())) {
            // Preserve previously uploaded files when editing without replacing files
            for (String seg : material.getFilePath().split("\\|")) {
                String trimmed = seg != null ? seg.trim() : "";
                if (!trimmed.isEmpty() && !trimmed.startsWith("LINK::") && !trimmed.startsWith("ATTACHMENTS::")) {
                    fileDiskSegments.add(trimmed);
                    fileDisplayNames.add(extractDisplayName(trimmed));
                }
            }
        }

        boolean hasStagedAttachments = dto.getAttachmentTypes() != null && !dto.getAttachmentTypes().isEmpty();
        boolean hasExistingClassworkAttachments = !isCreate
                && !classworkAttachmentRepository.findByMaterialId(material.getId()).isEmpty();
        if (fileDiskSegments.isEmpty() && !hasLink && !hasStagedAttachments && !hasExistingClassworkAttachments) {
            throw new IllegalArgumentException("Please upload at least one file or enter an external link.");
        }

        if (!fileDiskSegments.isEmpty() && hasLink) {
            List<String> allSegments = new ArrayList<>(fileDiskSegments);
            allSegments.add("LINK::" + url);
            material.setFilePath(String.join("|", allSegments));
            material.setFileName(String.join(", ", fileDisplayNames));
            material.setFileType("MIXED");
        } else if (!fileDiskSegments.isEmpty()) {
            material.setFilePath(String.join("|", fileDiskSegments));
            material.setFileName(String.join(", ", fileDisplayNames));
            material.setFileType(fileDiskSegments.size() == 1 ? "FILE" : "FILES");
        } else {
            if (hasLink) {
                material.setFileType("LINK");
                material.setFilePath(url);
                material.setFileName(url);
            } else {
                material.setFileType("ATTACHMENTS");
                material.setFilePath("ATTACHMENTS::");
                material.setFileName("Attached links");
            }
        }

        Material saved = materialRepository.save(material);
        saveClassworkAttachments(null, saved, dto.getFiles(), dto.getAttachmentTypes(), dto.getAttachmentUrls(), dto.getAttachmentTitles(), false);

        if (isCreate) {
            List<ClassroomMember> students = classroomMemberRepository.findActiveStudentsByClassroomId(classroom.getId());
            List<Integer> studentIds = new ArrayList<>(students.size());
            for (ClassroomMember sm : students) {
                if (sm.getUser() != null) {
                    studentIds.add(sm.getUser().getId());
                }
            }
            notificationService.notifyUsers(
                    studentIds,
                    classroom.getId(),
                    null,
                    null,
                    "MATERIAL_CREATED",
                    "[" + classroom.getClassName() + "] New material: " + saved.getTitle(),
                    "**" + actor.getFullName() + "** shared learning material **" + saved.getTitle()
                            + "** in **" + classroom.getClassName() + "**.",
                    "/classroom/classwork?id=" + classroom.getId()
            );
        }

        return saved.getId();
    }

    @Override
    public Integer deleteMaterial(Integer materialId, Integer actorUserId) {
        Material material = materialRepository.findByIdWithClassroom(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Material not found."));
        Integer classroomId = material.getClassroom().getId();
        requireTeacherOrOwner(classroomId, actorUserId);
        materialRepository.delete(material);
        return classroomId;
    }

    @Override
    @Transactional(readOnly = true)
    public FileDownloadDto loadMaterialForDownload(Integer materialId, Integer fileIndex, Integer viewerUserId) {
        Material material = materialRepository.findByIdWithClassroom(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Material not found."));
        requireActiveMember(material.getClassroom().getId(), viewerUserId);
        if ("LINK".equalsIgnoreCase(material.getFileType()) || "ATTACHMENTS".equalsIgnoreCase(material.getFileType()) || material.getFilePath() == null) {
            throw new IllegalArgumentException("This material is an external link.");
        }
        List<String> fileSegments = new ArrayList<>();
        for (String rawSeg : material.getFilePath().split("\\|")) {
            String seg = rawSeg != null ? rawSeg.trim() : "";
            if (!seg.isEmpty() && !seg.startsWith("LINK::")) {
                fileSegments.add(seg);
            }
        }
        int idx = fileIndex != null ? fileIndex : 0;
        if (idx < 0 || idx >= fileSegments.size()) {
            throw new IllegalArgumentException("Requested material file could not be found.");
        }
        String seg = fileSegments.get(idx);
        Path resolved = Paths.get(seg).isAbsolute()
                ? Paths.get(seg)
                : Paths.get(System.getProperty("user.home"), "ace_classroom_uploads", "materials", seg);
        return buildFileDownloadDto(resolved.toString(), extractDisplayName(seg));
    }

    @Override
    @Transactional(readOnly = true)
    public FileDownloadDto loadClassworkAttachment(Integer attachmentId, Integer viewerUserId) {
        ClassworkAttachment attachment = classworkAttachmentRepository.findByIdWithParents(attachmentId)
                .orElseThrow(() -> new IllegalArgumentException("Attachment not found."));
        Integer classroomId = attachment.getAssignment() != null
                ? attachment.getAssignment().getClassroom().getId()
                : attachment.getMaterial().getClassroom().getId();
        ClassroomMember member = requireActiveMember(classroomId, viewerUserId);
        if (attachment.getAssignment() != null && member.getRole() == ClassroomMemberRole.STUDENT) {
            assignmentRepository.findRecordByAssignmentAndStudent(attachment.getAssignment().getId(), viewerUserId)
                    .orElseThrow(() -> new SecurityException("This assignment was not assigned to you."));
        }
        if (attachment.getAttachmentType() != AnnouncementAttachmentType.FILE || attachment.getFilePath() == null) {
            throw new IllegalArgumentException("This attachment is a link, not a file.");
        }
        return buildFileDownloadDto(attachment.getFilePath(), attachment.getOriginalFileName());
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentDetailPageDto getAssignmentDetail(Integer assignmentId, Integer viewerUserId) {
        Assignment assignment = assignmentRepository.findByIdWithClassroom(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
        Classroom classroom = assignment.getClassroom();
        ClassroomMember membership = requireActiveMember(classroom.getId(), viewerUserId);
        ClassroomMemberRole role = membership.getRole();
        boolean teacherOrOwner = isTeacherOrOwnerRole(role);
        boolean student = role == ClassroomMemberRole.STUDENT;

        ZoneId viewerZone = resolveUserZone(viewerUserId);
        Instant now = Instant.now();

        AssignmentDetailPageDto dto = new AssignmentDetailPageDto();
        dto.setClassroom(classroomMapper.toStreamDto(classroom, role));
        dto.setAssignmentId(assignment.getId());
        dto.setTitle(assignment.getTitle());
        dto.setDescription(assignment.getDescription());
        dto.setAttachments(toClassworkAttachmentDtos(classworkAttachmentRepository.findByAssignmentId(assignmentId)));
        dto.setAuthorName(assignment.getCreatedBy() != null ? assignment.getCreatedBy().getFullName() : "Teacher");
        dto.setPostedAtFormatted(classworkMapper.formatInstant(assignment.getCreatedAtUtc(), viewerZone));
        dto.setMaxScore(assignment.getMaxScore());
        dto.setMaxAttempts(assignment.getMaxAttempts());
        dto.setAllowLateSubmission(Boolean.TRUE.equals(assignment.getAllowLateSubmission()));
        dto.setTeacherOrOwner(teacherOrOwner);
        dto.setCanManage(canManageAssignment(assignment, role, viewerUserId));
        dto.setStudent(student);
        dto.setViewerTimezone(viewerZone.getId());

        if (assignment.getDueAtUtc() != null) {
            dto.setHasDueDate(true);
            ZonedDateTime dueZoned = ZonedDateTime.ofInstant(assignment.getDueAtUtc(), viewerZone);
            dto.setDueDateLocal(DateTimeFormatter.ofPattern("yyyy-MM-dd").format(dueZoned));
            dto.setDueTimeLocal(DateTimeFormatter.ofPattern("HH:mm").format(dueZoned));
            dto.setDueFormatted(classworkMapper.formatInstant(assignment.getDueAtUtc(), viewerZone));
            long secondsLeft = Duration.between(now, assignment.getDueAtUtc()).getSeconds();
            dto.setPastDue(secondsLeft <= 0);
            dto.setDueWithin24Hours(secondsLeft > 0 && secondsLeft <= 86400);
            dto.setRemainingCountdownSeconds(Math.max(0L, secondsLeft));
        } else {
            dto.setHasDueDate(false);
            dto.setDueFormatted("No due date");
        }

        if (student) {
            AssignmentStudentRecord rec = assignmentRepository
                    .findRecordByAssignmentAndStudent(assignment.getId(), viewerUserId)
                    .orElseThrow(() -> new SecurityException("This assignment was not assigned to you."));

            List<Submission> rawSubs = assignmentRepository.findSubmissionsByAssignmentAndStudent(assignment.getId(), viewerUserId);
            Integer finalId = rec.getFinalSubmission() != null ? rec.getFinalSubmission().getId() : null;
            List<SubmissionAttemptDto> subDtos = new ArrayList<>(rawSubs.size());
            for (Submission s : rawSubs) {
                subDtos.add(classworkMapper.toSubmissionAttemptDto(s, finalId, assignment.getMaxScore(), viewerZone));
            }

            RecordStatus status = rec.getStatus() != null ? rec.getStatus() : RecordStatus.NOT_SUBMITTED;
            RequestType reqType = rec.getRequestType() != null ? rec.getRequestType() : RequestType.NONE;
            RequestStatus reqStatus = rec.getRequestStatus() != null ? rec.getRequestStatus() : RequestStatus.NONE;

            dto.setRecordId(rec.getId());
            dto.setStudentStatus(status.name());
            dto.setStudentStatusLabel(classworkMapper.resolveStatusLabel(status));
            dto.setLocked(rec.isLocked());
            dto.setRequestType(reqType.name());
            dto.setRequestStatus(reqStatus.name());
            dto.setRequestStatusLabel(classworkMapper.resolveRequestStatusLabel(reqType, reqStatus));
            dto.setRequestReason(rec.getRequestReason());
            dto.setExtensionExpired(reqType == RequestType.LATE_SUBMISSION
                    && reqStatus == RequestStatus.APPROVED
                    && rec.getExtendedDueAtUtc() != null
                    && rec.getExtendedDueAtUtc().isBefore(now)
                    && rec.getFinalSubmission() == null);
            if (rec.getExtendedDueAtUtc() != null) {
                dto.setExtendedDueFormatted(classworkMapper.formatInstant(rec.getExtendedDueAtUtc(), viewerZone));
            }
            dto.setAttemptCount(subDtos.size());
            dto.setStudentSubmissions(subDtos);
            if (rec.getFinalSubmission() != null) {
                dto.setLatestStudentSubmission(
                        classworkMapper.toSubmissionAttemptDto(rec.getFinalSubmission(), finalId, assignment.getMaxScore(), viewerZone));
            }

            applyStudentEligibility(dto, assignment, rec, subDtos.size());
        }

        if (teacherOrOwner) {
            List<ClassroomMember> activeStudents = classroomMemberRepository.findActiveStudentsByClassroomId(classroom.getId());
            List<AssignmentStudentRecord> existingRecords = assignmentRepository.findRecordsByAssignmentId(assignment.getId());

            dto.setClassroomStudents(toStudentDtoList(activeStudents));
            List<Integer> assignedIds = new ArrayList<>(existingRecords.size());
            for (AssignmentStudentRecord r : existingRecords) {
                if (r.getStudent() != null && r.getStudent().getId() != null) {
                    assignedIds.add(r.getStudent().getId());
                }
            }
            dto.setAssignedStudentIds(assignedIds);
            dto.setAssignedStudentIdsCsv(assignedIds.stream().map(String::valueOf).collect(Collectors.joining(",")));

            List<TeacherStudentRecordDto> roster = new ArrayList<>(existingRecords.size());
            long turnedIn = 0;
            long notSubmitted = 0;
            long missing = 0;
            long excused = 0;
            long graded = 0;
            long pendingReqs = 0;

            for (AssignmentStudentRecord rec : existingRecords) {
                RecordStatus st = rec.getStatus() != null ? rec.getStatus() : RecordStatus.NOT_SUBMITTED;
                if (st == RecordStatus.TURNED_IN || st == RecordStatus.TURNED_IN_LATE || st == RecordStatus.SUBMITTED) {
                    turnedIn++;
                } else if (st == RecordStatus.NOT_SUBMITTED) {
                    notSubmitted++;
                } else if (st == RecordStatus.MISSING) {
                    missing++;
                } else if (st == RecordStatus.EXCUSED) {
                    excused++;
                } else if (st == RecordStatus.GRADED) {
                    graded++;
                }
                if (rec.getRequestStatus() == RequestStatus.PENDING) {
                    pendingReqs++;
                }

                Integer sId = rec.getStudent().getId();
                List<Submission> rawSubs = assignmentRepository.findSubmissionsByAssignmentAndStudent(assignment.getId(), sId);
                Integer finalId = rec.getFinalSubmission() != null ? rec.getFinalSubmission().getId() : null;
                List<SubmissionAttemptDto> subDtos = new ArrayList<>(rawSubs.size());
                for (Submission s : rawSubs) {
                    subDtos.add(classworkMapper.toSubmissionAttemptDto(s, finalId, assignment.getMaxScore(), viewerZone));
                }
                TeacherStudentRecordDto teacherRecord = classworkMapper.toTeacherStudentRecordDto(rec, subDtos, assignment.getMaxScore(), viewerZone);
                teacherRecord.setExtensionExpired(rec.getRequestType() == RequestType.LATE_SUBMISSION
                        && rec.getRequestStatus() == RequestStatus.APPROVED
                        && rec.getExtendedDueAtUtc() != null
                        && rec.getExtendedDueAtUtc().isBefore(Instant.now())
                        && rec.getFinalSubmission() == null
                        && (rec.getStatus() == RecordStatus.NOT_SUBMITTED || rec.getStatus() == RecordStatus.MISSING));
                roster.add(teacherRecord);
            }

            dto.setTurnedInCount(turnedIn);
            dto.setNotSubmittedCount(notSubmitted);
            dto.setMissingCount(missing);
            dto.setExcusedCount(excused);
            dto.setGradedCount(graded);
            dto.setPendingRequestCount(pendingReqs);
            dto.setRosterRecords(roster);
        }

        return dto;
    }

    @Override
    public void submitWork(SubmissionCreateDto dto, Integer studentUserId) {
        if (dto == null || dto.getAssignmentId() == null) {
            throw new IllegalArgumentException("Assignment is required.");
        }
        Assignment assignment = assignmentRepository.findByIdWithClassroom(dto.getAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
        Classroom classroom = assignment.getClassroom();
        ClassroomMember member = requireActiveMember(classroom.getId(), studentUserId);
        if (member.getRole() != ClassroomMemberRole.STUDENT) {
            throw new SecurityException("Only students can submit work.");
        }

        Instant now = Instant.now();
        AssignmentStudentRecord rec = assignmentRepository
                .findRecordByAssignmentAndStudentForUpdate(assignment.getId(), studentUserId)
                .orElseThrow(() -> new SecurityException("This assignment was not assigned to you."));

        if (rec.getStatus() == RecordStatus.EXCUSED) {
            throw new IllegalStateException("This assignment has been excused and cannot accept submissions.");
        }
        if (rec.isLocked() || rec.getStatus() == RecordStatus.GRADED) {
            throw new IllegalStateException("Submissions are locked because grading has started.");
        }
        if (isCurrentlyTurnedIn(rec.getStatus())) {
            throw new IllegalStateException("Work is already turned in. Unsubmit first to upload a new attempt.");
        }

        int existingAttempts = assignmentRepository.findMaxAttemptNo(assignment.getId(), studentUserId);
        if (assignment.getMaxAttempts() != null && existingAttempts >= assignment.getMaxAttempts()) {
            throw new IllegalStateException("You have reached the maximum allowed attempts (" + assignment.getMaxAttempts() + ").");
        }

        boolean pastDue = assignment.getDueAtUtc() != null && now.isAfter(assignment.getDueAtUtc());
        boolean lateApproved = rec.getRequestType() == RequestType.LATE_SUBMISSION
                && rec.getRequestStatus() == RequestStatus.APPROVED
                && (rec.getExtendedDueAtUtc() == null || rec.getExtendedDueAtUtc().isAfter(now));
        if (pastDue && !Boolean.TRUE.equals(assignment.getAllowLateSubmission()) && !lateApproved) {
            throw new IllegalStateException("The deadline for this assignment has passed.");
        }

        String text = dto.getSubmissionText() != null ? dto.getSubmissionText().trim() : "";
        List<MultipartFile> uploadFiles = new ArrayList<>();
        if (dto.getFiles() != null) {
            for (MultipartFile mf : dto.getFiles()) {
                if (mf != null && !mf.isEmpty()) {
                    uploadFiles.add(mf);
                }
            }
        }
        if (uploadFiles.isEmpty() && dto.getFile() != null && !dto.getFile().isEmpty()) {
            uploadFiles.add(dto.getFile());
        }
        if (uploadFiles.size() > 10) {
            throw new IllegalArgumentException("You can attach a maximum of 10 files per submission.");
        }
        if (text.isEmpty() && uploadFiles.isEmpty()) {
            throw new IllegalArgumentException("Please attach at least one file or enter a response before turning in.");
        }

        String savedPath = null;
        if (!uploadFiles.isEmpty()) {
            List<String> storedNames = new ArrayList<>(uploadFiles.size());
            for (MultipartFile mf : uploadFiles) {
                StoredUpload stored = storeUploadedFile(mf, "submissions");
                storedNames.add(stored.diskName());
            }
            savedPath = String.join("|", storedNames);
        }

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(member.getUser());
        submission.setAttemptNo(existingAttempts + 1);
        submission.setFilePath(savedPath);
        submission.setSubmissionText(text.isEmpty() ? null : text);
        submission.setSubmittedAtUtc(now);
        submission.setGradeStatus(GradeStatus.PENDING);
        Submission savedSub = assignmentRepository.saveSubmission(submission);

        rec.setFinalSubmission(savedSub);
        rec.setStatus(pastDue ? RecordStatus.TURNED_IN_LATE : RecordStatus.TURNED_IN);
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);

        notifyTeachers(
                classroom.getId(),
                assignment.getId(),
                "ASSIGNMENT_SUBMITTED",
                "[" + classroom.getClassName() + "] Submission received: " + assignment.getTitle(),
                "**" + member.getUser().getFullName() + "** turned in **" + assignment.getTitle()
                        + "**" + (pastDue ? " (late)" : "") + " in **" + classroom.getClassName() + "**."
        );
    }

    @Override
    public void unsubmitWork(Integer assignmentId, Integer studentUserId) {
        Assignment assignment = assignmentRepository.findByIdWithClassroom(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
        ClassroomMember member = requireActiveMember(assignment.getClassroom().getId(), studentUserId);
        if (member.getRole() != ClassroomMemberRole.STUDENT) {
            throw new SecurityException("Only students can unsubmit work.");
        }

        AssignmentStudentRecord rec = assignmentRepository
                .findRecordByAssignmentAndStudentForUpdate(assignmentId, studentUserId)
                .orElseThrow(() -> new SecurityException("This assignment was not assigned to you."));

        if (rec.isLocked() || rec.getStatus() == RecordStatus.GRADED) {
            throw new IllegalStateException("Work cannot be unsubmitted because grading has started.");
        }
        if (rec.getStatus() == RecordStatus.EXCUSED) {
            throw new IllegalStateException("Excused assignments cannot be modified.");
        }
        if (!isCurrentlyTurnedIn(rec.getStatus())) {
            throw new IllegalStateException("This assignment is not currently turned in.");
        }

        Instant now = Instant.now();
        boolean pastDue = assignment.getDueAtUtc() != null && now.isAfter(assignment.getDueAtUtc());
        rec.setFinalSubmission(null);
        rec.setStatus(pastDue ? RecordStatus.MISSING : RecordStatus.NOT_SUBMITTED);
        if (pastDue && rec.getMissingMarkedAtUtc() == null) {
            rec.setMissingMarkedAtUtc(now);
        }
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);
    }

    @Override
    public void submitStudentRequest(StudentRequestDto dto, Integer studentUserId) {
        if (dto == null || dto.getAssignmentId() == null) {
            throw new IllegalArgumentException("Assignment is required.");
        }
        Assignment assignment = assignmentRepository.findByIdWithClassroom(dto.getAssignmentId())
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found."));
        Classroom classroom = assignment.getClassroom();
        ClassroomMember member = requireActiveMember(classroom.getId(), studentUserId);
        if (member.getRole() != ClassroomMemberRole.STUDENT) {
            throw new SecurityException("Only students can submit extension or excuse requests.");
        }

        RequestType reqType;
        try {
            reqType = RequestType.valueOf(dto.getRequestType().trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid request type.");
        }
        if (reqType == RequestType.NONE) {
            throw new IllegalArgumentException("Please choose Late Submission or Excuse.");
        }

        String reason = dto.getReason() != null ? dto.getReason().trim() : "";
        if (reason.isEmpty()) {
            throw new IllegalArgumentException("Please provide a reason for your request.");
        }
        if (reason.length() > 1000) {
            throw new IllegalArgumentException("Request reason cannot exceed 1000 characters.");
        }

        Instant now = Instant.now();
        AssignmentStudentRecord rec = assignmentRepository
                .findRecordByAssignmentAndStudentForUpdate(assignment.getId(), studentUserId)
                .orElseThrow(() -> new SecurityException("This assignment was not assigned to you."));

        if (rec.isLocked() || rec.getStatus() == RecordStatus.GRADED || rec.getStatus() == RecordStatus.EXCUSED) {
            throw new IllegalStateException("Requests are closed for this assignment.");
        }
        if (rec.getRequestStatus() == RequestStatus.PENDING) {
            throw new IllegalStateException("You already have a pending request awaiting review.");
        }

        rec.setRequestType(reqType);
        rec.setRequestStatus(RequestStatus.PENDING);
        rec.setRequestReason(reason);
        rec.setExtendedDueAtUtc(null);
        rec.setRequestReviewedAtUtc(null);
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);

        String typeLabel = reqType == RequestType.EXCUSE ? "excuse request" : "late submission request";
        notifyTeachers(
                classroom.getId(),
                assignment.getId(),
                "EXTENSION_REQUESTED",
                "[" + classroom.getClassName() + "] Student request: " + assignment.getTitle(),
                "**" + member.getUser().getFullName() + "** submitted a **" + typeLabel
                        + "** for **" + assignment.getTitle() + "** in **" + classroom.getClassName() + "**."
        );
    }

    @Override
    public Integer reviewStudentRequest(RequestReviewDto dto, Integer teacherUserId) {
        if (dto == null || dto.getRecordId() == null) {
            throw new IllegalArgumentException("Student record is required.");
        }
        AssignmentStudentRecord rec = assignmentRepository.findRecordByIdForUpdate(dto.getRecordId())
                .orElseThrow(() -> new IllegalArgumentException("Student record not found."));
        Assignment assignment = rec.getAssignment();
        Classroom classroom = assignment.getClassroom();
        ClassroomMember teacherMember = requireTeacherOrOwner(classroom.getId(), teacherUserId);
        requireCanManageAssignment(assignment, teacherMember);

        if (rec.getRequestStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be reviewed.");
        }

        String decision = dto.getDecision() != null ? dto.getDecision().trim().toUpperCase(Locale.ROOT) : "";
        boolean approve = "APPROVE".equals(decision) || "APPROVED".equals(decision);
        boolean reject = "REJECT".equals(decision) || "REJECTED".equals(decision);
        if (!approve && !reject) {
            throw new IllegalArgumentException("Decision must be APPROVE or REJECT.");
        }

        Instant now = Instant.now();
        rec.setRequestReviewedAtUtc(now);
        rec.setUpdatedAtUtc(now);

        if (approve) {
            rec.setRequestStatus(RequestStatus.APPROVED);
            if (rec.getRequestType() == RequestType.EXCUSE) {
                rec.setStatus(RecordStatus.EXCUSED);
                rec.setFinalSubmission(null);
                rec.setLocked(true);
                if (rec.getLockedAtUtc() == null) {
                    rec.setLockedAtUtc(now);
                }
                rec.setExtendedDueAtUtc(null);
            } else if (rec.getRequestType() == RequestType.LATE_SUBMISSION) {
                String extDate = dto.getExtendedDueDateLocal() != null ? dto.getExtendedDueDateLocal().trim() : "";
                String extTime = dto.getExtendedDueTimeLocal() != null ? dto.getExtendedDueTimeLocal().trim() : "";
                if (!extDate.isEmpty()) {
                    Instant extUtc;
                    try {
                        LocalDate date = LocalDate.parse(extDate);
                        LocalTime time = extTime.isEmpty() ? LocalTime.of(23, 59) : LocalTime.parse(extTime);
                        ZoneId teacherZone = resolveUserZone(teacherUserId);
                        extUtc = LocalDateTime.of(date, time).atZone(teacherZone).toInstant();
                    } catch (Exception ex) {
                        throw new IllegalArgumentException("Please provide a valid extended due date and time.");
                    }
                    if (extUtc.isBefore(now.plus(Duration.ofMinutes(59)))) {
                        throw new IllegalArgumentException("Extended deadline must be at least 1 hour from now.");
                    }
                    rec.setExtendedDueAtUtc(extUtc);
                } else if (rec.getExtendedDueAtUtc() == null || rec.getExtendedDueAtUtc().isBefore(now.plus(Duration.ofMinutes(59)))) {
                    rec.setExtendedDueAtUtc(now.plus(Duration.ofHours(2)));
                }
            }
        } else {
            rec.setRequestStatus(RequestStatus.REJECTED);
            rec.setExtendedDueAtUtc(null);
        }

        assignmentRepository.saveRecord(rec);

        String typeWord = rec.getRequestType() == RequestType.EXCUSE ? "excuse request" : "late submission request";
        String outcomeWord = approve ? "approved" : "rejected";
        String extraInfo = "";
        if (approve && rec.getRequestType() == RequestType.LATE_SUBMISSION && rec.getExtendedDueAtUtc() != null) {
            ZoneId studentZone = resolveUserZone(rec.getStudent().getId());
            extraInfo = " Extended deadline: **" + classworkMapper.formatInstant(rec.getExtendedDueAtUtc(), studentZone) + "**.";
        }
        notificationService.upsertAssignmentNotification(
                rec.getStudent().getId(),
                classroom.getId(),
                assignment.getId(),
                "REQUEST_REVIEWED",
                "[" + classroom.getClassName() + "] Request " + outcomeWord + ": " + assignment.getTitle(),
                "**" + teacherMember.getUser().getFullName() + "** " + outcomeWord + " your "
                        + typeWord + " for **" + assignment.getTitle() + "**." + extraInfo
        );

        return assignment.getId();
    }

    @Override
    public Integer toggleRecordLock(Integer recordId, boolean lock, Integer teacherUserId) {
        AssignmentStudentRecord rec = assignmentRepository.findRecordByIdForUpdate(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Student record not found."));
        Assignment assignment = rec.getAssignment();
        ClassroomMember teacherMember = requireTeacherOrOwner(assignment.getClassroom().getId(), teacherUserId);
        requireCanManageAssignment(assignment, teacherMember);

        Instant now = Instant.now();
        rec.setLocked(lock);
        rec.setLockedAtUtc(lock ? now : null);
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);
        return assignment.getId();
    }

    @Override
    public Integer gradeSubmission(GradeSubmissionDto dto, Integer teacherUserId) {
        if (dto == null || dto.getRecordId() == null) {
            throw new IllegalArgumentException("Student record is required.");
        }
        AssignmentStudentRecord rec = assignmentRepository.findRecordByIdForUpdate(dto.getRecordId())
                .orElseThrow(() -> new IllegalArgumentException("Student record not found."));
        Assignment assignment = rec.getAssignment();
        Classroom classroom = assignment.getClassroom();
        ClassroomMember teacherMember = requireTeacherOrOwner(classroom.getId(), teacherUserId);
        requireCanManageAssignment(assignment, teacherMember);

        if (rec.getStatus() == RecordStatus.EXCUSED) {
            throw new IllegalStateException("Excused assignments cannot be graded.");
        }

        String rawPoints = dto.getPointsEarned() != null ? dto.getPointsEarned().trim() : "";
        if (rawPoints.isEmpty()) {
            throw new IllegalArgumentException("Please enter points earned before saving the grade.");
        }
        BigDecimal points;
        try {
            points = new BigDecimal(rawPoints);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Points must be a valid number.");
        }
        if (points.compareTo(BigDecimal.ZERO) < 0 || points.compareTo(assignment.getMaxScore()) > 0) {
            throw new IllegalArgumentException("Points must be between 0 and " + assignment.getMaxScore() + ".");
        }

        Instant now = Instant.now();
        String feedback = dto.getGradeFeedback() != null ? dto.getGradeFeedback().trim() : null;
        if (feedback != null && feedback.isEmpty()) {
            feedback = null;
        }

        RecordStatus oldStatus = rec.getStatus();
        Submission targetSub = rec.getFinalSubmission();
        BigDecimal oldPoints = null;
        if (targetSub == null) {
            int nextAttempt = assignmentRepository.findMaxAttemptNo(assignment.getId(), rec.getStudent().getId()) + 1;
            targetSub = new Submission();
            targetSub.setAssignment(assignment);
            targetSub.setStudent(rec.getStudent());
            targetSub.setAttemptNo(nextAttempt);
            targetSub.setSubmittedAtUtc(now);
        } else {
            oldPoints = targetSub.getPointsEarned();
        }
        targetSub.setPointsEarned(points);
        targetSub.setGradeFeedback(feedback);
        targetSub.setGradeStatus(GradeStatus.GRADED);
        targetSub.setGradedBy(teacherMember.getUser());
        targetSub.setGradedAtUtc(now);
        Submission savedSub = assignmentRepository.saveSubmission(targetSub);

        GradeChangeHistory history = new GradeChangeHistory();
        history.setSubmission(savedSub);
        history.setAssignmentRecord(rec);
        history.setOldPoints(oldPoints);
        history.setNewPoints(points);
        history.setOldStatus(oldStatus != null ? oldStatus.name() : RecordStatus.NOT_SUBMITTED.name());
        history.setNewStatus(RecordStatus.GRADED.name());
        history.setChangedBy(teacherMember.getUser());
        history.setReason(feedback);
        history.setChangedAtUtc(now);
        assignmentRepository.saveGradeHistory(history);

        boolean isUpdate = rec.getStatus() == RecordStatus.GRADED;
        rec.setFinalSubmission(savedSub);
        rec.setStatus(RecordStatus.GRADED);
        rec.setLocked(true);
        if (rec.getLockedAtUtc() == null) {
            rec.setLockedAtUtc(now);
        }
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);

        String notifTitle = "[" + classroom.getClassName() + "] "
                + (isUpdate ? "Grade updated: " : "Assignment graded: ") + assignment.getTitle();
        notificationService.upsertAssignmentNotification(
                rec.getStudent().getId(),
                classroom.getId(),
                assignment.getId(),
                "GRADE_UPDATED",
                notifTitle,
                "**" + teacherMember.getUser().getFullName() + "** "
                        + (isUpdate ? "updated your grade on **" : "graded **")
                        + assignment.getTitle() + "** ("
                        + classworkMapper.formatScore(points, assignment.getMaxScore()) + ")."
        );

        return assignment.getId();
    }

    @Override
    public Integer markStudentExcused(Integer recordId, Integer teacherUserId) {
        if (recordId == null) {
            throw new IllegalArgumentException("Student record is required.");
        }
        AssignmentStudentRecord rec = assignmentRepository.findRecordByIdForUpdate(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Student record not found."));
        Assignment assignment = rec.getAssignment();
        Classroom classroom = assignment.getClassroom();
        ClassroomMember teacherMember = requireTeacherOrOwner(classroom.getId(), teacherUserId);
        requireCanManageAssignment(assignment, teacherMember);

        Instant now = Instant.now();
        RecordStatus oldStatus = rec.getStatus();
        BigDecimal oldPoints = rec.getFinalSubmission() != null ? rec.getFinalSubmission().getPointsEarned() : null;
        rec.setStatus(RecordStatus.EXCUSED);
        rec.setLocked(true);
        if (rec.getLockedAtUtc() == null) {
            rec.setLockedAtUtc(now);
        }
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);

        GradeChangeHistory history = new GradeChangeHistory();
        history.setSubmission(rec.getFinalSubmission());
        history.setAssignmentRecord(rec);
        history.setOldPoints(oldPoints);
        history.setNewPoints(BigDecimal.ZERO);
        history.setOldStatus(oldStatus != null ? oldStatus.name() : RecordStatus.NOT_SUBMITTED.name());
        history.setNewStatus(RecordStatus.EXCUSED.name());
        history.setChangedBy(teacherMember.getUser());
        history.setReason("Marked as excused");
        history.setChangedAtUtc(now);
        assignmentRepository.saveGradeHistory(history);

        notificationService.upsertAssignmentNotification(
                rec.getStudent().getId(),
                classroom.getId(),
                assignment.getId(),
                "GRADE_UPDATED",
                "[" + classroom.getClassName() + "] Assignment excused: " + assignment.getTitle(),
                "**" + teacherMember.getUser().getFullName() + "** marked **"
                        + assignment.getTitle() + "** as **Excused** (excluded from your grade)."
        );

        return assignment.getId();
    }

    @Override
    public Integer removeStudentExcuse(Integer recordId, Integer teacherUserId) {
        if (recordId == null) {
            throw new IllegalArgumentException("Student record is required.");
        }
        AssignmentStudentRecord rec = assignmentRepository.findRecordByIdForUpdate(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Student record not found."));
        Assignment assignment = rec.getAssignment();
        Classroom classroom = assignment.getClassroom();
        ClassroomMember actorMember = requireTeacherOrOwner(classroom.getId(), teacherUserId);
        requireCanManageAssignment(assignment, actorMember);

        if (rec.getStatus() != RecordStatus.EXCUSED) {
            throw new IllegalStateException("This student is not currently excused for the assignment.");
        }

        Instant now = Instant.now();
        RecordStatus newStatus = rec.getFinalSubmission() != null
                ? RecordStatus.TURNED_IN
                : RecordStatus.NOT_SUBMITTED;
        BigDecimal points = rec.getFinalSubmission() != null && rec.getFinalSubmission().getPointsEarned() != null
                ? rec.getFinalSubmission().getPointsEarned()
                : BigDecimal.ZERO;

        rec.setStatus(newStatus);
        rec.setLocked(false);
        rec.setLockedAtUtc(null);
        rec.setUpdatedAtUtc(now);
        assignmentRepository.saveRecord(rec);

        GradeChangeHistory history = new GradeChangeHistory();
        history.setSubmission(rec.getFinalSubmission());
        history.setAssignmentRecord(rec);
        history.setOldPoints(rec.getFinalSubmission() != null
                ? rec.getFinalSubmission().getPointsEarned()
                : BigDecimal.ZERO);
        history.setNewPoints(points);
        history.setOldStatus(RecordStatus.EXCUSED.name());
        history.setNewStatus(newStatus.name());
        history.setChangedBy(actorMember.getUser());
        history.setReason("Removed excused status");
        history.setChangedAtUtc(now);
        assignmentRepository.saveGradeHistory(history);

        notificationService.upsertAssignmentNotification(
                rec.getStudent().getId(),
                classroom.getId(),
                assignment.getId(),
                "GRADE_UPDATED",
                "[" + classroom.getClassName() + "] Excused status removed: " + assignment.getTitle(),
                "**" + actorMember.getUser().getFullName() + "** removed the excused status for **"
                        + assignment.getTitle() + "**. Your assignment is now **"
                        + (newStatus == RecordStatus.TURNED_IN ? "Turned In" : "Not Submitted") + "**."
        );

        return assignment.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public FileDownloadDto loadSubmissionForDownload(Integer submissionId, Integer fileIndex, Integer viewerUserId) {
        Submission submission = assignmentRepository.findSubmissionByIdWithAssignment(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
        Integer classroomId = submission.getAssignment().getClassroom().getId();
        ClassroomMember member = requireActiveMember(classroomId, viewerUserId);
        boolean isOwnerOrTeacher = isTeacherOrOwnerRole(member.getRole());
        boolean isOwnSubmission = submission.getStudent() != null && submission.getStudent().getId().equals(viewerUserId);

        if (!isOwnerOrTeacher && !isOwnSubmission) {
            throw new SecurityException("You are not authorized to download this submission.");
        }
        if (submission.getFilePath() == null || submission.getFilePath().isBlank()) {
            throw new IllegalArgumentException("This submission does not contain an uploaded file.");
        }
        String[] segments = submission.getFilePath().split("\\|");
        int idx = fileIndex != null ? fileIndex : 0;
        if (idx < 0 || idx >= segments.length || segments[idx].isBlank()) {
            throw new IllegalArgumentException("Requested attachment could not be found.");
        }
        String seg = segments[idx].trim();
        Path resolved = Paths.get(seg).isAbsolute()
                ? Paths.get(seg)
                : Paths.get(System.getProperty("user.home"), "ace_classroom_uploads", "submissions", seg);
        return buildFileDownloadDto(resolved.toString(), extractDisplayName(seg));
    }

    @Override
    @Transactional(readOnly = true)
    public ToReviewPageDto getToReviewPage(Integer viewerUserId, Integer filterClassroomId) {
        List<ClassroomCardDto> teachingClasses = dashboardService.getTeachingClasses(viewerUserId.longValue());
        List<Integer> classroomIds = new ArrayList<>();
        for (ClassroomCardDto card : teachingClasses) {
            if (card.getId() == null) continue;
            if (filterClassroomId == null || filterClassroomId.equals(card.getId().intValue())) {
                classroomIds.add(card.getId().intValue());
            }
        }

        ZoneId zone = resolveUserZone(viewerUserId);
        List<Assignment> assignments = assignmentRepository.findByClassroomIds(classroomIds);
        List<Integer> assignmentIds = assignments.stream().map(Assignment::getId).toList();
        List<AssignmentStudentRecord> allRecords = assignmentRepository.findRecordsByAssignmentIds(assignmentIds);

        Map<Integer, List<AssignmentStudentRecord>> recordsByAssign = new HashMap<>();
        for (AssignmentStudentRecord r : allRecords) {
            recordsByAssign.computeIfAbsent(r.getAssignment().getId(), k -> new ArrayList<>()).add(r);
        }

        List<ToReviewItemDto> toReview = new ArrayList<>();
        List<ToReviewItemDto> reviewed = new ArrayList<>();

        for (Assignment a : assignments) {
            List<AssignmentStudentRecord> recs = recordsByAssign.getOrDefault(a.getId(), List.of());
            long turnedIn = 0;
            long notSubmitted = 0;
            long graded = 0;
            long pendingReqs = 0;
            for (AssignmentStudentRecord r : recs) {
                RecordStatus st = r.getStatus() != null ? r.getStatus() : RecordStatus.NOT_SUBMITTED;
                if (st == RecordStatus.TURNED_IN || st == RecordStatus.TURNED_IN_LATE || st == RecordStatus.SUBMITTED) {
                    turnedIn++;
                } else if (st == RecordStatus.NOT_SUBMITTED || st == RecordStatus.MISSING) {
                    notSubmitted++;
                } else if (st == RecordStatus.GRADED) {
                    graded++;
                }
                if (r.getRequestStatus() == RequestStatus.PENDING) {
                    pendingReqs++;
                }
            }

            boolean isReviewed = !recs.isEmpty() && turnedIn == 0 && pendingReqs == 0 && (graded > 0 || notSubmitted == 0);
            ToReviewItemDto item = new ToReviewItemDto();
            item.setAssignmentId(a.getId());
            item.setClassroomId(a.getClassroom().getId());
            item.setClassName(a.getClassroom().getClassName());
            item.setTitle(a.getTitle());
            item.setDueFormatted(a.getDueAtUtc() != null ? "Due " + classworkMapper.formatInstant(a.getDueAtUtc(), zone) : "No due date");
            item.setTurnedInCount(turnedIn);
            item.setNotSubmittedCount(notSubmitted);
            item.setGradedCount(graded);
            item.setPendingRequestCount(pendingReqs);
            item.setFullyReviewed(isReviewed);
            item.setDetailUrl("/assignment/detail?id=" + a.getId());

            if (isReviewed) {
                reviewed.add(item);
            } else {
                toReview.add(item);
            }
        }

        ToReviewPageDto page = new ToReviewPageDto();
        page.setToReviewItems(toReview);
        page.setReviewedItems(reviewed);
        page.setTeachingClasses(teachingClasses);
        page.setSelectedClassroomId(filterClassroomId);
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public TodoPageDto getTodoPage(Integer viewerUserId, Integer filterClassroomId) {
        List<ClassroomCardDto> enrolledClasses = dashboardService.getEnrolledClasses(viewerUserId.longValue());
        List<Integer> classroomIds = new ArrayList<>();
        for (ClassroomCardDto card : enrolledClasses) {
            if (card.getId() == null) continue;
            if (filterClassroomId == null || filterClassroomId.equals(card.getId().intValue())) {
                classroomIds.add(card.getId().intValue());
            }
        }

        ZoneId zone = resolveUserZone(viewerUserId);
        LocalDate today = LocalDate.now(zone);
        LocalDate endOfThisWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        LocalDate endOfNextWeek = endOfThisWeek.plusWeeks(1);

        List<AssignmentStudentRecord> records = assignmentRepository.findRecordsByClassroomIdsAndStudent(classroomIds, viewerUserId);
        List<TodoItemDto> assigned = new ArrayList<>();
        List<TodoItemDto> missing = new ArrayList<>();
        List<TodoItemDto> done = new ArrayList<>();

        for (AssignmentStudentRecord rec : records) {
            Assignment a = rec.getAssignment();
            RecordStatus st = rec.getStatus() != null ? rec.getStatus() : RecordStatus.NOT_SUBMITTED;

            TodoItemDto item = new TodoItemDto();
            item.setAssignmentId(a.getId());
            item.setClassroomId(a.getClassroom().getId());
            item.setClassName(a.getClassroom().getClassName());
            item.setTitle(a.getTitle());
            item.setStatus(st.name());
            item.setStatusLabel(classworkMapper.resolveStatusLabel(st));
            item.setDetailUrl("/assignment/detail?id=" + a.getId());

            if (a.getDueAtUtc() != null) {
                ZonedDateTime dueZoned = ZonedDateTime.ofInstant(a.getDueAtUtc(), zone);
                LocalDate dueDate = dueZoned.toLocalDate();
                item.setDueFormatted("Due " + classworkMapper.formatInstant(a.getDueAtUtc(), zone));
                if (!dueDate.isAfter(endOfThisWeek)) {
                    item.setDueBucket("THIS_WEEK");
                } else if (!dueDate.isAfter(endOfNextWeek)) {
                    item.setDueBucket("NEXT_WEEK");
                } else {
                    item.setDueBucket("LATER");
                }
            } else {
                item.setDueFormatted("No due date");
                item.setDueBucket("NO_DUE_DATE");
            }

            if (rec.getFinalSubmission() != null && rec.getFinalSubmission().getPointsEarned() != null) {
                item.setScoreText(classworkMapper.formatScore(rec.getFinalSubmission().getPointsEarned(), a.getMaxScore()));
            }

            if (st == RecordStatus.NOT_SUBMITTED) {
                assigned.add(item);
            } else if (st == RecordStatus.MISSING) {
                missing.add(item);
            } else {
                done.add(item);
            }
        }

        TodoPageDto page = new TodoPageDto();
        page.setAssignedItems(assigned);
        page.setMissingItems(missing);
        page.setDoneItems(done);
        page.setEnrolledClasses(enrolledClasses);
        page.setSelectedClassroomId(filterClassroomId);
        return page;
    }

    // ----------------------------------------------------------------
    // Internal Helpers
    // ----------------------------------------------------------------

    private void applyStudentEligibility(AssignmentDetailPageDto dto,
                                         Assignment assignment,
                                         AssignmentStudentRecord rec,
                                         int attemptCount) {
        RecordStatus status = rec.getStatus() != null ? rec.getStatus() : RecordStatus.NOT_SUBMITTED;
        RequestType reqType = rec.getRequestType() != null ? rec.getRequestType() : RequestType.NONE;
        RequestStatus reqStatus = rec.getRequestStatus() != null ? rec.getRequestStatus() : RequestStatus.NONE;
        Instant now = Instant.now();
        boolean pastDue = dto.isPastDue();
        boolean extensionExpired = reqType == RequestType.LATE_SUBMISSION
                && reqStatus == RequestStatus.APPROVED
                && rec.getExtendedDueAtUtc() != null
                && rec.getExtendedDueAtUtc().isBefore(now);
        boolean lateApproved = reqType == RequestType.LATE_SUBMISSION
                && reqStatus == RequestStatus.APPROVED
                && !extensionExpired;

        if (status == RecordStatus.EXCUSED) {
            dto.setCanSubmit(false);
            dto.setCanUnsubmit(false);
            dto.setCanRequestExtension(false);
            dto.setEligibilityMessage("Excused — This assignment is excluded from your grade");
            return;
        }

        if (rec.isLocked() || status == RecordStatus.GRADED) {
            dto.setCanSubmit(false);
            dto.setCanUnsubmit(false);
            dto.setCanRequestExtension(false);
            dto.setEligibilityMessage("Locked — Your teacher has started grading");
            return;
        }

        if (isCurrentlyTurnedIn(status)) {
            dto.setCanSubmit(false);
            dto.setCanUnsubmit(true);
            dto.setCanRequestExtension(false);
            dto.setEligibilityMessage("Turned in — Unsubmit to replace or add another attempt");
            return;
        }

        if (assignment.getMaxAttempts() != null && attemptCount >= assignment.getMaxAttempts()) {
            dto.setCanSubmit(false);
            dto.setCanUnsubmit(false);
            dto.setCanRequestExtension(false);
            dto.setEligibilityMessage("Attempt limit reached (" + attemptCount + " / " + assignment.getMaxAttempts() + ")");
            return;
        }

        boolean allowRequest = reqStatus != RequestStatus.PENDING && reqStatus != RequestStatus.APPROVED;

        if (pastDue && !Boolean.TRUE.equals(assignment.getAllowLateSubmission()) && !lateApproved) {
            dto.setCanSubmit(false);
            dto.setCanUnsubmit(false);
            dto.setCanRequestExtension(allowRequest);
            dto.setEligibilityMessage(extensionExpired
                    ? "Closed — Extended deadline has passed"
                    : "Closed — Deadline has passed");
            return;
        }

        dto.setCanSubmit(true);
        dto.setCanUnsubmit(false);
        dto.setCanRequestExtension(allowRequest);
        if (lateApproved) {
            String untilText = dto.getExtendedDueFormatted() != null && !dto.getExtendedDueFormatted().isBlank()
                    ? " until " + dto.getExtendedDueFormatted()
                    : "";
            dto.setEligibilityMessage("Approved" + untilText + " — You may submit your work");
        } else if (pastDue) {
            dto.setEligibilityMessage("Overdue — Submit your work before grading begins");
        } else {
            dto.setEligibilityMessage(null);
        }
    }

    private AssignmentStudentRecord buildDefaultRecord(Assignment assignment, User student, Instant now) {
        AssignmentStudentRecord rec = new AssignmentStudentRecord();
        rec.setAssignment(assignment);
        rec.setStudent(student);
        rec.setStatus(RecordStatus.NOT_SUBMITTED);
        rec.setLocked(false);
        rec.setRequestType(RequestType.NONE);
        rec.setRequestStatus(RequestStatus.NONE);
        rec.setCreatedAtUtc(now);
        rec.setUpdatedAtUtc(now);
        return rec;
    }

    private void notifyTeachers(Integer classroomId,
                                Integer assignmentId,
                                String type,
                                String title,
                                String message) {
        List<ClassroomMember> members = classroomMemberRepository.findActiveMembersByClassroomId(classroomId);
        for (ClassroomMember m : members) {
            if (isTeacherOrOwnerRole(m.getRole()) && m.getUser() != null && m.getUser().getId() != null) {
                notificationService.upsertAssignmentNotification(
                        m.getUser().getId(),
                        classroomId,
                        assignmentId,
                        type,
                        title,
                        message
                );
            }
        }
    }

    private StoredUpload storeUploadedFile(MultipartFile file, String folderName) {
        if (file.getSize() > MAX_UPLOAD_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 25 MB.");
        }
        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload.bin";
        String cleanOriginal = Paths.get(rawName).getFileName().toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        if (cleanOriginal.isBlank()) {
            cleanOriginal = "upload.bin";
        }
        String ext = "";
        int dot = cleanOriginal.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < cleanOriginal.length()) {
            ext = cleanOriginal.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        if (BLOCKED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Executable file types are not permitted.");
        }

        Path uploadRoot = Paths.get(System.getProperty("user.home"), "ace_classroom_uploads", folderName);
        try {
            Files.createDirectories(uploadRoot);
            String diskName = UUID.randomUUID() + "__" + cleanOriginal;
            Path target = uploadRoot.resolve(diskName).normalize();
            if (!target.startsWith(uploadRoot)) {
                throw new SecurityException("Invalid upload file path.");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String extUpper = ext.isEmpty() ? "FILE" : ext.toUpperCase(Locale.ROOT);
            return new StoredUpload(cleanOriginal, diskName, target.toAbsolutePath().toString(), extUpper);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save uploaded file.", ex);
        }
    }

    private FileDownloadDto buildFileDownloadDto(String filePath, String displayName) {
        Path allowedRoot = Paths.get(System.getProperty("user.home"), "ace_classroom_uploads").toAbsolutePath().normalize();
        Path path = Paths.get(filePath).toAbsolutePath().normalize();
        if (!path.startsWith(allowedRoot)) {
            throw new SecurityException("Invalid file location.");
        }
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Requested file could not be found on the server.");
        }
        String contentType;
        try {
            contentType = Files.probeContentType(path);
        } catch (IOException e) {
            contentType = null;
        }
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }
        FileDownloadDto dto = new FileDownloadDto();
        dto.setAbsolutePath(path.toAbsolutePath().toString());
        dto.setFileName((displayName != null && !displayName.isBlank()) ? displayName : path.getFileName().toString());
        dto.setContentType(contentType);
        return dto;
    }

    private void saveClassworkAttachments(Assignment assignment,
                                          Material material,
                                          List<MultipartFile> files,
                                          List<String> types,
                                          List<String> urls,
                                          List<String> titles,
                                          boolean persistFiles) {
        if (persistFiles && files != null) {
            long count = files.stream().filter(file -> file != null && !file.isEmpty()).count();
            if (count > 10) throw new IllegalArgumentException("You can attach at most 10 files.");
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) continue;
                StoredUpload stored = storeUploadedFile(file, "classwork");
                if (stored.originalName().length() > 255) {
                    throw new IllegalArgumentException("Attachment filenames must not exceed 255 characters.");
                }
                ClassworkAttachment attachment = new ClassworkAttachment();
                attachment.setAssignment(assignment);
                attachment.setMaterial(material);
                attachment.setAttachmentType(AnnouncementAttachmentType.FILE);
                attachment.setTitle(stored.originalName());
                attachment.setOriginalFileName(stored.originalName());
                attachment.setStoredFileName(stored.diskName());
                attachment.setFilePath(stored.absolutePath());
                attachment.setMimeType(file.getContentType());
                attachment.setFileSizeBytes(file.getSize());
                classworkAttachmentRepository.save(attachment);
            }
        }

        if (types == null || types.isEmpty()) return;
        if (urls == null || titles == null || types.size() != urls.size() || types.size() != titles.size()) {
            throw new IllegalArgumentException("Attachment details are incomplete. Please try again.");
        }
        for (int i = 0; i < types.size(); i++) {
            String type = types.get(i) != null ? types.get(i).trim().toUpperCase(Locale.ROOT) : "";
            String url = urls.get(i) != null ? urls.get(i).trim() : "";
            String title = titles.get(i) != null ? titles.get(i).trim() : "";
            if (title.length() > 255) throw new IllegalArgumentException("Attachment titles must not exceed 255 characters.");
            ClassworkAttachment attachment = new ClassworkAttachment();
            attachment.setAssignment(assignment);
            attachment.setMaterial(material);
            attachment.setUrl(url);
            attachment.setTitle(title);
            if ("LINK".equals(type)) {
                validateHttpUrl(url, "Attachment link");
                attachment.setAttachmentType(AnnouncementAttachmentType.LINK);
            } else if ("YOUTUBE".equals(type)) {
                String videoId = extractYouTubeVideoId(url);
                if (videoId == null) throw new IllegalArgumentException("Please enter a valid YouTube video URL.");
                attachment.setAttachmentType(AnnouncementAttachmentType.YOUTUBE);
                attachment.setYoutubeVideoId(videoId);
                attachment.setUrl("https://www.youtube.com/watch?v=" + videoId);
                if (title.isEmpty()) attachment.setTitle("YouTube video");
            } else {
                throw new IllegalArgumentException("Unsupported classwork attachment type.");
            }
            classworkAttachmentRepository.save(attachment);
        }
    }

    private void removeAssignmentAttachments(Assignment assignment, List<Integer> attachmentIds) {
        if (attachmentIds == null || attachmentIds.isEmpty()) return;
        if (assignment == null || assignment.getId() == null) {
            throw new IllegalArgumentException("Attachments can only be removed from a saved assignment.");
        }
        List<Path> filesToDeleteAfterCommit = new ArrayList<>();
        for (Integer attachmentId : new HashSet<>(attachmentIds)) {
            if (attachmentId == null) continue;
            ClassworkAttachment attachment = classworkAttachmentRepository
                    .findByIdAndAssignmentId(attachmentId, assignment.getId())
                    .orElseThrow(() -> new IllegalArgumentException("The selected attachment does not belong to this assignment."));
            if (attachment.getFilePath() != null && !attachment.getFilePath().isBlank())
                filesToDeleteAfterCommit.add(Paths.get(attachment.getFilePath()));
            classworkAttachmentRepository.delete(attachment);
        }
        if (!filesToDeleteAfterCommit.isEmpty() && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() {
                    for (Path path : filesToDeleteAfterCommit) {
                        try { Files.deleteIfExists(path); } catch (IOException ignored) { /* Avoid failing a committed update. */ }
                    }
                }
            });
        }
    }

    private void validateHttpUrl(String value, String label) {
        if (value == null || value.length() > 1000) {
            throw new IllegalArgumentException(label + " must not exceed 1000 characters.");
        }
        try {
            java.net.URI uri = java.net.URI.create(value);
            String scheme = uri.getScheme();
            if (uri.getHost() == null || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) {
                throw new IllegalArgumentException(label + " must be a valid http:// or https:// URL.");
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(label + " must be a valid http:// or https:// URL.");
        }
    }

    private String extractYouTubeVideoId(String value) {
        if (value == null || value.isBlank()) return null;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(
                "(?:youtube(?:-nocookie)?\\.com/(?:.*[?&]v=|embed/|shorts/|live/)|youtu\\.be/)([A-Za-z0-9_-]{11})")
                .matcher(value.trim());
        return matcher.find() ? matcher.group(1) : null;
    }

    private List<ClassworkAttachmentDto> toClassworkAttachmentDtos(List<ClassworkAttachment> attachments) {
        List<ClassworkAttachmentDto> dtos = new ArrayList<>();
        if (attachments == null) return dtos;
        for (ClassworkAttachment attachment : attachments) {
            ClassworkAttachmentDto dto = new ClassworkAttachmentDto();
            dto.setId(attachment.getId());
            dto.setType(attachment.getAttachmentType().name());
            dto.setTitle(attachment.getTitle());
            dto.setUrl(attachment.getUrl());
            dto.setFileName(attachment.getOriginalFileName());
            dto.setMimeType(attachment.getMimeType());
            dto.setFileSizeBytes(attachment.getFileSizeBytes());
            dto.setYoutubeVideoId(attachment.getYoutubeVideoId());
            if (attachment.getAttachmentType() == AnnouncementAttachmentType.FILE) {
                dto.setViewUrl("/files/classwork/attachments/" + attachment.getId() + "/view");
                dto.setDownloadUrl("/files/classwork/attachments/" + attachment.getId() + "/download");
            }
            dtos.add(dto);
        }
        return dtos;
    }

    private String extractDisplayName(String filePath) {
        Path p = Paths.get(filePath);
        String name = p.getFileName() != null ? p.getFileName().toString() : "submission";
        int sep = name.indexOf("__");
        if (sep > 0 && sep + 2 < name.length()) {
            return name.substring(sep + 2);
        }
        return name;
    }

    private List<ClassroomMember> resolveTargetStudents(List<ClassroomMember> activeStudents,
                                                      boolean assignToAll,
                                                      List<Integer> selectedStudentIds) {
        if (assignToAll) {
            return activeStudents;
        }
        if (selectedStudentIds == null || selectedStudentIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one student or choose All students.");
        }
        Set<Integer> selectedSet = new HashSet<>(selectedStudentIds);
        List<ClassroomMember> matched = new ArrayList<>();
        for (ClassroomMember sm : activeStudents) {
            if (sm.getUser() != null && selectedSet.contains(sm.getUser().getId())) {
                matched.add(sm);
            }
        }
        if (matched.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one valid active student.");
        }
        return matched;
    }

    private List<ClassroomStudentDto> toStudentDtoList(List<ClassroomMember> activeStudents) {
        List<ClassroomStudentDto> list = new ArrayList<>(activeStudents.size());
        for (ClassroomMember sm : activeStudents) {
            ClassroomStudentDto s = classworkMapper.toClassroomStudentDto(sm);
            if (s != null) {
                list.add(s);
            }
        }
        return list;
    }

    private String sanitizeRichHtml(String rawHtml) {
        if (rawHtml == null) {
            return null;
        }
        String trimmed = rawHtml.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        // Strip script/style blocks completely
        String cleaned = trimmed
                .replaceAll("(?is)<(script|style|iframe|object|embed)[^>]*>.*?</\\1>", "")
                .replaceAll("(?i)\\s+on\\w+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)", "")
                .replaceAll("(?i)javascript:", "");
        // Keep only safe formatting tags without attributes
        cleaned = cleaned.replaceAll("(?i)<(/?)(b|strong|i|em|u|ul|ol|li|p|br)\\b[^>]*>", "<$1$2>");
        // Remove any other remaining tags while keeping their inner text
        cleaned = cleaned.replaceAll("<(?!/?(b|strong|i|em|u|ul|ol|li|p|br)\\b)[^>]+>", "");
        String textOnly = cleaned.replaceAll("<[^>]+>", "").replace("&nbsp;", "").trim();
        return textOnly.isEmpty() ? null : cleaned;
    }

    private BigDecimal parseMaxScore(String raw) {
        if (raw == null || raw.isBlank()) {
            return new BigDecimal("100.00");
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim());
            if (val.compareTo(BigDecimal.ZERO) < 0 || val.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Points must be between 0 and 100.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Points must be a valid number.");
        }
    }

    private Classroom requireClassroom(Integer classroomId) {
        return classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
    }

    private ClassroomMember requireActiveMember(Integer classroomId, Integer userId) {
        if (userId == null) {
            throw new SecurityException("Please sign in to continue.");
        }
        return classroomMemberRepository.findActiveMembership(classroomId, userId)
                .orElseThrow(() -> new SecurityException("You are not an active member of this classroom."));
    }

    private ClassroomMember requireTeacherOrOwner(Integer classroomId, Integer userId) {
        ClassroomMember member = requireActiveMember(classroomId, userId);
        if (!isTeacherOrOwnerRole(member.getRole())) {
            throw new SecurityException("Only teachers or class owners can perform this action.");
        }
        return member;
    }

    private boolean isTeacherOrOwnerRole(ClassroomMemberRole role) {
        return role == ClassroomMemberRole.OWNER || role == ClassroomMemberRole.TEACHER;
    }

    private boolean canManageAssignment(Assignment assignment, ClassroomMemberRole role, Integer userId) {
        if (role == ClassroomMemberRole.OWNER) {
            return true;
        }
        if (role == ClassroomMemberRole.TEACHER && assignment != null && assignment.getCreatedBy() != null) {
            return assignment.getCreatedBy().getId().equals(userId);
        }
        return false;
    }

    private void requireCanManageAssignment(Assignment assignment, ClassroomMember actorMember) {
        if (!canManageAssignment(assignment, actorMember.getRole(), actorMember.getUser().getId())) {
            throw new SecurityException("Co-teachers can only edit or grade assignments they created.");
        }
    }

    private boolean isSubmittedOrGraded(RecordStatus st) {
        return st == RecordStatus.TURNED_IN
                || st == RecordStatus.TURNED_IN_LATE
                || st == RecordStatus.SUBMITTED
                || st == RecordStatus.GRADED;
    }

    private boolean isCurrentlyTurnedIn(RecordStatus st) {
        return st == RecordStatus.TURNED_IN
                || st == RecordStatus.TURNED_IN_LATE
                || st == RecordStatus.SUBMITTED;
    }

    private ZoneId resolveUserZone(Integer userId) {
        if (userId == null) {
            return DEFAULT_ZONE;
        }
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (pref != null && pref.getTimezone() != null && !pref.getTimezone().isBlank()) {
            try {
                return ZoneId.of(pref.getTimezone().trim());
            } catch (DateTimeException ignored) {
            }
        }
        return DEFAULT_ZONE;
    }

    private record ClassworkTimelineEntry(Instant createdAt, Integer entityId, ClassworkItemDto item) {
    }

    private record StoredUpload(String originalName, String diskName, String absolutePath, String extensionUpper) {
    }
}
