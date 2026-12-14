<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>500 | ACE Global Classroom</title>
  <link rel="icon" href="data:,">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <style>
    body { margin: 0; min-height: 100vh; background: #f8fafc; font-family: 'Segoe UI', Roboto, Arial, sans-serif; color: #0f172a; display: flex; align-items: center; justify-content: center; padding: 24px; }
    .err-card { width: 100%; max-width: 460px; background: #ffffff; border: 1px solid #e2e8f0; border-radius: 18px; padding: 36px 28px; text-align: center; box-shadow: 0 12px 32px rgba(15, 23, 42, 0.08); }
    .err-brand { display: inline-flex; align-items: center; gap: 10px; margin-bottom: 22px; }
    .err-badge { background: #b91c1c; color: #ffffff; font-weight: 800; font-size: 13px; letter-spacing: 0.06em; padding: 6px 10px; border-radius: 8px; }
    .err-brand-name { font-size: 1.05rem; font-weight: 700; color: #0f172a; }
    .err-brand-name span { color: #1a73e8; }
    .err-code { display: inline-block; padding: 4px 12px; border-radius: 999px; background: #fffbeb; color: #b45309; font-size: 0.78rem; font-weight: 700; letter-spacing: 0.06em; margin-bottom: 12px; }
    .err-title { margin: 0 0 10px; font-size: 1.45rem; font-weight: 700; color: #0f172a; }
    .err-desc { margin: 0 0 24px; font-size: 0.92rem; line-height: 1.55; color: #475569; }
    .err-btn { display: inline-block; padding: 11px 26px; border-radius: 999px; background: #1a73e8; color: #ffffff; font-size: 0.9rem; font-weight: 600; text-decoration: none; }
    .err-btn:hover { background: #1557b0; }
  </style>
</head>
<body>
  <main class="err-card">
    <div class="err-brand">
      <span class="err-badge">ACE</span>
      <span class="err-brand-name">Global <span>Classroom</span></span>
    </div>
    <div><span class="err-code">ERROR ${empty errorCode ? 500 : errorCode}</span></div>
    <h1 class="err-title"><c:out value="${empty errorTitle ? 'Something Went Wrong' : errorTitle}" /></h1>
    <p class="err-desc"><c:out value="${empty errorMessage ? 'An unexpected error occurred. Please try again or return to your dashboard.' : errorMessage}" /></p>
    <a href="${pageContext.request.contextPath}/dashboard" class="err-btn">Back to Dashboard</a>
  </main>
</body>
</html>
