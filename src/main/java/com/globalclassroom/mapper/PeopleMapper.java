package com.globalclassroom.mapper;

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
import com.globalclassroom.model.InvitePeopleFormModel;
import com.globalclassroom.model.MemberActionFormModel;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PeopleMapper {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy")
                             .withZone(ZoneId.of("Asia/Yangon"));

    // ----------------------------------------------------------------
    // FormModel -> DTO
    // ----------------------------------------------------------------

    public InvitePeopleDto toInviteDto(InvitePeopleFormModel form) {
        if (form == null) return null;
        InvitePeopleDto dto = new InvitePeopleDto();
        dto.setClassroomId(form.getClassroomId());
        dto.setEmails(form.getEmails());
        return dto;
    }

    public MemberActionDto toMemberActionDto(MemberActionFormModel form) {
        if (form == null) return null;
        MemberActionDto dto = new MemberActionDto();
        dto.setClassroomId(form.getClassroomId());
        dto.setMemberId(form.getMemberId());
        dto.setMemberIds(form.getMemberIds());
        dto.setInvitationId(form.getInvitationId());
        dto.setMuted(form.getMuted());
        return dto;
    }

    // ----------------------------------------------------------------
    // DTO -> Entity
    // ----------------------------------------------------------------

    public ClassroomInvitation toInvitationEntity(Classroom classroom,
                                                    User invitedBy,
                                                    String email,
                                                    ClassroomMemberRole invitedRole,
                                                    String tokenHash,
                                                    Instant expiresAtUtc) {
        ClassroomInvitation inv = new ClassroomInvitation();
        inv.setClassroom(classroom);
        inv.setInvitedBy(invitedBy);
        inv.setInvitedEmail(email);
        inv.setInvitedRole(invitedRole);
        inv.setInvitationTokenHash(tokenHash);
        inv.setStatus(InvitationStatus.PENDING);
        inv.setExpiresAtUtc(expiresAtUtc);
        return inv;
    }

    // ----------------------------------------------------------------
    // Entity -> DTO
    // ----------------------------------------------------------------

    public PersonMemberDto toPersonMemberDto(ClassroomMember member) {
        if (member == null || member.getUser() == null) return null;
        User u = member.getUser();
        ClassroomMemberRole role = member.getRole();

        PersonMemberDto dto = new PersonMemberDto();
        dto.setMemberId(member.getId());
        dto.setUserId(u.getId());
        dto.setFullName(u.getFullName());
        dto.setEmail(u.getEmail());
        dto.setInitial(extractInitial(u.getFullName()));
        dto.setRole(role != null ? role.name() : ClassroomMemberRole.STUDENT.name());
        dto.setRoleLabel(resolveRoleLabel(role));
        dto.setMuted(member.isMuted());
        return dto;
    }

    public PendingInvitationDto toPendingInvitationDto(ClassroomInvitation inv) {
        return toPendingInvitationDto(inv, true);
    }

    public PendingInvitationDto toPendingInvitationDto(ClassroomInvitation inv, boolean canManage) {
        if (inv == null) return null;
        ClassroomMemberRole role = inv.getInvitedRole();

        PendingInvitationDto dto = new PendingInvitationDto();
        dto.setId(inv.getId());
        dto.setEmail(inv.getInvitedEmail());
        dto.setInvitedRole(role != null ? role.name() : ClassroomMemberRole.STUDENT.name());
        dto.setRoleLabel(role == ClassroomMemberRole.TEACHER ? "Co-teacher" : "Student");
        dto.setInvitedById(inv.getInvitedBy() != null ? inv.getInvitedBy().getId() : null);
        dto.setCanManage(canManage);
        dto.setCreatedAtFormatted(inv.getCreatedAtUtc() != null ? FORMATTER.format(inv.getCreatedAtUtc()) : "");
        return dto;
    }

    public InviteCandidateDto toRegisteredCandidateDto(User user, boolean alreadyMember, boolean alreadyInvited) {
        if (user == null) return null;
        InviteCandidateDto dto = new InviteCandidateDto();
        dto.setUserId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setInitials(extractInitial(user.getFullName()));
        dto.setRegistered(true);
        dto.setAlreadyMember(alreadyMember);
        dto.setAlreadyInvited(alreadyInvited);
        dto.setValidEmailFormat(true);
        dto.setMxValid(true);
        if (alreadyMember) {
            dto.setStatusNote("Already in class");
        } else if (alreadyInvited) {
            dto.setStatusNote("Already invited");
        } else {
            dto.setStatusNote("Registered account");
        }
        return dto;
    }

    public InviteCandidateDto toNewEmailCandidateDto(String email,
                                                     boolean validFormat,
                                                     boolean mxValid,
                                                     boolean alreadyInvited) {
        InviteCandidateDto dto = new InviteCandidateDto();
        dto.setEmail(email);
        dto.setInitials(extractInitial(email));
        dto.setRegistered(false);
        dto.setAlreadyMember(false);
        dto.setAlreadyInvited(alreadyInvited);
        dto.setValidEmailFormat(validFormat);
        dto.setMxValid(mxValid);
        if (!validFormat || !mxValid) {
            dto.setStatusNote("Please enter a real, valid email address");
        } else if (alreadyInvited) {
            dto.setStatusNote("Already invited");
        } else {
            dto.setStatusNote("Invite new user: " + email + " (Will register upon accepting)");
        }
        return dto;
    }

    public PeoplePageDto toPeoplePageDto(ClassroomStreamDto classroomDto,
                                         List<PersonMemberDto> teachers,
                                         List<PersonMemberDto> students,
                                         List<PendingInvitationDto> pendingTeachers,
                                         List<PendingInvitationDto> pendingStudents,
                                         Integer currentUserId,
                                         ClassroomMemberRole viewerRole,
                                         String sortBy) {
        PeoplePageDto dto = new PeoplePageDto();
        dto.setClassroom(classroomDto);
        dto.setTeachers(teachers);
        dto.setStudents(students);
        dto.setPendingTeacherInvitations(pendingTeachers);
        dto.setPendingStudentInvitations(pendingStudents);
        dto.setTeacherCount(teachers.size());
        dto.setStudentCount(students.size());
        dto.setCurrentUserId(currentUserId);
        dto.setOwner(viewerRole == ClassroomMemberRole.OWNER);
        dto.setCoTeacher(viewerRole == ClassroomMemberRole.TEACHER);
        dto.setTeacherOrOwner(viewerRole == ClassroomMemberRole.OWNER || viewerRole == ClassroomMemberRole.TEACHER);
        dto.setStudent(viewerRole == ClassroomMemberRole.STUDENT);
        dto.setSortBy(sortBy);
        return dto;
    }

    public InviteResultDto toInviteResultDto(List<PendingInvitationDto> created, List<String> skippedMessages) {
        InviteResultDto dto = new InviteResultDto();
        dto.setSuccess(true);
        dto.setInvitations(created);
        dto.setInvitedCount(created.size());
        dto.setSkippedMessages(skippedMessages);
        return dto;
    }

    public InviteAcceptDto toInviteAcceptDto(ClassroomInvitation inv,
                                             User signedInUser,
                                             String rawToken,
                                             String bannerTheme,
                                             String bannerImageUrl) {
        InviteAcceptDto dto = new InviteAcceptDto();
        dto.setToken(rawToken);
        dto.setValid(true);

        if (inv != null && inv.getClassroom() != null) {
            Classroom c = inv.getClassroom();
            dto.setClassroomId(c.getId());
            dto.setClassName(c.getClassName());
            dto.setSection(c.getSection());
            dto.setSubject(c.getSubject());
            dto.setBannerTheme(bannerTheme);
            dto.setBannerImageUrl(bannerImageUrl);
        }

        if (inv != null && inv.getInvitedBy() != null) {
            User ib = inv.getInvitedBy();
            dto.setInviterName(ib.getFullName());
            dto.setInviterEmail(ib.getEmail());
            dto.setInviterInitial(extractInitial(ib.getFullName()));
        }

        if (inv != null) {
            dto.setInvitedEmail(inv.getInvitedEmail());
            ClassroomMemberRole role = inv.getInvitedRole();
            dto.setInvitedRole(role != null ? role.name() : ClassroomMemberRole.STUDENT.name());
            dto.setCoTeacherInvite(role == ClassroomMemberRole.TEACHER);
        }

        applySignedInUser(dto, signedInUser, inv != null ? inv.getInvitedEmail() : null);
        return dto;
    }

    public InviteAcceptDto toInvalidInviteAcceptDto(String errorMessage, User signedInUser, String rawToken) {
        InviteAcceptDto dto = new InviteAcceptDto();
        dto.setToken(rawToken);
        dto.setValid(false);
        dto.setErrorMessage(errorMessage);
        applySignedInUser(dto, signedInUser, null);
        return dto;
    }

    private void applySignedInUser(InviteAcceptDto dto, User signedInUser, String invitedEmail) {
        if (signedInUser == null) return;
        dto.setSignedInName(signedInUser.getFullName());
        dto.setSignedInEmail(signedInUser.getEmail());
        dto.setSignedInInitial(extractInitial(signedInUser.getFullName()));
        if (invitedEmail != null && signedInUser.getEmail() != null) {
            dto.setEmailMatches(signedInUser.getEmail().trim().equalsIgnoreCase(invitedEmail.trim()));
        }
    }

    private String resolveRoleLabel(ClassroomMemberRole role) {
        if (role == ClassroomMemberRole.OWNER) {
            return "Teacher";
        }
        if (role == ClassroomMemberRole.TEACHER) {
            return "Co-teacher";
        }
        return "Student";
    }

    private String extractInitial(String name) {
        if (name == null || name.trim().isEmpty()) return "U";
        return name.trim().substring(0, 1).toUpperCase();
    }
}
