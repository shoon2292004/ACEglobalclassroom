package com.globalclassroom.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class ProfilePageDto {
    private Integer userId;
    private String fullName;
    private String email;
    private String initials;
    private String bio;
    private String phone;
    private List<String> roles;
    private String timezone;
    private String memberSinceFormatted;
    private boolean notify24h;
    private boolean notify2h;
    private boolean notify1h;
    private boolean notifyOverdue;
}
