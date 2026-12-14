package com.globalclassroom.service;

import com.globalclassroom.dto.UserLoginDto;
import com.globalclassroom.dto.UserRegisterDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.entity.AccountStatus;
import com.globalclassroom.entity.RoleName;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.entity.UserRole;
import com.globalclassroom.exception.AuthenticationException;
import com.globalclassroom.exception.EmailAlreadyExistsException;
import com.globalclassroom.mapper.UserMapper;
import com.globalclassroom.repository.RoleRepository;
import com.globalclassroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_TIMEZONE = "UTC";
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           BCryptPasswordEncoder passwordEncoder,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponseDto authenticate(UserLoginDto request) {
        if (request == null) {
            throw new AuthenticationException("Login details are required.");
        }
        return authenticate(request.getEmail(), request.getPassword());
    }

    @Override
    public UserResponseDto authenticate(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new AuthenticationException("Email and password are required.");
        }

        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password."));

        if (!matchesPassword(rawPassword, user.getPassword())) {
            throw new AuthenticationException("Invalid email or password.");
        }

        if (user.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new AuthenticationException("Your account has been suspended.");
        }
        if (user.getAccountStatus() == AccountStatus.DISABLED) {
            throw new AuthenticationException("Your account has been disabled. Please contact support.");
        }

        return userMapper.toResponseDto(user);
    }

    @Override
    @Transactional
    public UserResponseDto register(UserRegisterDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Registration details are required.");
        }

        String fullName = request.getFullName() == null ? "" : request.getFullName().trim();
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();

        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.length() > 100) {
            throw new IllegalArgumentException("Full name must not exceed 100 characters.");
        }
        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyExistsException("An account with this email already exists.");
        }

        // Map DTO to User entity via UserMapper
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(password));
        user.setAccountStatus(AccountStatus.ACTIVE);

        roleRepository.findByRoleName(RoleName.USER).ifPresent(role -> {
            UserRole userRole = new UserRole();
            userRole.setUser(user);
            userRole.setRole(role);
            user.getUserRoles().add(userRole);
        });

        UserPreference preference = new UserPreference();
        preference.setUser(user);
        preference.setTimezone(resolveValidTimezone(request.getTimezone()));
        preference.setLanguage("english");
        preference.setDateFormat("MM/dd/yyyy");
        preference.setTimeFormat("12H");
        preference.setNotify24h(true);
        preference.setNotify2h(true);
        preference.setNotify1h(true);
        preference.setNotifyOverdue(true);
        user.setPreference(preference);

        User savedUser = userRepository.save(user);
        return userMapper.toResponseDto(savedUser);
    }

    private String resolveValidTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return DEFAULT_TIMEZONE;
        }
        try {
            return ZoneId.of(timezone.trim()).getId();
        } catch (DateTimeException ex) {
            return DEFAULT_TIMEZONE;
        }
    }

    private boolean matchesPassword(String rawPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        // Temporary fallback for legacy/test accounts with plain-text passwords
        return rawPassword.equals(storedPassword);
    }
}
