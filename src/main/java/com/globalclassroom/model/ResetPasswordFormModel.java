package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ResetPasswordFormModel {
    private String token;
    private String newPassword;
    private String confirmPassword;
}
