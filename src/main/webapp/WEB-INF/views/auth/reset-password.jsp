<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Set New Password | ACE Global Classroom</title>
  <link rel="icon" href="data:,">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/auth.css?v=2">
</head>
<body class="auth-page">
  <main class="auth-card">
    <header class="auth-header">
      <div class="auth-logo-badge">
        <span class="ace-monogram">ACE</span>
      </div>
      <h1 class="auth-title">Set a new password</h1>
      <p class="auth-subtitle">Choose a strong password of at least 8 characters.</p>
      <c:if test="${tokenValid}">
        <div id="reset-expiry-pill" class="reset-expiry-pill" data-remaining-seconds="${remainingSeconds}">
          Expires in <span id="reset-expiry-time">--:--</span>
        </div>
      </c:if>
    </header>

    <c:if test="${not empty errorMessage}">
      <div class="auth-alert" role="alert">
        <span><c:out value="${errorMessage}" /></span>
      </div>
    </c:if>

    <div id="reset-expired-card" class="${tokenValid ? 'hidden' : ''}">
      <div class="auth-alert" role="alert" style="flex-direction:column;gap:6px;">
        <strong style="font-size:0.95rem;">Reset Link Expired</strong>
        <span>For your security, password reset links expire after 15 minutes and can only be used once. Please request a new link to continue.</span>
      </div>
      <a href="${pageContext.request.contextPath}/forgot-password" class="btn-request-new">Request a New Link</a>
      <footer class="auth-footer" style="margin-top:14px;">
        <a href="${pageContext.request.contextPath}/login">Back to Sign In</a>
      </footer>
    </div>

    <c:if test="${tokenValid}">
      <form id="reset-password-form" class="auth-form" action="${pageContext.request.contextPath}/reset-password" method="post">
        <input type="hidden" name="token" value="${fn:escapeXml(token)}" />

        <div class="form-group">
          <label class="form-label" for="reset-new-password">New Password</label>
          <div class="input-wrapper">
            <span class="input-icon-left" aria-hidden="true" style="display:inline-flex;align-items:center;">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </span>
            <input class="form-input has-right-toggle" type="password" id="reset-new-password"
                   name="newPassword" minlength="8" placeholder="Minimum 8 characters" required autofocus />
            <button type="button" class="password-toggle-btn" data-toggle-password="reset-new-password" aria-label="Show password">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
            </button>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label" for="reset-confirm-password">Confirm New Password</label>
          <div class="input-wrapper">
            <span class="input-icon-left" aria-hidden="true" style="display:inline-flex;align-items:center;">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </span>
            <input class="form-input has-right-toggle" type="password" id="reset-confirm-password"
                   name="confirmPassword" minlength="8" placeholder="Re-enter password" required />
            <button type="button" class="password-toggle-btn" data-toggle-password="reset-confirm-password" aria-label="Show password">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
            </button>
          </div>
        </div>

        <button type="submit" class="btn-submit">Update Password</button>
      </form>
    </c:if>
  </main>

  <script src="${pageContext.request.contextPath}/resources/js/auth.js?v=2"></script>
</body>
</html>
