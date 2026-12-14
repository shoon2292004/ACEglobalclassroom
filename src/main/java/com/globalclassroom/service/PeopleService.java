package com.globalclassroom.service;

import com.globalclassroom.dto.InviteAcceptDto;
import com.globalclassroom.dto.InviteCandidateDto;
import com.globalclassroom.dto.InvitePeopleDto;
import com.globalclassroom.dto.InviteResultDto;
import com.globalclassroom.dto.MemberActionDto;
import com.globalclassroom.dto.PeoplePageDto;

import java.util.List;

public interface PeopleService {
    PeoplePageDto getPeoplePage(Integer classroomId, Integer viewerUserId, String sortBy);
    List<InviteCandidateDto> lookupInviteCandidates(Integer classroomId, String query, Integer actorUserId);
    InviteResultDto inviteTeachers(InvitePeopleDto dto, Integer actorUserId);
    InviteResultDto inviteStudents(InvitePeopleDto dto, Integer actorUserId);
    InviteResultDto resendInvitation(MemberActionDto dto, Integer actorUserId);
    void revokeInvitation(MemberActionDto dto, Integer actorUserId);
    void removeMembers(MemberActionDto dto, Integer actorUserId);
    void setStudentsMuted(MemberActionDto dto, Integer actorUserId);
    void transferOwnership(MemberActionDto dto, Integer actorUserId);
    void leaveClassroom(MemberActionDto dto, Integer actorUserId);
    String findPendingInviteEmailByToken(String rawToken);
    InviteAcceptDto getInviteAcceptDetails(String rawToken, Integer viewerUserId);
    Integer acceptInvitation(String rawToken, Integer userId);
}
