<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Global Classroom — Create Account</title>

<!-- Material Symbols Icons -->
<link
	href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&display=block"
	rel="stylesheet">

<!-- CSS Files -->
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/theme.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>

	<main class="auth-page">
		<section aria-labelledby="signup-title"
			class="auth-card auth-card--register">

			<!-- Header -->

			<header class="auth-header">
				<div class="auth-logo-badge">
					<span class="ace-monogram">ACE</span>
				</div>
				<h1 class="auth-title">
					 Global Classroom
				</h1>
				<p class="auth-subtitle">Join Global Classroom to teach and
					learn anywhere.</p>
			</header>

			<c:if test="${not empty infoMessage or not empty sessionScope.pendingInviteEmail}">
				<div class="auth-info-banner" role="status">
					<span class="material-symbols-outlined" aria-hidden="true">mail</span>
					<div>
						<c:choose>
							<c:when test="${not empty infoMessage}">
								<span><c:out value="${infoMessage}" /></span>
							</c:when>
							<c:otherwise>
								<span>Create your account to accept your classroom invitation.</span>
							</c:otherwise>
						</c:choose>
						<c:if test="${not empty sessionScope.pendingInviteEmail}">
							<div style="margin-top: 4px;">
								Use invited email: <strong><c:out value="${sessionScope.pendingInviteEmail}" /></strong>
							</div>
						</c:if>
					</div>
				</div>
			</c:if>

			<!-- Server-side Error Alert -->
			<c:if test="${not empty errorMessage}">
				<div class="auth-alert" role="alert">
					<span class="material-symbols-outlined" aria-hidden="true">error</span>
					<span><c:out value="${errorMessage}" /></span>
				</div>
			</c:if>

			<!-- Client-side JS Error Alert -->
			<div id="client-error-box" class="auth-alert hidden" role="alert"></div>

			<!-- Registration Form -->
			<form id="register-form"
				action="${pageContext.request.contextPath}/register" method="post"
				class="auth-form">

				<!-- Silent Browser Timezone Input (Populated by auth.js) -->
				<input type="hidden" id="register-timezone" name="timezone" value="" />

				<!-- Full Name -->
				<div class="form-group">
					<label for="signup-name" class="form-label">Full Name</label>
					<div class="input-wrapper">
						<span class="material-symbols-outlined input-icon-left"
							aria-hidden="true">person</span> <input id="signup-name"
							name="fullName" type="text" required autocomplete="name"
							placeholder="e.g., Alex Rivera" value="${fn:escapeXml(fullName)}"
							class="form-input">
					</div>
				</div>

				<!-- Email Address -->
				<div class="form-group">
					<label for="signup-email" class="form-label">Email Address</label>
					<c:set var="prefilledRegisterEmail"
						value="${not empty email ? email : sessionScope.pendingInviteEmail}" />
					<div class="input-wrapper">
						<span class="material-symbols-outlined input-icon-left"
							aria-hidden="true">mail</span> <input id="signup-email"
							name="email" type="email" required autocomplete="email"
							placeholder="you@example.com" value="${fn:escapeXml(prefilledRegisterEmail)}"
							class="form-input">
					</div>
				</div>

				<!-- Password -->
				<div class="form-group">
					<label for="signup-password" class="form-label">Password</label>
					<div class="input-wrapper">
						<span class="material-symbols-outlined input-icon-left"
							aria-hidden="true">lock</span> <input id="signup-password"
							name="password" type="password" required
							autocomplete="new-password" placeholder="Create a password"
							class="form-input has-right-toggle">
						<button type="button" data-toggle-password="signup-password"
							aria-label="Show password" aria-pressed="false"
							class="password-toggle-btn">
							<span class="material-symbols-outlined" aria-hidden="true">visibility</span>
						</button>
					</div>
				</div>

				<!-- Confirm Password -->
				<div class="form-group">
					<label for="signup-confirm-password" class="form-label">Confirm
						Password</label>
					<div class="input-wrapper">
						<span class="material-symbols-outlined input-icon-left"
							aria-hidden="true">lock</span> <input
							id="signup-confirm-password" name="confirmPassword"
							type="password" required autocomplete="new-password"
							placeholder="Confirm your password"
							class="form-input has-right-toggle">
						<button type="button"
							data-toggle-password="signup-confirm-password"
							aria-label="Show password" aria-pressed="false"
							class="password-toggle-btn">
							<span class="material-symbols-outlined" aria-hidden="true">visibility</span>
						</button>
					</div>
				</div>

				<!-- Submit Button -->
				<button type="submit" class="btn-submit">Create Account</button>

			</form>

			<!-- Footer Link -->
			<footer class="auth-footer">
				Already have an account? <a
					href="${pageContext.request.contextPath}/login">Sign in</a>
			</footer>

		</section>
	</main>

	<!-- JS File -->
	<script src="${pageContext.request.contextPath}/js/auth.js"></script>
</body>
</html>