package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ClassCodeResetDto {

    private boolean success;
    private String classCode;
    private String message;

    public static ClassCodeResetDto ok(String classCode) {
        ClassCodeResetDto dto = new ClassCodeResetDto();
        dto.setSuccess(true);
        dto.setClassCode(classCode);
        dto.setMessage("Class code reset successfully.");
        return dto;
    }
}
