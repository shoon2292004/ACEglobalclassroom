package com.globalclassroom.service;

import com.globalclassroom.entity.ClassroomMemberRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailServiceImpl.class.getName());

    private final JavaMailSender mailSender;
    private final String smtpUsername;
    private final String smtpPassword;
    private final String fromName;
    private final String appBaseUrl;

    @Autowired
    public EmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${mail.smtp.username:}") String smtpUsername,
            @Value("${mail.smtp.password:}") String smtpPassword,
            @Value("${mail.from.name:ACE Global Classroom}") String fromName,
            @Value("${app.base.url:http://localhost:8080/ACE_GlobalClassroom}") String appBaseUrl) {
        this.mailSender = mailSender;
        this.smtpUsername = smtpUsername != null ? smtpUsername.trim() : "";
        this.smtpPassword = smtpPassword != null ? smtpPassword.trim() : "";
        this.fromName = fromName != null && !fromName.isBlank() ? fromName.trim() : "ACE Global Classroom";
        this.appBaseUrl = appBaseUrl != null ? appBaseUrl.trim().replaceAll("/+$", "") : "http://localhost:8080/ACE_GlobalClassroom";
    }

    @Override
    @Async("mailTaskExecutor")
    public void sendInvitationEmail(String recipientEmail,
                                    String inviterName,
                                    String inviterEmail,
                                    String className,
                                    String section,
                                    ClassroomMemberRole invitedRole,
                                    String rawToken) {
        if (smtpUsername.isEmpty() || smtpUsername.contains("YOUR_GMAIL")
                || smtpPassword.isEmpty() || smtpPassword.contains("YOUR_16_CHAR_APP_PASSWORD")) {
            LOGGER.log(Level.WARNING, "Gmail SMTP is not configured; skipping invitation email to " + recipientEmail);
            return;
        }

        boolean isCoTeacher = invitedRole == ClassroomMemberRole.TEACHER;
        String safeClassName = className != null ? className : "Classroom";
        String safeInviterName = inviterName != null && !inviterName.isBlank() ? inviterName : "Teacher";
        String safeInviterEmail = inviterEmail != null ? inviterEmail : "";

        String subject = isCoTeacher
                ? "Invitation to co-teach: \"" + safeClassName + "\""
                : "Invitation to join: \"" + safeClassName + "\"";

        String encodedToken = URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        String acceptUrl = appBaseUrl + "/classroom/invite/accept?token=" + encodedToken;

        String htmlBody = buildInvitationHtml(
                isCoTeacher,
                safeInviterName,
                safeInviterEmail,
                safeClassName,
                section,
                acceptUrl,
                recipientEmail
        );

        sendMimeMessageQuietly(recipientEmail, safeInviterEmail, subject, htmlBody);
    }

    private void sendMimeMessageQuietly(String recipientEmail, String replyToEmail, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(smtpUsername, fromName);
            if (replyToEmail != null && !replyToEmail.isBlank()) {
                helper.setReplyTo(replyToEmail);
            }
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException | MailException | UnsupportedEncodingException ex) {
            LOGGER.log(Level.SEVERE, "Async invitation email dispatch failed for " + recipientEmail, ex);
        }
    }

    private String buildInvitationHtml(boolean isCoTeacher,
                                       String inviterName,
                                       String inviterEmail,
                                       String className,
                                       String section,
                                       String acceptUrl,
                                       String recipientEmail) {
        if (isCoTeacher) {
            return buildCoTeacherInvitationHtml(
                    inviterName, inviterEmail, className, section, acceptUrl, recipientEmail
            );
        }
        return buildStudentInvitationHtml(
                inviterName, inviterEmail, className, section, acceptUrl, recipientEmail
        );
    }

    private String buildCoTeacherInvitationHtml(String inviterName,
                                                String inviterEmail,
                                                String className,
                                                String section,
                                                String acceptUrl,
                                                String recipientEmail) {
        String sectionHtml = (section != null && !section.isBlank())
                ? "<p style=\"margin:6px 0 0;font-size:14px;color:#cbd5e1;font-weight:500;\">" + escapeHtml(section) + "</p>"
                : "";

        return "<!DOCTYPE html>"
                + "<html lang=\"en\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1.0\"></head>"
                + "<body style=\"margin:0;padding:0;background-color:#f1f5f9;font-family:'Segoe UI',Roboto,Arial,sans-serif;color:#ffffff;\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"background-color:#f1f5f9;padding:36px 16px;\">"
                + "<tr><td align=\"center\">"
                // Outer Deep Midnight Navy Card
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"max-width:520px;background-color:#0f172a;border-radius:18px;padding:20px;box-shadow:0 16px 36px rgba(15,23,42,0.22);\">"
                + "<tr><td>"
                // Outer Gold Hairline Frame
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"border:1px solid #c5a059;border-radius:12px;padding:6px;\">"
                + "<tr><td>"
                // Inner Hairline Frame
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"border:1px solid rgba(197,160,89,0.35);border-radius:8px;padding:30px 28px;text-align:center;\">"
                // Centered Brand
                + "<tr><td align=\"center\" style=\"padding-bottom:22px;\">"
                + "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" align=\"center\"><tr>"
                + "<td style=\"background-color:#b91c1c;border:1px solid rgba(255,255,255,0.28);color:#ffffff;font-weight:800;font-size:12px;letter-spacing:0.08em;padding:6px 10px;border-radius:8px;\">ACE</td>"
                + "<td style=\"padding-left:10px;font-size:16px;font-weight:700;letter-spacing:-0.01em;\">"
                + "<span style=\"color:#ffffff;\">Global</span> <span style=\"color:#93c5fd;\">Classroom</span>"
                + "</td>"
                + "</tr></table>"
                + "</td></tr>"
                // Tracked Label Between Thin Rules
                + "<tr><td style=\"padding-bottom:18px;\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\"><tr>"
                + "<td width=\"22%\" valign=\"middle\"><div style=\"height:1px;background-color:rgba(197,160,89,0.45);\"></div></td>"
                + "<td valign=\"middle\" align=\"center\" style=\"padding:0 10px;font-size:10px;font-weight:700;letter-spacing:0.16em;color:#e5c687;text-transform:uppercase;white-space:nowrap;\">WE INVITE YOU TO CO-TEACH</td>"
                + "<td width=\"22%\" valign=\"middle\"><div style=\"height:1px;background-color:rgba(197,160,89,0.45);\"></div></td>"
                + "</tr></table>"
                + "</td></tr>"
                // Bold Class Name & Section
                + "<tr><td align=\"center\" style=\"padding-bottom:14px;\">"
                + "<h1 style=\"margin:0;font-size:26px;line-height:1.25;font-weight:700;color:#ffffff;\">" + escapeHtml(className) + "</h1>"
                + sectionHtml
                + "</td></tr>"
                // Inviter Attribution
                + "<tr><td align=\"center\" style=\"padding-bottom:24px;\">"
                + "<p style=\"margin:0;font-size:13px;line-height:1.5;color:#94a3b8;\">"
                + "Invited by <strong style=\"color:#e2e8f0;\">" + escapeHtml(inviterName) + "</strong> (" + escapeHtml(inviterEmail) + ")"
                + "</p>"
                + "</td></tr>"
                // Refined CTA Button
                + "<tr><td align=\"center\" style=\"padding-bottom:20px;\">"
                + "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" align=\"center\"><tr>"
                + "<td style=\"border-radius:999px;background-color:#c5a059;background:linear-gradient(135deg,#d4b06a 0%,#b48b3e 100%);\">"
                + "<a href=\"" + escapeHtml(acceptUrl) + "\" style=\"display:inline-block;color:#0f172a;text-decoration:none;font-size:14px;font-weight:700;padding:13px 34px;border-radius:999px;\">Accept Invitation</a>"
                + "</td>"
                + "</tr></table>"
                + "</td></tr>"
                // Subtle Recipient Footer
                + "<tr><td align=\"center\">"
                + "<p style=\"margin:0;font-size:11px;line-height:1.5;color:#64748b;\">"
                + "Sent exclusively to <span style=\"color:#94a3b8;\">" + escapeHtml(recipientEmail) + "</span> &middot; Expires in 7 days"
                + "</p>"
                + "</td></tr>"
                + "</table>"
                + "</td></tr></table>"
                + "</td></tr></table>"
                + "</td></tr></table></body></html>";
    }

    private String buildStudentInvitationHtml(String inviterName,
                                              String inviterEmail,
                                              String className,
                                              String section,
                                              String acceptUrl,
                                              String recipientEmail) {
        String sectionHtml = (section != null && !section.isBlank())
                ? "<p style=\"margin:6px 0 0;font-size:14px;color:#475569;font-weight:500;\">" + escapeHtml(section) + "</p>"
                : "";

        return "<!DOCTYPE html>"
                + "<html lang=\"en\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1.0\"></head>"
                + "<body style=\"margin:0;padding:0;background-color:#f8fafc;font-family:'Segoe UI',Roboto,Arial,sans-serif;color:#0f172a;\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"background-color:#f8fafc;padding:36px 16px;\">"
                + "<tr><td align=\"center\">"
                // Crisp White Outer Card
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"max-width:490px;background-color:#ffffff;border:1px solid #cbd5e1;border-radius:16px;padding:12px;box-shadow:0 8px 24px rgba(15,23,42,0.06);\">"
                + "<tr><td>"
                // Single-Line Royal-Blue Ornamental Frame
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"border:1.5px solid #93c5fd;border-radius:10px;padding:28px 24px;text-align:center;\">"
                // Centered Brand
                + "<tr><td align=\"center\" style=\"padding-bottom:20px;\">"
                + "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" align=\"center\"><tr>"
                + "<td style=\"background-color:#b91c1c;color:#ffffff;font-weight:800;font-size:12px;letter-spacing:0.06em;padding:6px 10px;border-radius:8px;\">ACE</td>"
                + "<td style=\"padding-left:10px;font-size:17px;font-weight:700;letter-spacing:-0.01em;\">"
                + "<span style=\"color:#0f172a;\">Global</span> <span style=\"color:#2563eb;\">Classroom</span>"
                + "</td>"
                + "</tr></table>"
                + "</td></tr>"
                // Tracked Label Between Thin #dbeafe Rules
                + "<tr><td style=\"padding-bottom:18px;\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\"><tr>"
                + "<td width=\"22%\" valign=\"middle\"><div style=\"height:1px;background-color:#dbeafe;\"></div></td>"
                + "<td valign=\"middle\" align=\"center\" style=\"padding:0 10px;font-size:10px;font-weight:700;letter-spacing:0.14em;color:#2563eb;text-transform:uppercase;white-space:nowrap;\">YOU ARE INVITED TO JOIN</td>"
                + "<td width=\"22%\" valign=\"middle\"><div style=\"height:1px;background-color:#dbeafe;\"></div></td>"
                + "</tr></table>"
                + "</td></tr>"
                // Bold Class Name & Section
                + "<tr><td align=\"center\" style=\"padding-bottom:12px;\">"
                + "<h1 style=\"margin:0;font-size:24px;line-height:1.25;font-weight:700;color:#0f172a;\">" + escapeHtml(className) + "</h1>"
                + sectionHtml
                + "</td></tr>"
                // Inviter Attribution
                + "<tr><td align=\"center\" style=\"padding-bottom:22px;\">"
                + "<p style=\"margin:0;font-size:13px;line-height:1.5;color:#64748b;\">"
                + "Invited by <strong style=\"color:#334155;\">" + escapeHtml(inviterName) + "</strong> (" + escapeHtml(inviterEmail) + ")"
                + "</p>"
                + "</td></tr>"
                // Primary #2563eb Pill CTA Button
                + "<tr><td align=\"center\" style=\"padding-bottom:20px;\">"
                + "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" align=\"center\"><tr>"
                + "<td style=\"border-radius:999px;background-color:#2563eb;\">"
                + "<a href=\"" + escapeHtml(acceptUrl) + "\" style=\"display:inline-block;background-color:#2563eb;color:#ffffff;text-decoration:none;font-size:14px;font-weight:600;padding:12px 32px;border-radius:999px;\">Join Class</a>"
                + "</td>"
                + "</tr></table>"
                + "</td></tr>"
                // Clean Footer
                + "<tr><td align=\"center\">"
                + "<p style=\"margin:0;font-size:11.5px;line-height:1.5;color:#64748b;\">"
                + "Sent to <strong style=\"color:#334155;\">" + escapeHtml(recipientEmail) + "</strong> &middot; Expires in 7 days"
                + "</p>"
                + "</td></tr>"
                + "</table>"
                + "</td></tr></table>"
                + "</td></tr></table></body></html>";
    }

    @Override
    @Async("mailTaskExecutor")
    public void sendPasswordResetEmail(String recipientEmail, String recipientName, String rawToken) {
        if (smtpUsername.isEmpty() || smtpUsername.contains("YOUR_GMAIL")
                || smtpPassword.isEmpty() || smtpPassword.contains("YOUR_16_CHAR_APP_PASSWORD")) {
            LOGGER.log(Level.WARNING, "Gmail SMTP is not configured; skipping password reset email to " + recipientEmail);
            return;
        }

        String safeName = recipientName != null && !recipientName.isBlank() ? recipientName : "User";
        String encodedToken = URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
        String resetUrl = appBaseUrl + "/reset-password?token=" + encodedToken;
        String subject = "Reset your ACE Global Classroom password";

        String htmlBody = "<!DOCTYPE html>"
                + "<html lang=\"en\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1.0\"></head>"
                + "<body style=\"margin:0;padding:0;background-color:#f8fafc;font-family:'Segoe UI',Roboto,Arial,sans-serif;color:#0f172a;\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"background-color:#f8fafc;padding:36px 16px;\">"
                + "<tr><td align=\"center\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"max-width:480px;background-color:#ffffff;border:1px solid #cbd5e1;border-radius:16px;padding:12px;\">"
                + "<tr><td>"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"border:1.5px solid #93c5fd;border-radius:10px;padding:28px 24px;text-align:center;\">"
                + "<tr><td align=\"center\" style=\"padding-bottom:18px;\">"
                + "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" align=\"center\"><tr>"
                + "<td style=\"background-color:#b91c1c;color:#ffffff;font-weight:800;font-size:12px;letter-spacing:0.06em;padding:6px 10px;border-radius:8px;\">ACE</td>"
                + "<td style=\"padding-left:10px;font-size:17px;font-weight:700;\"><span style=\"color:#0f172a;\">Global</span> <span style=\"color:#2563eb;\">Classroom</span></td>"
                + "</tr></table>"
                + "</td></tr>"
                + "<tr><td align=\"center\" style=\"padding-bottom:12px;\">"
                + "<h1 style=\"margin:0;font-size:21px;font-weight:700;color:#0f172a;\">Reset your password</h1>"
                + "</td></tr>"
                + "<tr><td align=\"center\" style=\"padding-bottom:22px;\">"
                + "<p style=\"margin:0;font-size:14px;line-height:1.55;color:#475569;\">Hi <strong style=\"color:#0f172a;\">" + escapeHtml(safeName) + "</strong>, click the button below to set a new password for your account. This link expires in 15 minutes and can only be used once.</p>"
                + "</td></tr>"
                + "<tr><td align=\"center\" style=\"padding-bottom:20px;\">"
                + "<a href=\"" + escapeHtml(resetUrl) + "\" style=\"display:inline-block;background-color:#2563eb;color:#ffffff;text-decoration:none;font-size:14px;font-weight:600;padding:12px 30px;border-radius:999px;\">Reset Password</a>"
                + "</td></tr>"
                + "<tr><td align=\"center\">"
                + "<p style=\"margin:0;font-size:11.5px;color:#64748b;\">If you did not request a password reset, you can safely ignore this email.</p>"
                + "</td></tr>"
                + "</table></td></tr></table></td></tr></table></body></html>";

        sendMimeMessageQuietly(recipientEmail, null, subject, htmlBody);
    }

    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
