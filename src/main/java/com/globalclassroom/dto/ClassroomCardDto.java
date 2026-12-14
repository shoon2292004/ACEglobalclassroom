package com.globalclassroom.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Data Transfer Object representing a classroom card for Dashboard and Sidebar views.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassroomCardDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Classroom primary key ID */
    private Long id;

    /** Class name / title */
    private String title;

    /** 2-letter uppercase abbreviation for sidebar badges (e.g. "UI", "JW") */
    private String initials;

    /** Section name (e.g. "Section A · Fall 2026") */
    private String section;

    /** Subject / Course Code (e.g. "CS-312") */
    private String courseCode;
    
    private String classCode;

    /** CSS background banner class (e.g. "bg-banner-ocean", "bg-banner-teal") */
    private String bannerTheme;

    /** Resolved relative banner image URL (preset or /classroom/api/banners/{id}) */
    private String bannerImageUrl;

    /** User category role: "teaching" or "enrolled" */
    private String role;

    /** Specific member role: "OWNER", "TEACHER", or "STUDENT" for UI badges */
    private String memberRole;

    /**
     * Subtitle text on the card banner:
     * - Teaching: "<count> Students Enrolled"
     * - Enrolled: Primary instructor/owner full name
     */
    private String subtitleText;
}
