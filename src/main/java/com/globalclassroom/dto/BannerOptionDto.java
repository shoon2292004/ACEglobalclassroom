package com.globalclassroom.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BannerOptionDto {
    private String fileName;
    private String label;
    private String url;
}
