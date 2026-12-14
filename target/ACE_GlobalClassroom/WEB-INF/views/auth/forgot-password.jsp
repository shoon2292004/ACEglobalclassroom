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
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/auth.css">
</head>
<body class="auth-page">
  <main class="auth-card">
    <header class="auth-header">
      <div class="auth-brand">
        <div class="brand-icon-box ace-nav-badge">
          <span class="ace-nav-monogram">ACE</span>
        </div>
        <div class="brand-text">
          <span>Global</span> <span class="brand-text-primary">Classroom</span>
        </div>
      </div>
      <h1 class="auth-title">Reset your password</h1>
      <p class="auth-subtitle">Enter your account email and we will send you a password reset link.</p>
    </header>

    <c:if test="${not empty errorMessage}">
      <div class="auth-alert" role="alert">
        <span><c:out value="${errorMessage}" /></span>
      </div>
    </c:if>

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

    <footer class="auth-footer">
      Remember your password? <a href="${pageContext.request.contextPath}/login">Back to Sign In</a>
    </footer>
  </main>
</body>
</html>
