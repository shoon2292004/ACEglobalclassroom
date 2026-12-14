package com.globalclassroom.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class ChangePasswordFormModel {
    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
}
