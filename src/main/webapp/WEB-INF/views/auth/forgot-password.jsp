<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Forgot Password | ACE Global Classroom</title>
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
      <h1 class="auth-title">Reset your password</h1>
      <p class="auth-subtitle">
        <c:choose>
          <c:when test="${resetSent}">If an account exists for that email, reset instructions have been sent.</c:when>
          <c:otherwise>Enter your account email and we will send you a password reset link.</c:otherwise>
        </c:choose>
      </p>
    </header>

    <c:if test="${not empty errorMessage}">
      <div class="auth-alert" role="alert">
        <span><c:out value="${errorMessage}" /></span>
      </div>
    </c:if>

    <c:choose>
      <c:when test="${resetSent}">
        <div class="auth-info-banner" role="status">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" style="flex-shrink:0;margin-top:1px;color:#1a73e8;">
            <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
            <polyline points="22,6 12,13 2,6" />
          </svg>
          <div>
            If an account exists for
            <strong><c:out value="${sentEmail}" /></strong>, you will receive a reset link.
            The link is valid for 15 minutes.
          </div>
        </div>

        <form action="${pageContext.request.contextPath}/forgot-password" method="post" class="auth-secondary-actions">
          <input type="hidden" name="email" value="${fn:escapeXml(sentEmail)}" />
          <button type="submit" id="resend-reset-btn" class="btn-resend-cooldown" data-cooldown="60" disabled>
            Resend in 60s
          </button>
          <div class="auth-alt-link">
            <a href="${pageContext.request.contextPath}/forgot-password">Use a different email</a>
          </div>
        </form>
      </c:when>

      <c:otherwise>
        <form class="auth-form" action="${pageContext.request.contextPath}/forgot-password" method="post">
          <div class="form-group">
            <label class="form-label" for="forgot-email">Email Address</label>
            <div class="input-wrapper">
              <span class="input-icon-left" aria-hidden="true" style="display:inline-flex;align-items:center;">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="2" y="4" width="20" height="16" rx="2" />
                  <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
                </svg>
              </span>
              <input class="form-input" type="email" id="forgot-email" name="email"
                     value="${fn:escapeXml(email)}" placeholder="you@example.com" autocomplete="email" required autofocus />
            </div>
          </div>

          <button type="submit" class="btn-submit">Send Reset Link</button>
        </form>
      </c:otherwise>
    </c:choose>

    <footer class="auth-footer">
      Remember your password? <a href="${pageContext.request.contextPath}/login">Back to Sign In</a>
    </footer>
  </main>

  <script src="${pageContext.request.contextPath}/resources/js/auth.js?v=2"></script>
</body>
</html>
