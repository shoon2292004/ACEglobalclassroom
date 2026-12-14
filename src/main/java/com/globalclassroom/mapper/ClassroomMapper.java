package com.globalclassroom.mapper;

import com.globalclassroom.dto.BannerOptionDto;
import com.globalclassroom.dto.ClassroomAppearanceDto;
import com.globalclassroom.dto.ClassroomAppearanceSaveDto;
import com.globalclassroom.dto.ClassroomCardDto;
import com.globalclassroom.dto.ClassroomCreateDto;
import com.globalclassroom.dto.ClassroomEditDto;
import com.globalclassroom.dto.ClassroomStreamDto;
import com.globalclassroom.entity.Classroom;
import com.globalclassroom.entity.ClassroomMember;
import com.globalclassroom.entity.ClassroomMemberRole;
import com.globalclassroom.entity.User;
import com.globalclassroom.model.ClassroomAppearanceFormModel;
import com.globalclassroom.model.ClassroomCreateFormModel;
import com.globalclassroom.model.ClassroomEditFormModel;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

@Component
public class ClassroomMapper {

    public static final String UPLOADED_PREFIX = "UPLOADED:";
    public static final String PRESET_BANNER_PREFIX = "/resources/images/banners/";

    private static final String[] BANNER_THEMES = {
            "bg-banner-ocean",
            "bg-banner-teal",
            "bg-banner-indigo",
            "bg-banner-amber",
            "bg-banner-emerald",
            "bg-banner-rose",
            "bg-banner-plum",
            "bg-banner-slate"
    };

    private static final Set<String> ALLOWED_BANNER_THEMES = Set.of(
            "bg-banner-ocean",
            "bg-banner-teal",
            "bg-banner-indigo",
            "bg-banner-amber",
            "bg-banner-emerald",
            "bg-banner-rose",
            "bg-banner-plum",
            "bg-banner-slate",
            "bg-banner-blue"
    );

    // ----------------------------------------------------------------
    // FormModel -> DTO
    // ----------------------------------------------------------------

    public ClassroomCreateDto toCreateDto(ClassroomCreateFormModel form) {
        if (form == null) {
            return null;
        }
        ClassroomCreateDto dto = new ClassroomCreateDto();
        dto.setTitle(form.getTitle());
        dto.setSection(form.getSection());
        dto.setCourseCode(form.getCourseCode());
        dto.setBannerTheme(form.getBannerTheme());
        return dto;
    }

    public ClassroomEditDto toEditDto(ClassroomEditFormModel form) {
        if (form == null) {
            return null;
        }
        ClassroomEditDto dto = new ClassroomEditDto();
        dto.setClassroomId(form.getClassroomId());
        dto.setClassName(form.getClassName());
        dto.setSection(form.getSection());
        dto.setSubject(form.getSubject());
        dto.setRoom(form.getRoom());
        return dto;
    }

    public ClassroomAppearanceSaveDto toAppearanceSaveDto(ClassroomAppearanceFormModel form) {
        if (form == null) {
            return null;
        }
        ClassroomAppearanceSaveDto dto = new ClassroomAppearanceSaveDto();
        dto.setClassroomId(form.getClassroomId());
        dto.setBannerTheme(form.getBannerTheme());
        dto.setPresetImageUrl(form.getPresetImageUrl());
        dto.setBannerFile(form.getBannerFile());
        dto.setClearImage(form.isClearImage());
        return dto;
    }

    public ClassroomAppearanceDto toAppearanceSuccessDto(Classroom classroom) {
        if (classroom == null) {
            return null;
        }
        return new ClassroomAppearanceDto(
                classroom.getId(),
                resolveBannerTheme(classroom),
                resolvePublicBannerImageUrl(classroom),
                true
        );
    }

