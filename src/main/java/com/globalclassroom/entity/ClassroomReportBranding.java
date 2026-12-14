package com.globalclassroom.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "classroom_report_branding")
@Getter @Setter @NoArgsConstructor
public class ClassroomReportBranding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false, unique = true)
    private Classroom classroom;

    @Column(name = "school_name", length = 255)
    private String schoolName;

    @Column(name = "school_logo_data", columnDefinition = "LONGTEXT")
    private String schoolLogoData;

    @Column(name = "educator_title", length = 150)
    private String educatorTitle;

    @Column(name = "signature_data", columnDefinition = "LONGTEXT")
    private String signatureData;

    @Column(name = "cert_template", length = 60)
    private String certTemplate;

    @Column(name = "cert_orientation", length = 15)
    private String certOrientation;

    @Column(name = "cert_primary_color", length = 20)
    private String certPrimaryColor;

    @Column(name = "cert_accent_color", length = 20)
    private String certAccentColor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "updated_at_utc", columnDefinition = "DATETIME(6)")
    private Instant updatedAtUtc;

    @PrePersist
    protected void onCreate() { updatedAtUtc = Instant.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAtUtc = Instant.now(); }
}
