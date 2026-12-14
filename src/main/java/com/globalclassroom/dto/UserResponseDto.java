package com.globalclassroom.dto;

import com.globalclassroom.entity.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Safe Data Transfer Object returned from Service ➔ Controller ➔ View / Session.
 * Contains user identity and profile/preferences.
 * NEVER contains sensitive data such as passwords or password hashes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String fullName;
    private String email;
    private String profileImage;
    private AccountStatus accountStatus;

    // Preference attributes
    private String timezone;
    private String language;
    private String dateFormat;
    private String timeFormat;

    // Roles assigned to user
    @Builder.Default
    private List<String> roles = new ArrayList<>();
}