    public BannerOptionDto toBannerOptionDto(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        String cleanName = fileName.trim();
        int dotIdx = cleanName.lastIndexOf('.');
        String base = dotIdx > 0 ? cleanName.substring(0, dotIdx) : cleanName;
        if (base.toLowerCase(Locale.ROOT).startsWith("banner-")) {
            base = base.substring("banner-".length());
        }
        String[] parts = base.replace('_', ' ').replace('-', ' ').trim().split("\\s+");
        StringBuilder label = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) {
                if (label.length() > 0) label.append(' ');
                label.append(Character.toUpperCase(p.charAt(0)))
                     .append(p.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return new BannerOptionDto(
                cleanName,
                label.length() > 0 ? label.toString() : cleanName,
                PRESET_BANNER_PREFIX + cleanName
        );
    }

    // ----------------------------------------------------------------
    // DTO -> Entity
    // ----------------------------------------------------------------

    public Classroom toEntity(ClassroomCreateDto dto, User teacher, String classCode) {
        if (dto == null) {
            return null;
        }
        Classroom classroom = new Classroom();
        classroom.setClassName(dto.getTitle() != null ? dto.getTitle().trim() : null);
        classroom.setSection(dto.getSection() != null && !dto.getSection().isBlank() ? dto.getSection().trim() : null);
        classroom.setSubject(dto.getCourseCode() != null ? dto.getCourseCode().trim() : null);
        classroom.setClassCode(classCode);
        if (isValidBannerTheme(dto.getBannerTheme())) {
            classroom.setBannerTheme(normalizeBannerTheme(dto.getBannerTheme()));
        }
        classroom.setTeacher(teacher);
        return classroom;
    }

    public ClassroomMember toMemberEntity(Classroom classroom, User user, ClassroomMemberRole role) {
        ClassroomMember member = new ClassroomMember();
        member.setClassroom(classroom);
        member.setUser(user);
        member.setRole(role);
        member.setStatus("active");
        return member;
    }

    // ----------------------------------------------------------------
    // Entity -> DTO
    // ----------------------------------------------------------------

    public ClassroomStreamDto toStreamDto(Classroom c, ClassroomMemberRole memberRole) {
        if (c == null) {
            return null;
        }
        ClassroomStreamDto dto = new ClassroomStreamDto();
        dto.setId(c.getId());
        dto.setClassName(c.getClassName());
        dto.setSection(c.getSection());
        dto.setSubject(c.getSubject());
        dto.setClassCode(c.getClassCode());
        dto.setBannerTheme(resolveBannerTheme(c));
        dto.setBannerImageUrl(resolvePublicBannerImageUrl(c));

        if (c.getTeacher() != null) {
            dto.setTeacherId(c.getTeacher().getId());
            String fullName = c.getTeacher().getFullName();
            dto.setTeacherFullName(fullName);
            dto.setTeacherInitial(extractInitial(fullName));
        } else {
            dto.setTeacherFullName("Teacher");
            dto.setTeacherInitial("T");
        }

        if (memberRole != null) {
            dto.setCurrentMemberRole(memberRole.name());
            dto.setTeacherOrOwner(memberRole == ClassroomMemberRole.OWNER || memberRole == ClassroomMemberRole.TEACHER);
            dto.setStudent(memberRole == ClassroomMemberRole.STUDENT);
        }
        return dto;
    }

    public ClassroomCardDto toCardDto(Classroom c, String role, String memberRole, String subtitleText) {
        if (c == null) {
            return null;
        }
        return buildCardDto(c, role, memberRole, subtitleText);
    }

    public ClassroomCardDto toTeachingCardDto(ClassroomMember cm, long studentCount) {
        if (cm == null || cm.getClassroom() == null) {
            return null;
        }
        Classroom c = cm.getClassroom();
        String subtitle = studentCount + " Students Enrolled";
        String memberRole = cm.getRole() != null ? cm.getRole().name() : "OWNER";

        return buildCardDto(c, "teaching", memberRole, subtitle);
    }

    public ClassroomCardDto toEnrolledCardDto(ClassroomMember cm) {
        if (cm == null || cm.getClassroom() == null) {
            return null;
        }
        Classroom c = cm.getClassroom();
        String teacherName = (c.getTeacher() != null && c.getTeacher().getFullName() != null)
                ? c.getTeacher().getFullName()
                : "Teacher";

        return buildCardDto(c, "enrolled", "STUDENT", teacherName);
    }

    public boolean isValidBannerTheme(String theme) {
        return theme != null && ALLOWED_BANNER_THEMES.contains(theme.trim());
    }

    public String normalizeBannerTheme(String theme) {
        if (theme == null) {
            return BANNER_THEMES[0];
        }
        String trimmed = theme.trim();
        if ("bg-banner-blue".equals(trimmed)) {
            return "bg-banner-ocean";
        }
        return trimmed;
    }

    public String resolvePublicBannerImageUrl(Classroom c) {
        if (c == null || c.getBannerImageUrl() == null || c.getBannerImageUrl().isBlank()) {
            return null;
        }
        String raw = c.getBannerImageUrl().trim();
        if (raw.startsWith(UPLOADED_PREFIX)) {
            return "/classroom/api/banners/" + c.getId();
        }
        if (raw.startsWith(PRESET_BANNER_PREFIX) && !raw.contains("..")) {
            return raw;
        }
        return null;
    }

    private ClassroomCardDto buildCardDto(Classroom c, String role, String memberRole, String subtitleText) {
        return ClassroomCardDto.builder()
                .id(c.getId() != null ? c.getId().longValue() : null)
                .title(c.getClassName())
                .initials(computeInitials(c.getClassName()))
                .section(c.getSection() != null && !c.getSection().isBlank() ? c.getSection() : "General")
                .courseCode(c.getSubject() != null ? c.getSubject() : "")
                .classCode(c.getClassCode() != null ? c.getClassCode() : "")
                .bannerTheme(resolveBannerTheme(c))
                .bannerImageUrl(resolvePublicBannerImageUrl(c))
                .role(role)
                .memberRole(memberRole)
                .subtitleText(subtitleText)
                .build();
    }

    private String computeInitials(String title) {
        if (title == null || title.isBlank()) {
            return "GC";
        }
        String cleaned = title.trim();
        String[] words = cleaned.split("[\\s/\\-_]+");
        if (words.length >= 2 && !words[0].isEmpty() && !words[1].isEmpty()) {
            return ("" + words[0].charAt(0) + words[1].charAt(0)).toUpperCase();
        } else if (cleaned.length() >= 2) {
            return cleaned.substring(0, 2).toUpperCase();
        } else {
            return (cleaned.charAt(0) + "C").toUpperCase();
        }
    }

    private String extractInitial(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "U";
        }
        return name.trim().substring(0, 1).toUpperCase();
    }

    private String resolveBannerTheme(Classroom c) {
        if (c != null && isValidBannerTheme(c.getBannerTheme())) {
            return normalizeBannerTheme(c.getBannerTheme());
        }
        return resolveBannerTheme(c != null ? c.getId() : null);
    }

    private String resolveBannerTheme(Integer id) {
        if (id == null) {
            return BANNER_THEMES[0];
        }
        int index = Math.abs(id.hashCode()) % BANNER_THEMES.length;
        return BANNER_THEMES[index];
    }
}
