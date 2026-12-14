package com.globalclassroom.mapper;

import com.globalclassroom.dto.UserLoginDto;
import com.globalclassroom.dto.UserRegisterDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.entity.UserRole;
import com.globalclassroom.model.LoginFormModel;
import com.globalclassroom.model.RegisterFormModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapper component responsible for transforming data between:
 *  - Form Model ➔ DTO (View / Controller layer)
 *  - DTO ➔ Entity (Service layer)
 *  - Entity ➔ Response DTO (Service layer)
 *
 * Mapper contains pure data transformation logic only and no business logic.
 */
@Component
public class UserMapper {

    /**
     * Maps RegisterFormModel (from View/Controller) to UserRegisterDto (for Service).
     */
    public UserRegisterDto toRegisterDto(RegisterFormModel formModel) {
        if (formModel == null) {
            return null;
        }
        return UserRegisterDto.builder()
                .fullName(formModel.getFullName())
                .email(formModel.getEmail())
                .password(formModel.getPassword())
                .confirmPassword(formModel.getConfirmPassword())
                .timezone(formModel.getTimezone())
                .build();
    }

    /**
     * Maps LoginFormModel (from View/Controller) to UserLoginDto (for Service).
     */
    public UserLoginDto toLoginDto(LoginFormModel formModel) {
        if (formModel == null) {
            return null;
        }
        return UserLoginDto.builder()
                .email(formModel.getEmail())
                .password(formModel.getPassword())
                .rememberMe(formModel.isRememberMe())
                .build();
    }

    /**
     * Maps UserRegisterDto to an unpersisted User Entity.
     * Note: Password hashing and role assignments are business rules handled by the Service layer.
     */
    public User toEntity(UserRegisterDto dto) {
        if (dto == null) {
            return null;
        }
        User user = new User();
        user.setFullName(dto.getFullName() != null ? dto.getFullName().trim() : null);
        user.setEmail(dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : null);
        return user;
    }

    /**
     * Maps a persisted User Entity to a safe UserResponseDto.
     * Passwords and sensitive data are strictly omitted.
     */
    public UserResponseDto toResponseDto(User entity) {
        if (entity == null) {
            return null;
        }

        UserResponseDto.UserResponseDtoBuilder builder = UserResponseDto.builder()
                .id(entity.getId())
                .fullName(entity.getFullName())
                .email(entity.getEmail())
                .profileImage(entity.getProfileImage())
                .accountStatus(entity.getAccountStatus());

        UserPreference preference = entity.getPreference();
        if (preference != null) {
            builder.timezone(preference.getTimezone())
                    .language(preference.getLanguage())
                    .dateFormat(preference.getDateFormat())
                    .timeFormat(preference.getTimeFormat());
        }

        List<String> roleNames = new ArrayList<>();
        if (entity.getUserRoles() != null) {
            for (UserRole userRole : entity.getUserRoles()) {
                if (userRole.getRole() != null && userRole.getRole().getRoleName() != null) {
                    roleNames.add(userRole.getRole().getRoleName().name());
                }
            }
        }
        builder.roles(roleNames);

        return builder.build();
    }
}
