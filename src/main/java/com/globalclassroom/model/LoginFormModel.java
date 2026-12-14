package com.globalclassroom.model;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Form backing model for the User Login page (View ➔ Controller).
 * Captures email, password, and rememberMe flag.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginFormModel {

    @NotBlank(message = "Email address is required.")
    @Email(message = "Please enter a valid email address.")
    private String email;

    @NotBlank(message = "Password is required.")
    private String password;

    private boolean rememberMe;
}
