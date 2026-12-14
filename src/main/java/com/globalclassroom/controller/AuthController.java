package com.globalclassroom.controller;

import com.globalclassroom.dto.ForgotPasswordDto;
import com.globalclassroom.dto.ResetPasswordDto;
import com.globalclassroom.dto.UserLoginDto;
import com.globalclassroom.dto.UserRegisterDto;
import com.globalclassroom.dto.UserResponseDto;
import com.globalclassroom.exception.AuthenticationException;
import com.globalclassroom.exception.EmailAlreadyExistsException;
import com.globalclassroom.mapper.ProfileMapper;
import com.globalclassroom.mapper.UserMapper;
import com.globalclassroom.model.ForgotPasswordFormModel;
import com.globalclassroom.model.LoginFormModel;
import com.globalclassroom.model.RegisterFormModel;
import com.globalclassroom.model.ResetPasswordFormModel;
import com.globalclassroom.service.AuthService;
import com.globalclassroom.service.ProfileService;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private static final int SEVEN_DAYS_SECONDS = 7 * 24 * 60 * 60;

    private final AuthService authService;
    private final ProfileService profileService;
    private final UserMapper userMapper;
    private final ProfileMapper profileMapper;

    @Autowired
    public AuthController(AuthService authService,
                          ProfileService profileService,
                          UserMapper userMapper,
                          ProfileMapper profileMapper) {
        this.authService = authService;
        this.profileService = profileService;
        this.userMapper = userMapper;
        this.profileMapper = profileMapper;
    }

    @GetMapping({"/", "/login"})
    public String showLoginPage(HttpSession session, Model model) {
        if (session != null && session.getAttribute("loggedInUser") != null) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginFormModel());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("loginForm") LoginFormModel loginForm,
            BindingResult bindingResult,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().get(0).getDefaultMessage();
            model.addAttribute("errorMessage", message);
            model.addAttribute("email", loginForm.getEmail());
            model.addAttribute("rememberMe", loginForm.isRememberMe());
            return "auth/login";
        }

        try {
            // View Form Model ➔ UserLoginDto ➔ AuthService
            UserLoginDto loginDto = userMapper.toLoginDto(loginForm);
            UserResponseDto user = authService.authenticate(loginDto);

            // Prevent session fixation by invalidating any existing session (preserve safe invite redirect)
            HttpSession oldSession = request.getSession(false);
            String pendingRedirectUrl = extractSafePendingRedirect(oldSession);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("loggedInUser", user);

            if (user.getTimezone() != null) {
                newSession.setAttribute("userTimezone", user.getTimezone());
                newSession.setAttribute("userTheme", "light");
            }

            String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
            if (loginForm.isRememberMe()) {
                newSession.setMaxInactiveInterval(SEVEN_DAYS_SECONDS);
                Cookie rememberCookie = new Cookie("rememberedEmail", user.getEmail());
                rememberCookie.setHttpOnly(true);
                rememberCookie.setMaxAge(SEVEN_DAYS_SECONDS);
                rememberCookie.setPath(cookiePath);
                response.addCookie(rememberCookie);
            } else {
                Cookie clearCookie = new Cookie("rememberedEmail", "");
                clearCookie.setHttpOnly(true);
                clearCookie.setMaxAge(0);
                clearCookie.setPath(cookiePath);
                response.addCookie(clearCookie);
            }

            if (pendingRedirectUrl != null) {
                return "redirect:" + pendingRedirectUrl;
            }
            return "redirect:/dashboard";
        } catch (AuthenticationException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("email", loginForm.getEmail());
            model.addAttribute("rememberMe", loginForm.isRememberMe());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String showRegisterPage(HttpSession session, Model model) {
        if (session != null && session.getAttribute("loggedInUser") != null) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterFormModel());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegistration(
            @Valid @ModelAttribute("registerForm") RegisterFormModel registerForm,
            BindingResult bindingResult,
            HttpServletRequest request,
            Model model) {

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().get(0).getDefaultMessage();
            model.addAttribute("errorMessage", message);
            model.addAttribute("fullName", registerForm.getFullName());
            model.addAttribute("email", registerForm.getEmail());
            return "auth/register";
        }

        try {
            // View Form Model ➔ UserRegisterDto ➔ AuthService
            UserRegisterDto registerDto = userMapper.toRegisterDto(registerForm);
            UserResponseDto user = authService.register(registerDto);

            HttpSession oldSession = request.getSession(false);
            String pendingRedirectUrl = extractSafePendingRedirect(oldSession);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("loggedInUser", user);
            if (user.getTimezone() != null) {
                newSession.setAttribute("userTimezone", user.getTimezone());
                newSession.setAttribute("userTheme", "light");
            }

            if (pendingRedirectUrl != null) {
                return "redirect:" + pendingRedirectUrl;
            }
            return "redirect:/dashboard";
        } catch (EmailAlreadyExistsException | IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("fullName", registerForm.getFullName());
            model.addAttribute("email", registerForm.getEmail());
            return "auth/register";
        }
    }

    @RequestMapping(value = "/logout", method = {RequestMethod.GET, RequestMethod.POST})
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage(Model model) {
        if (!model.containsAttribute("forgotForm")) {
            model.addAttribute("forgotForm", new ForgotPasswordFormModel());
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@ModelAttribute("forgotForm") ForgotPasswordFormModel form,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        String cleanEmail = form != null && form.getEmail() != null ? form.getEmail().trim().toLowerCase() : "";
        try {
            ForgotPasswordDto dto = profileMapper.toForgotPasswordDto(form);
            profileService.requestPasswordReset(dto);
            redirectAttributes.addFlashAttribute("resetSent", true);
            redirectAttributes.addFlashAttribute("sentEmail", cleanEmail);
            return "redirect:/forgot-password";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("email", cleanEmail);
            return "auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam(value = "token", required = false) String token, Model model) {
        long remainingSeconds = profileService.getResetTokenRemainingSeconds(token);
        model.addAttribute("tokenValid", remainingSeconds > 0);
        model.addAttribute("remainingSeconds", remainingSeconds);
        model.addAttribute("token", token != null ? token : "");
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@ModelAttribute ResetPasswordFormModel form,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        String rawToken = form != null ? form.getToken() : "";
        try {
            ResetPasswordDto dto = profileMapper.toResetPasswordDto(form);
            profileService.resetPassword(dto);
            redirectAttributes.addFlashAttribute("infoMessage",
                    "Your password has been reset. You can now sign in.");
            return "redirect:/login";
        } catch (Exception ex) {
            long remainingSeconds = profileService.getResetTokenRemainingSeconds(rawToken);
            model.addAttribute("tokenValid", remainingSeconds > 0);
            model.addAttribute("remainingSeconds", remainingSeconds);
            model.addAttribute("token", rawToken);
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/reset-password";
        }
    }

    private String extractSafePendingRedirect(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object raw = session.getAttribute("pendingRedirectUrl");
        if (raw instanceof String target && target.startsWith("/classroom/invite/accept")) {
            return target;
        }
        return null;
    }
}
