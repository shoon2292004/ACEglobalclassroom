package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class AnnouncementFormModel {
    private long classroomId;
    private List<Integer> targetClassroomIds = new ArrayList<>();
    private String title;
    private String content;
    private String status; // "Published" or "Draft"
    private Boolean targetAllStudents = true;
    private List<Integer> recipientStudentIds = new ArrayList<>();
    private List<String> youtubeUrls = new ArrayList<>();
    private List<String> youtubeTitles = new ArrayList<>();
    private List<String> linkUrls = new ArrayList<>();
    private List<String> linkTitles = new ArrayList<>();
    private List<MultipartFile> files = new ArrayList<>();
}
