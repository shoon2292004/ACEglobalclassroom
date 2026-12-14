package com.globalclassroom.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ApiStatusDto {
    private boolean success;
    private String message;
    private String error;

    public static ApiStatusDto ok() {
        return new ApiStatusDto(true, null, null);
    }

    public static ApiStatusDto ok(String message) {
        return new ApiStatusDto(true, message, null);
    }

    public static ApiStatusDto error(String error) {
        return new ApiStatusDto(false, null, error);
    }
}
