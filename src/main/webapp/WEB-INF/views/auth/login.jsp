<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Sign In | Global Classroom</title>
<link rel="icon" href="data:,">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/theme.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/auth.css">
</head>
<body class="auth-page">
	<main class="auth-card">
		<header class="auth-header">
			<div class="auth-logo-badge">
				<span class="ace-monogram">ACE</span>
			</div>
			<h1 class="auth-title">
				 Global Classroom
			</h1>
			<p class="auth-subtitle">Sign in to access your classes and
				assignments</p>
		</header>

		<c:if test="${not empty infoMessage or not empty sessionScope.pendingInviteEmail}">
			<div class="auth-info-banner" role="status">
				<svg width="20" height="20" viewBox="0 0 24 24" fill="none"
					stroke="currentColor" stroke-width="2" stroke-linecap="round"
					stroke-linejoin="round" aria-hidden="true" style="flex-shrink:0;margin-top:1px;color:#1a73e8;">
					<path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
					<polyline points="22,6 12,13 2,6" />
				</svg>
				<div>
					<c:choose>
						<c:when test="${not empty infoMessage}">
							<span><c:out value="${infoMessage}" /></span>
						</c:when>
						<c:otherwise>
							<span>Please sign in to accept your classroom invitation.</span>
						</c:otherwise>
					</c:choose>
					<c:if test="${not empty sessionScope.pendingInviteEmail}">
						<div style="margin-top: 4px;">
							Invited email: <strong><c:out value="${sessionScope.pendingInviteEmail}" /></strong>.
							New here? <a href="${pageContext.request.contextPath}/register">Create an account</a> to accept automatically.
						</div>
					</c:if>
				</div>
			</div>
		</c:if>

		<c:if test="${not empty errorMessage}">
			<div class="auth-alert" role="alert">
				<svg width="20" height="20" viewBox="0 0 24 24" fill="none"
					stroke="currentColor" stroke-width="2" stroke-linecap="round"
					stroke-linejoin="round" aria-hidden="true">
                    <circle cx="12" cy="12" r="10" />
					<line x1="12" y1="8" x2="12" y2="12" />
					<line x1="12" y1="16" x2="12.01" y2="16" />
                </svg>
				<span><c:out value="${errorMessage}" /></span>
			</div>
		</c:if>

		<c:set var="prefilledEmail"
			value="${not empty email ? email : (not empty sessionScope.pendingInviteEmail ? sessionScope.pendingInviteEmail : cookie.rememberedEmail.value)}" />

		<form class="auth-form"
			action="${pageContext.request.contextPath}/login" method="post">
			<div class="form-group">
				<label class="form-label" for="email">Email Address</label>
				<div class="input-wrapper">
					<span class="input-icon-left" aria-hidden="true"
						style="display: inline-flex; align-items: center;"> <svg
							width="18" height="18" viewBox="0 0 24 24" fill="none"
							stroke="currentColor" stroke-width="2" stroke-linecap="round"
							stroke-linejoin="round">
                            <rect x="2" y="4" width="20" height="16"
								rx="2" />
							<path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
                        </svg>
					</span> <input class="form-input" type="email" id="email" name="email"
						value="${fn:escapeXml(prefilledEmail)}"
						placeholder="you@example.com" autocomplete="email" required
						autofocus />
				</div>
			</div>

			<div class="form-group">
				<label class="form-label" for="password">Password</label>
				<div class="input-wrapper">
					<span class="input-icon-left" aria-hidden="true"
						style="display: inline-flex; align-items: center;"> <svg
							width="18" height="18" viewBox="0 0 24 24" fill="none"
							stroke="currentColor" stroke-width="2" stroke-linecap="round"
							stroke-linejoin="round">
                            <rect x="3" y="11" width="18" height="11"
								rx="2" ry="2" />
							<path d="M7 11V7a5 5 0 0 1 10 0v4" />
                        </svg>
					</span> <input class="form-input has-right-toggle" type="password"
						id="password" name="password" placeholder="Enter your password"
						autocomplete="current-password" required />
					<button type="button" class="password-toggle-btn"
						data-toggle-password="password" aria-label="Show password">
						<svg width="20" height="20" viewBox="0 0 24 24" fill="none"
							stroke="currentColor" stroke-width="2" stroke-linecap="round"
							stroke-linejoin="round" aria-hidden="true">
                            <path
								d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
							<circle cx="12" cy="12" r="3" />
                        </svg>
					</button>
				</div>
			</div>

			<div class="auth-options">
				<label class="remember-label" for="rememberMe"> <input
					class="remember-checkbox" type="checkbox" id="rememberMe"
					name="rememberMe" value="true"
					<c:if test="${not empty cookie.rememberedEmail.value or rememberMe}">checked</c:if> />
					<span>Remember me</span>
				</label> <a class="forgot-link"
					href="${pageContext.request.contextPath}/forgot-password">Forgot
					password?</a>
			</div>

			<button type="submit" class="btn-submit">Sign In</button>
		</form>

		<footer class="auth-footer">
			Don't have an account? <a
				href="${pageContext.request.contextPath}/register">Create one</a>
		</footer>
	</main>

	<script src="${pageContext.request.contextPath}/resources/js/auth.js"></script>
</body>
</html>
