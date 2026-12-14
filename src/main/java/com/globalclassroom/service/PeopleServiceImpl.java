package com.globalclassroom.service;

import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.dto.InviteAcceptDto;
import com.globalclassroom.dto.InviteCandidateDto;
import com.globalclassroom.dto.InvitePeopleDto;
import com.globalclassroom.dto.InviteResultDto;
import com.globalclassroom.dto.MemberActionDto;
import com.globalclassroom.dto.PendingInvitationDto;
import com.globalclassroom.dto.PeoplePageDto;
import com.globalclassroom.dto.PersonMemberDto;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomInvitation;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.InvitationStatus;
import com.globalclassroom.entity.User;
import com.globalclassroom.mapper.ClassroomMapper;
import com.globalclassroom.mapper.PeopleMapper;
import com.globalclassroom.repository.ClassroomInvitationRepository;
import com.globalclassroom.repository.ClassroomMemberRepository;
import com.globalclassroom.repository.ClassroomRepository;
import com.globalclassroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Service
@Transactional
public class PeopleServiceImpl implements PeopleService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long MX_CACHE_TTL_MS = 5L * 60L * 1000L;

    private final Map<String, MxCacheEntry> mxDomainCache = new ConcurrentHashMap<>();

    private final ClassroomRepository classroomRepository;
    private final ClassroomMemberRepository classroomMemberRepository;
    private final ClassroomInvitationRepository classroomInvitationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ClassroomMapper classroomMapper;
    private final PeopleMapper peopleMapper;
    private final NotificationService notificationService;

    @Autowired
    public PeopleServiceImpl(ClassroomRepository classroomRepository,
                             ClassroomMemberRepository classroomMemberRepository,
                             ClassroomInvitationRepository classroomInvitationRepository,
                             UserRepository userRepository,
                             EmailService emailService,
                             ClassroomMapper classroomMapper,
                             PeopleMapper peopleMapper,
                             NotificationService notificationService) {
        this.classroomRepository = classroomRepository;
        this.classroomMemberRepository = classroomMemberRepository;
        this.classroomInvitationRepository = classroomInvitationRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.classroomMapper = classroomMapper;
        this.peopleMapper = peopleMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public PeoplePageDto getPeoplePage(Integer classroomId, Integer viewerUserId, String sortBy) {
        if (classroomId == null || viewerUserId == null) {
            return null;
        }
        Classroom classroom = classroomRepository.findById(classroomId.longValue()).orElse(null);
        if (classroom == null) {
            return null;
        }

        ClassroomMemberRole viewerRole = resolveActiveRole(classroom, viewerUserId);
        if (viewerRole == null) {
            throw new SecurityException("You are not an active member of this classroom.");
        }

        boolean sortByNameAsc = "az".equalsIgnoreCase(sortBy);
        List<ClassroomMember> activeMembers = classroomMemberRepository.findActiveMembersOrdered(classroomId, sortByNameAsc);

        List<PersonMemberDto> owners = new ArrayList<>();
        List<PersonMemberDto> coTeachers = new ArrayList<>();
        List<PersonMemberDto> students = new ArrayList<>();

        for (ClassroomMember cm : activeMembers) {
            PersonMemberDto dto = peopleMapper.toPersonMemberDto(cm);
            if (dto == null) continue;
            if (cm.getRole() == ClassroomMemberRole.OWNER) {
                owners.add(dto);
            } else if (cm.getRole() == ClassroomMemberRole.TEACHER) {
                coTeachers.add(dto);
            } else {
                students.add(dto);
            }
        }

        List<PersonMemberDto> teachers = new ArrayList<>(owners.size() + coTeachers.size());
        teachers.addAll(owners);
        teachers.addAll(coTeachers);

        boolean isTeacherOrOwner = isTeacherOrOwner(viewerRole);
        List<PendingInvitationDto> pendingTeachers = new ArrayList<>();
        List<PendingInvitationDto> pendingStudents = new ArrayList<>();

        if (isTeacherOrOwner) {
            List<ClassroomInvitation> pendingList = classroomInvitationRepository.findPendingByClassroomId(classroomId);
            for (ClassroomInvitation inv : pendingList) {
                boolean canManage = viewerRole == ClassroomMemberRole.OWNER
                        || (inv.getInvitedBy() != null && inv.getInvitedBy().getId().equals(viewerUserId));
                PendingInvitationDto invDto = peopleMapper.toPendingInvitationDto(inv, canManage);
                if (invDto == null) continue;
                if (inv.getInvitedRole() == ClassroomMemberRole.TEACHER) {
                    pendingTeachers.add(invDto);
                } else {
                    pendingStudents.add(invDto);
                }
            }
        }

        ClassroomStreamDto classroomDto = classroomMapper.toStreamDto(classroom, viewerRole);
        if (!isTeacherOrOwner && classroomDto != null) {
            classroomDto.setClassCode(null);
        }

        return peopleMapper.toPeoplePageDto(
                classroomDto,
                teachers,
                students,
                pendingTeachers,
                pendingStudents,
                viewerUserId,
                viewerRole,
                sortByNameAsc ? "az" : "default"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<InviteCandidateDto> lookupInviteCandidates(Integer classroomId, String query, Integer actorUserId) {
        if (classroomId == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid lookup request.");
        }
        Classroom classroom = classroomRepository.findById(classroomId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (!isTeacherOrOwner(actorRole)) {
            throw new SecurityException("Only teachers can look up invitees.");
        }

        String trimmedQuery = query != null ? query.trim() : "";
        if (trimmedQuery.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> activeEmails = new HashSet<>();
        for (ClassroomMember cm : classroomMemberRepository.findActiveMembersByClassroomId(classroomId)) {
            if (cm.getUser() != null && cm.getUser().getEmail() != null) {
                activeEmails.add(cm.getUser().getEmail().trim().toLowerCase(Locale.ROOT));
            }
        }

        Set<String> pendingEmails = new HashSet<>();
        for (ClassroomInvitation inv : classroomInvitationRepository.findPendingByClassroomId(classroomId)) {
            if (inv.getInvitedEmail() != null) {
                pendingEmails.add(inv.getInvitedEmail().trim().toLowerCase(Locale.ROOT));
            }
        }

        List<User> matchedUsers = userRepository.searchActiveUsers(trimmedQuery, 6);
        List<InviteCandidateDto> results = new ArrayList<>();
        String normalizedExactEmail = trimmedQuery.toLowerCase(Locale.ROOT);
        boolean exactRegisteredMatch = false;

        for (User u : matchedUsers) {
            String uEmail = u.getEmail() != null ? u.getEmail().trim().toLowerCase(Locale.ROOT) : "";
            if (uEmail.equals(normalizedExactEmail)) {
                exactRegisteredMatch = true;
            }
            results.add(peopleMapper.toRegisteredCandidateDto(
                    u,
                    activeEmails.contains(uEmail),
                    pendingEmails.contains(uEmail)
            ));
        }

        if (trimmedQuery.contains("@") && !exactRegisteredMatch) {
            boolean validFormat = EMAIL_PATTERN.matcher(normalizedExactEmail).matches();
            boolean mxValid = validFormat && hasValidMxRecord(normalizedExactEmail);
            boolean alreadyMember = activeEmails.contains(normalizedExactEmail);
            if (!alreadyMember) {
                results.add(peopleMapper.toNewEmailCandidateDto(
                        normalizedExactEmail,
                        validFormat,
                        mxValid,
                        pendingEmails.contains(normalizedExactEmail)
                ));
            }
        }

        return results;
    }

    @Override
    public InviteResultDto inviteTeachers(InvitePeopleDto dto, Integer actorUserId) {
        return createInvitations(dto, actorUserId, ClassroomMemberRole.TEACHER);
    }

    @Override
    public InviteResultDto inviteStudents(InvitePeopleDto dto, Integer actorUserId) {
        return createInvitations(dto, actorUserId, ClassroomMemberRole.STUDENT);
    }

    @Override
    public InviteResultDto resendInvitation(MemberActionDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || dto.getInvitationId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid resend invitation request.");
        }
        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (!isTeacherOrOwner(actorRole)) {
            throw new SecurityException("Only teachers can resend invitations.");
        }

        User inviter = userRepository.findById(actorUserId)
                .orElseThrow(() -> new IllegalArgumentException("User session not found."));

        ClassroomInvitation inv = classroomInvitationRepository
                .findByIdAndClassroomId(dto.getInvitationId(), dto.getClassroomId())
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found."));
        if (inv.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalStateException("Only pending invitations can be resent.");
        }
        if (actorRole == ClassroomMemberRole.TEACHER
                && (inv.getInvitedBy() == null || !inv.getInvitedBy().getId().equals(actorUserId))) {
            throw new SecurityException("Co-teachers can only resend invitations they sent.");
        }

        String rawToken = generateRawToken();
        inv.setInvitationTokenHash(sha256Hex(rawToken));
        inv.setExpiresAtUtc(Instant.now().plus(7, ChronoUnit.DAYS));
        classroomInvitationRepository.save(inv);

        emailService.sendInvitationEmail(
                inv.getInvitedEmail(),
                inviter.getFullName(),
                inviter.getEmail(),
                classroom.getClassName(),
                classroom.getSection(),
                inv.getInvitedRole(),
                rawToken
        );

        return peopleMapper.toInviteResultDto(List.of(peopleMapper.toPendingInvitationDto(inv, true)), List.of());
    }

    @Override
    public void revokeInvitation(MemberActionDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || dto.getInvitationId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid invitation revoke request.");
        }
        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (!isTeacherOrOwner(actorRole)) {
            throw new SecurityException("Only teachers can cancel pending invitations.");
        }

        ClassroomInvitation inv = classroomInvitationRepository
                .findByIdAndClassroomId(dto.getInvitationId(), dto.getClassroomId())
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found."));
        if (actorRole == ClassroomMemberRole.TEACHER
                && (inv.getInvitedBy() == null || !inv.getInvitedBy().getId().equals(actorUserId))) {
            throw new SecurityException("Co-teachers can only cancel invitations they sent.");
        }
        if (inv.getStatus() == InvitationStatus.PENDING) {
            inv.setStatus(InvitationStatus.REVOKED);
            classroomInvitationRepository.save(inv);
        }
    }

    @Override
    public void removeMembers(MemberActionDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid remove request.");
        }
        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (!isTeacherOrOwner(actorRole)) {
            throw new SecurityException("Only teachers can remove members from this classroom.");
        }

        List<Integer> targetIds = collectTargetMemberIds(dto);
        if (targetIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one member to remove.");
        }

        String actorName = userRepository.findById(actorUserId).map(User::getFullName).orElse("Your teacher");

        for (Integer memberId : targetIds) {
            ClassroomMember target = classroomMemberRepository
                    .findByIdAndClassroomId(memberId, dto.getClassroomId())
                    .orElseThrow(() -> new IllegalArgumentException("Member not found."));

            if (target.getRole() == ClassroomMemberRole.OWNER) {
                throw new SecurityException("The class owner cannot be removed.");
            }
            if (target.getRole() == ClassroomMemberRole.TEACHER && actorRole != ClassroomMemberRole.OWNER) {
                throw new SecurityException("Only the class owner can remove a co-teacher.");
            }

            target.setStatus("removed");
            classroomMemberRepository.save(target);

            if (target.getUser() != null && target.getUser().getId() != null) {
                notificationService.notifyUser(
                        target.getUser().getId(),
                        classroom.getId(),
                        null,
                        null,
                        "REMOVED_FROM_CLASS",
                        "Removed from class",
                        "You were removed from **" + classroom.getClassName() + "** by **" + actorName
                                + "**. You no longer have access to class materials and posts.",
                        "/dashboard"
                );
            }
        }
    }

    @Override
    public void setStudentsMuted(MemberActionDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || actorUserId == null || dto.getMuted() == null) {
            throw new IllegalArgumentException("Invalid mute request.");
        }
        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (!isTeacherOrOwner(actorRole)) {
            throw new SecurityException("Only teachers can mute or unmute students.");
        }

        List<Integer> targetIds = collectTargetMemberIds(dto);
        if (targetIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one student.");
        }

        List<ClassroomMember> students = classroomMemberRepository.findActiveStudentsByMemberIds(dto.getClassroomId(), targetIds);
        if (students.isEmpty()) {
            throw new IllegalArgumentException("No valid active students selected.");
        }

        String actorName = userRepository.findById(actorUserId).map(User::getFullName).orElse("Your teacher");
        boolean muteFlag = Boolean.TRUE.equals(dto.getMuted());
        for (ClassroomMember student : students) {
            student.setMuted(muteFlag);
            classroomMemberRepository.save(student);

            if (student.getUser() != null && student.getUser().getId() != null) {
                String type = muteFlag ? "STUDENT_MUTED" : "STUDENT_UNMUTED";
                String title = muteFlag ? "Muted in " + classroom.getClassName() : "Unmuted in " + classroom.getClassName();
                String message = muteFlag
                        ? "You were muted in **" + classroom.getClassName() + "** by **" + actorName
                          + "**. You can still view posts, but commenting and posting are disabled."
                        : "You were unmuted in **" + classroom.getClassName() + "** by **" + actorName
                          + "**. You can now post and comment in the stream again.";
                notificationService.notifyUser(
                        student.getUser().getId(),
                        classroom.getId(),
                        null,
                        null,
                        type,
                        title,
                        message,
                        "/classroom/stream?id=" + classroom.getId()
                );
            }
        }
    }

    @Override
    public void transferOwnership(MemberActionDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || dto.getMemberId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid ownership transfer request.");
        }
        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (actorRole != ClassroomMemberRole.OWNER) {
            throw new SecurityException("Only the current class owner can transfer ownership.");
        }

        ClassroomMember target = classroomMemberRepository
                .findByIdAndClassroomId(dto.getMemberId(), dto.getClassroomId())
                .orElseThrow(() -> new IllegalArgumentException("Target co-teacher not found."));

        if (target.getRole() != ClassroomMemberRole.TEACHER) {
            throw new IllegalArgumentException("Ownership can only be transferred to an active co-teacher.");
        }
        if (target.getUser().getId().equals(actorUserId)) {
            throw new IllegalArgumentException("You are already the owner of this class.");
        }

        ClassroomMember currentOwnerMember = classroomMemberRepository
                .findActiveMembership(dto.getClassroomId(), actorUserId)
                .orElse(null);

        target.setRole(ClassroomMemberRole.OWNER);
        classroomMemberRepository.save(target);

        if (currentOwnerMember != null) {
            currentOwnerMember.setRole(ClassroomMemberRole.TEACHER);
            classroomMemberRepository.save(currentOwnerMember);
        } else {
            User currentOwnerUser = userRepository.findById(actorUserId)
                    .orElseThrow(() -> new IllegalArgumentException("Current owner user not found."));
            classroomMemberRepository.save(classroomMapper.toMemberEntity(classroom, currentOwnerUser, ClassroomMemberRole.TEACHER));
        }

        classroom.setTeacher(target.getUser());
        classroomRepository.saveClassroom(classroom);

        String actorName = userRepository.findById(actorUserId).map(User::getFullName).orElse("The class owner");
        notificationService.notifyUser(
                target.getUser().getId(),
                classroom.getId(),
                null,
                null,
                "OWNERSHIP_TRANSFERRED",
                "Class ownership transferred",
                "**" + actorName + "** transferred ownership of **" + classroom.getClassName()
                        + "** to you. You are now the primary class owner.",
                "/classroom/people?id=" + classroom.getId()
        );
    }

    @Override
    public void leaveClassroom(MemberActionDto dto, Integer actorUserId) {
        if (dto == null || dto.getClassroomId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid leave class request.");
        }
        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));

        ClassroomMember member = classroomMemberRepository.findActiveMembership(dto.getClassroomId(), actorUserId)
                .orElseThrow(() -> new SecurityException("You are not an active member of this classroom."));

        if (member.getRole() == ClassroomMemberRole.OWNER
                || (classroom.getTeacher() != null && classroom.getTeacher().getId().equals(actorUserId))) {
            throw new SecurityException("The class owner cannot leave their own class. Transfer ownership first.");
        }

        member.setStatus("removed");
        classroomMemberRepository.save(member);
    }

    @Override
    @Transactional(readOnly = true)
    public String findPendingInviteEmailByToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return null;
        }
        Optional<ClassroomInvitation> invOpt = classroomInvitationRepository.findByTokenHash(sha256Hex(rawToken.trim()));
        if (invOpt.isEmpty()) {
            return null;
        }
        ClassroomInvitation inv = invOpt.get();
        if (inv.getStatus() != InvitationStatus.PENDING) {
            return null;
        }
        if (inv.getExpiresAtUtc() != null && inv.getExpiresAtUtc().isBefore(Instant.now())) {
            return null;
        }
        return inv.getInvitedEmail();
    }

    @Override
    public InviteAcceptDto getInviteAcceptDetails(String rawToken, Integer viewerUserId) {
        User signedInUser = viewerUserId != null ? userRepository.findById(viewerUserId).orElse(null) : null;
        if (rawToken == null || rawToken.isBlank()) {
            return peopleMapper.toInvalidInviteAcceptDto("Invalid or missing invitation token.", signedInUser, "");
        }

        String trimmedToken = rawToken.trim();
        Optional<ClassroomInvitation> invOpt = classroomInvitationRepository.findByTokenHash(sha256Hex(trimmedToken));
        if (invOpt.isEmpty()) {
            return peopleMapper.toInvalidInviteAcceptDto("This invitation link is invalid or has already been replaced.", signedInUser, trimmedToken);
        }

        ClassroomInvitation inv = invOpt.get();
        if (inv.getStatus() == InvitationStatus.ACCEPTED) {
            return peopleMapper.toInvalidInviteAcceptDto("This invitation has already been accepted.", signedInUser, trimmedToken);
        }
        if (inv.getStatus() == InvitationStatus.REVOKED) {
            return peopleMapper.toInvalidInviteAcceptDto("This invitation was cancelled by the teacher.", signedInUser, trimmedToken);
        }
        if (inv.getStatus() == InvitationStatus.EXPIRED
                || (inv.getExpiresAtUtc() != null && inv.getExpiresAtUtc().isBefore(Instant.now()))) {
            if (inv.getStatus() == InvitationStatus.PENDING) {
                inv.setStatus(InvitationStatus.EXPIRED);
                classroomInvitationRepository.save(inv);
            }
            return peopleMapper.toInvalidInviteAcceptDto("This invitation has expired. Please ask your teacher to resend it.", signedInUser, trimmedToken);
        }

        ClassroomStreamDto streamDto = classroomMapper.toStreamDto(inv.getClassroom(), null);
        return peopleMapper.toInviteAcceptDto(
                inv,
                signedInUser,
                trimmedToken,
                streamDto != null ? streamDto.getBannerTheme() : "bg-banner-ocean",
                streamDto != null ? streamDto.getBannerImageUrl() : null
        );
    }

    @Override
    public Integer acceptInvitation(String rawToken, Integer userId) {
        if (rawToken == null || rawToken.isBlank() || userId == null) {
            throw new IllegalArgumentException("Invalid invitation acceptance request.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User session not found. Please log in again."));

        ClassroomInvitation inv = classroomInvitationRepository.findByTokenHash(sha256Hex(rawToken.trim()))
                .orElseThrow(() -> new IllegalArgumentException("This invitation link is invalid or has already been replaced."));

        if (inv.getStatus() == InvitationStatus.ACCEPTED) {
            throw new IllegalStateException("This invitation has already been accepted.");
        }
        if (inv.getStatus() == InvitationStatus.REVOKED) {
            throw new IllegalStateException("This invitation was cancelled by the teacher.");
        }
        if (inv.getStatus() == InvitationStatus.EXPIRED
                || (inv.getExpiresAtUtc() != null && inv.getExpiresAtUtc().isBefore(Instant.now()))) {
            if (inv.getStatus() == InvitationStatus.PENDING) {
                inv.setStatus(InvitationStatus.EXPIRED);
                classroomInvitationRepository.save(inv);
            }
            throw new IllegalStateException("This invitation has expired. Please ask your teacher to resend it.");
        }

        if (user.getEmail() == null || !user.getEmail().trim().equalsIgnoreCase(inv.getInvitedEmail().trim())) {
            throw new SecurityException("This invitation was sent to " + inv.getInvitedEmail()
                    + ", but you are signed in as " + user.getEmail() + ". Please switch accounts.");
        }

        Classroom classroom = inv.getClassroom();
        ClassroomMemberRole targetRole = inv.getInvitedRole() != null ? inv.getInvitedRole() : ClassroomMemberRole.STUDENT;

        Optional<ClassroomMember> activeOpt = classroomMemberRepository.findActiveMembership(classroom.getId(), user.getId());
        if (activeOpt.isPresent()) {
            ClassroomMember active = activeOpt.get();
            if (active.getRole() == ClassroomMemberRole.STUDENT && targetRole == ClassroomMemberRole.TEACHER) {
                active.setRole(ClassroomMemberRole.TEACHER);
                classroomMemberRepository.save(active);
            } else {
                throw new IllegalStateException("You are already enrolled in this class.");
            }
        } else {
            Optional<ClassroomMember> historicalOpt = classroomMemberRepository.findMembershipAnyStatus(classroom.getId(), user.getId());
            if (historicalOpt.isPresent()) {
                ClassroomMember existing = historicalOpt.get();
                existing.setStatus("active");
                existing.setRole(targetRole);
                existing.setMuted(false);
                existing.setJoinedAtUtc(Instant.now());
                classroomMemberRepository.save(existing);
            } else {
                ClassroomMember newMember = classroomMapper.toMemberEntity(classroom, user, targetRole);
                classroomMemberRepository.save(newMember);
            }
        }

        inv.setStatus(InvitationStatus.ACCEPTED);
        inv.setAcceptedBy(user);
        inv.setAcceptedAtUtc(Instant.now());
        classroomInvitationRepository.save(inv);

        if (classroom.getTeacher() != null && !classroom.getTeacher().getId().equals(user.getId())) {
            String roleLabel = targetRole == ClassroomMemberRole.TEACHER ? "Co-teacher" : "Student";
            notificationService.notifyUser(
                    classroom.getTeacher().getId(),
                    classroom.getId(),
                    null,
                    null,
                    "INVITATION_ACCEPTED",
                    "Invitation accepted",
                    "**" + user.getFullName() + "** accepted your invitation and joined **"
                            + classroom.getClassName() + "** as " + roleLabel + ".",
                    "/classroom/people?id=" + classroom.getId()
            );
        }

        return classroom.getId();
    }

    // ----------------------------------------------------------------
    // Internal Helpers
    // ----------------------------------------------------------------

    private InviteResultDto createInvitations(InvitePeopleDto dto, Integer actorUserId, ClassroomMemberRole invitedRole) {
        if (dto == null || dto.getClassroomId() == null || actorUserId == null) {
            throw new IllegalArgumentException("Invalid invitation request.");
        }

        Classroom classroom = classroomRepository.findById(dto.getClassroomId().longValue())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found."));
        ClassroomMemberRole actorRole = resolveActiveRole(classroom, actorUserId);
        if (!isTeacherOrOwner(actorRole)) {
            throw new SecurityException("Only teachers can send classroom invitations.");
        }

        User inviter = userRepository.findById(actorUserId)
                .orElseThrow(() -> new IllegalArgumentException("User session not found."));

        Set<String> normalizedEmails = parseEmails(dto.getEmails());
        if (normalizedEmails.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one valid email address.");
        }

        List<PendingInvitationDto> createdDtos = new ArrayList<>();
        List<String> skippedMessages = new ArrayList<>();

        for (String email : normalizedEmails) {
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                skippedMessages.add(email + " (Please enter a real, valid email address)");
                continue;
            }
            boolean isRegistered = userRepository.existsByEmailIgnoreCase(email);
            if (!isRegistered && !hasValidMxRecord(email)) {
                skippedMessages.add(email + " (Please enter a real, valid email address)");
                continue;
            }
            if (classroomMemberRepository.findActiveMemberByClassroomIdAndEmailIgnoreCase(classroom.getId(), email).isPresent()) {
                skippedMessages.add(email + " (already a member of this class)");
                continue;
            }
            if (classroomInvitationRepository.findPendingByClassroomAndEmail(classroom.getId(), email).isPresent()) {
                skippedMessages.add(email + " (already invited)");
                continue;
            }

            String rawToken = generateRawToken();
            String tokenHash = sha256Hex(rawToken);
            Instant expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);
            ClassroomInvitation invitation = peopleMapper.toInvitationEntity(
                    classroom, inviter, email, invitedRole, tokenHash, expiresAt
            );
            classroomInvitationRepository.save(invitation);

            emailService.sendInvitationEmail(
                    email,
                    inviter.getFullName(),
                    inviter.getEmail(),
                    classroom.getClassName(),
                    classroom.getSection(),
                    invitedRole,
                    rawToken
            );

            createdDtos.add(peopleMapper.toPendingInvitationDto(invitation, true));
        }

        if (createdDtos.isEmpty() && !skippedMessages.isEmpty()) {
            throw new IllegalArgumentException("No invitations sent: " + String.join(", ", skippedMessages));
        }

        return peopleMapper.toInviteResultDto(createdDtos, skippedMessages);
    }

    private boolean hasValidMxRecord(String email) {
        int atIdx = email.lastIndexOf('@');
        if (atIdx < 0 || atIdx == email.length() - 1) {
            return false;
        }
        String domain = email.substring(atIdx + 1).trim().toLowerCase(Locale.ROOT);
        if (domain.isEmpty() || domain.contains("..")) {
            return false;
        }

        long now = System.currentTimeMillis();
        MxCacheEntry cached = mxDomainCache.get(domain);
        if (cached != null && (now - cached.checkedAtMs()) < MX_CACHE_TTL_MS) {
            return cached.valid();
        }

        boolean valid = queryDnsMx(domain);
        mxDomainCache.put(domain, new MxCacheEntry(valid, now));
        return valid;
    }

    private boolean queryDnsMx(String domain) {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
        env.put("com.sun.jndi.dns.timeout.initial", "2000");
        env.put("com.sun.jndi.dns.timeout.retries", "1");

        InitialDirContext ictx = null;
        try {
            ictx = new InitialDirContext(env);
            Attributes attrs = ictx.getAttributes(domain, new String[]{"MX"});
            Attribute mxAttr = attrs != null ? attrs.get("MX") : null;
            return mxAttr != null && mxAttr.size() > 0;
        } catch (NamingException ex) {
            return false;
        } finally {
            if (ictx != null) {
                try {
                    ictx.close();
                } catch (NamingException ignored) {
                }
            }
        }
    }

    private Set<String> parseEmails(List<String> rawInputs) {
        if (rawInputs == null || rawInputs.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> emails = new LinkedHashSet<>();
        for (String raw : rawInputs) {
            if (raw == null || raw.isBlank()) continue;
            for (String token : raw.split("[,;\\s]+")) {
                String clean = token.trim().toLowerCase(Locale.ROOT);
                if (!clean.isEmpty()) {
                    emails.add(clean);
                }
            }
        }
        return emails;
    }

    private List<Integer> collectTargetMemberIds(MemberActionDto dto) {
        Set<Integer> ids = new LinkedHashSet<>();
        if (dto.getMemberId() != null && dto.getMemberId() > 0) {
            ids.add(dto.getMemberId());
        }
        if (dto.getMemberIds() != null) {
            for (Integer id : dto.getMemberIds()) {
                if (id != null && id > 0) {
                    ids.add(id);
                }
            }
        }
        return new ArrayList<>(ids);
    }

    private ClassroomMemberRole resolveActiveRole(Classroom classroom, Integer userId) {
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

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256Hex(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable.", ex);
        }
    }

    private record MxCacheEntry(boolean valid, long checkedAtMs) {}
}
