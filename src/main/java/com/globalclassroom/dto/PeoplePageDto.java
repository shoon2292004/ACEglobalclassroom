package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class PeoplePageDto {
    private ClassroomStreamDto classroom;
    private List<PersonMemberDto> teachers = new ArrayList<>();
    private List<PersonMemberDto> students = new ArrayList<>();
    private List<PendingInvitationDto> pendingTeacherInvitations = new ArrayList<>();
    private List<PendingInvitationDto> pendingStudentInvitations = new ArrayList<>();
    private int teacherCount;
    private int studentCount;
    private Integer currentUserId;
    private boolean owner;
    private boolean coTeacher;
    private boolean teacherOrOwner;
    private boolean student;
    private String sortBy;
}
