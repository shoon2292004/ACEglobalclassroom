package com.globalclassroom.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pure business Data Transfer Object for user registration (Controller ➔ Service).
 * Decoupled from UI validation frameworks and JPA entities.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegisterDto {

    private String fullName;
    private String email;
    private String password;
    private String confirmPassword;
    private String timezone;
}
