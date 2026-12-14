package com.globalclassroom.service;

import com.globalclassroom.dto.ChangePasswordDto;
import com.globalclassroom.dto.ForgotPasswordDto;
import com.globalclassroom.dto.NotificationPreferenceDto;
import com.globalclassroom.dto.ProfileFieldUpdateDto;
import com.globalclassroom.dto.ProfilePageDto;
import com.globalclassroom.dto.ResetPasswordDto;
import com.globalclassroom.entity.AccountStatus;
import com.globalclassroom.entity.PasswordResetToken;
import com.globalclassroom.entity.User;
import com.globalclassroom.entity.UserPreference;
import com.globalclassroom.mapper.ProfileMapper;
import com.globalclassroom.repository.PasswordResetTokenRepository;
import com.globalclassroom.repository.UserPreferenceRepository;
import com.globalclassroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Transactional
public class ProfileServiceImpl implements ProfileService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final ProfileMapper profileMapper;

    @Autowired
    public ProfileServiceImpl(UserRepository userRepository,
                              UserPreferenceRepository userPreferenceRepository,
                              PasswordResetTokenRepository passwordResetTokenRepository,
                              BCryptPasswordEncoder passwordEncoder,
                              EmailService emailService,
                              ProfileMapper profileMapper) {
        this.userRepository = userRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.profileMapper = profileMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfilePageDto getProfilePage(Integer userId) {
        User user = requireActiveUser(userId);
        user.getUserRoles().forEach(ur -> {
            if (ur.getRole() != null) ur.getRole().getRoleName();
        });
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        return profileMapper.toProfilePageDto(user, pref);
    }

    @Override
    public ProfilePageDto updateSingleField(Integer userId, ProfileFieldUpdateDto dto) {
        if (dto == null || dto.getField() == null || dto.getField().isBlank()) {
            throw new IllegalArgumentException("Field name is required.");
        }
        User user = requireActiveUser(userId);
        user.getUserRoles().forEach(ur -> {
            if (ur.getRole() != null) ur.getRole().getRoleName();
        });

        String field = dto.getField().trim();
        String rawValue = dto.getValue() != null ? dto.getValue().trim() : "";

        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);

        switch (field) {
            case "fullName" -> {
                if (rawValue.length() < 2 || rawValue.length() > 100) {
                    throw new IllegalArgumentException("Full name must be between 2 and 100 characters.");
                }
                user.setFullName(rawValue);
                userRepository.save(user);
            }
            case "bio" -> {
                if (rawValue.length() > 500) {
                    throw new IllegalArgumentException("Bio must not exceed 500 characters.");
                }
                user.setBio(rawValue.isEmpty() ? null : rawValue);
                userRepository.save(user);
            }
            case "phone" -> {
                if (rawValue.length() > 30) {
                    throw new IllegalArgumentException("Phone number must not exceed 30 characters.");
                }
                user.setPhone(rawValue.isEmpty() ? null : rawValue);
                userRepository.save(user);
            }
            case "timezone" -> {
                if (rawValue.isEmpty()) {
                    throw new IllegalArgumentException("Timezone cannot be empty.");
                }
                try {
                    ZoneId.of(rawValue);
                } catch (DateTimeException ex) {
                    throw new IllegalArgumentException("Invalid timezone selected.");
                }
                if (pref == null) {
                    pref = createDefaultPreference(user, rawValue);
                } else {
                    pref.setTimezone(rawValue);
                }
                pref = userPreferenceRepository.save(pref);
            }
            default -> throw new IllegalArgumentException("Unsupported profile field: " + field);
        }

        return profileMapper.toProfilePageDto(user, pref);
    }

    @Override
    public NotificationPreferenceDto updateNotificationPreferences(Integer userId, NotificationPreferenceDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Invalid notification preferences.");
        }
        User user = requireActiveUser(userId);
        UserPreference pref = userPreferenceRepository.findByUserId(userId).orElse(null);
        if (pref == null) {
            pref = createDefaultPreference(user, "Asia/Yangon");
        }
        pref.setNotify24h(dto.isNotify24h());
        pref.setNotify2h(dto.isNotify2h());
        pref.setNotify1h(dto.isNotify1h());
        pref.setNotifyOverdue(dto.isNotifyOverdue());
        pref = userPreferenceRepository.save(pref);
        return profileMapper.toPreferenceDto(pref);
    }

    @Override
    public void changePassword(Integer userId, ChangePasswordDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Password details are required.");
        }
        if (dto.getCurrentPassword() == null || dto.getCurrentPassword().isBlank()) {
            throw new IllegalArgumentException("Current password is required.");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match.");
        }

        User user = requireActiveUser(userId);
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void requestPasswordReset(ForgotPasswordDto dto) {
        String email = dto != null && dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
        if (userOpt.isEmpty() || userOpt.get().getAccountStatus() != AccountStatus.ACTIVE) {
            // Do not reveal account existence
            return;
        }

        User user = userOpt.get();
        passwordResetTokenRepository.invalidateActiveTokensForUser(user.getId());

        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setTokenHash(sha256Hex(rawToken));
        resetToken.setExpiresAtUtc(Instant.now().plus(Duration.ofMinutes(15)));
        resetToken.setUsed(false);
        passwordResetTokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), rawToken);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isResetTokenValid(String rawToken) {
        return getResetTokenRemainingSeconds(rawToken) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public long getResetTokenRemainingSeconds(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return 0L;
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByTokenHash(sha256Hex(rawToken.trim()));
        if (tokenOpt.isEmpty()) return 0L;
        PasswordResetToken t = tokenOpt.get();
        if (t.isUsed() || t.getExpiresAtUtc() == null) return 0L;
        long seconds = Duration.between(Instant.now(), t.getExpiresAtUtc()).getSeconds();
        return Math.max(0L, seconds);
    }

    @Override
    public void resetPassword(ResetPasswordDto dto) {
        if (dto == null || dto.getToken() == null || dto.getToken().isBlank()) {
            throw new IllegalArgumentException("Invalid or missing reset token.");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match.");
        }

        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(sha256Hex(dto.getToken().trim()))
                .orElseThrow(() -> new IllegalArgumentException("This reset link is invalid or has expired."));

        if (token.isUsed() || token.getExpiresAtUtc() == null || token.getExpiresAtUtc().isBefore(Instant.now())) {
            throw new IllegalArgumentException("This reset link is invalid or has expired.");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);
    }

    private User requireActiveUser(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Session expired. Please sign in again.");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found."));
    }

    private UserPreference createDefaultPreference(User user, String timezone) {
        UserPreference pref = new UserPreference();
        pref.setUser(user);
        pref.setTimezone(timezone != null ? timezone : "Asia/Yangon");
        pref.setLanguage("english");
        pref.setTimeFormat("12H");
        pref.setNotify24h(true);
        pref.setNotify2h(true);
        pref.setNotify1h(true);
        pref.setNotifyOverdue(true);
        return pref;
    }

    private String sha256Hex(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable.", ex);
        }
    }
}
