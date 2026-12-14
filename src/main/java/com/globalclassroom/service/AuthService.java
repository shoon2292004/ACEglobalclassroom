package com.globalclassroom.service;

import com.globalclassroom.dto.UserLoginDto;
import com.globalclassroom.dto.UserRegisterDto;
import com.globalclassroom.dto.UserResponseDto;

public interface AuthService {

    /**
     * Authenticates a user using UserLoginDto credentials.
     *
     * @param request login credentials DTO
     * @return safe UserResponseDto containing authenticated user profile
     * @throws com.globalclassroom.exception.AuthenticationException if credentials are invalid or account is not ACTIVE
     */
    UserResponseDto authenticate(UserLoginDto request);

    /**
     * Authenticates a user by email and raw password.
     *
     * @param email user email
     * @param rawPassword plain text password
     * @return safe UserResponseDto containing authenticated user profile
     * @throws com.globalclassroom.exception.AuthenticationException if credentials are invalid or account is not ACTIVE
     */
    UserResponseDto authenticate(String email, String rawPassword);

    /**
     * Registers a new user from UserRegisterDto and creates their default UserPreference record.
     *
     * @param request registration details DTO
     * @return safe UserResponseDto containing newly created user profile
     * @throws com.globalclassroom.exception.EmailAlreadyExistsException if email is already registered
     * @throws IllegalArgumentException if validation fails
     */
    UserResponseDto register(UserRegisterDto request);
}
