package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassroomReportBrandingFormModel {
    private String schoolName;
    private String schoolLogoData;
    private String educatorTitle;
    private String signatureData;
    private String certTemplate;
    private String certOrientation;
    private String certPrimaryColor;
    private String certAccentColor;
}
