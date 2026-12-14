<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Global Classroom — Archived Classes</title>
<link rel="icon" href="data:,">

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/theme.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/layout.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/dashboard.css">
</head>
<body>

	<div class="app-shell">
		<jsp:include page="../layout/header.jsp" />

		<div class="app-body">
			<jsp:include page="../layout/sidebar.jsp" />

			<div class="main-wrapper">
				<main class="dashboard-container">

					<c:if test="${not empty successMessage}">
						<div class="alert-banner alert-success">
							<span><c:out value="${successMessage}" /></span>
						</div>
					</c:if>

					<c:if test="${not empty errorMessage}">
						<div class="alert-banner alert-error">
							<span><c:out value="${errorMessage}" /></span>
						</div>
					</c:if>

					<div class="dashboard-topbar">
						<div>
							<h1 class="page-title">Archived Classes</h1>
							<p class="course-subtitle">Classes removed from your active
								dashboard</p>
						</div>
					</div>

					<div class="class-grid" id="archivedClassesGrid">
						<c:forEach var="cls" items="${archivedClasses}">
							<article data-class-id="${cls.id}" class="class-card">
								<header class="card-banner ${cls.bannerTheme} ${not empty cls.bannerImageUrl ? 'has-banner-image' : ''}"
										<c:if test="${not empty cls.bannerImageUrl}">style="background-image: url('${pageContext.request.contextPath}${fn:escapeXml(cls.bannerImageUrl)}');"</c:if>>
									<div class="banner-shape-1"></div>
									<div class="banner-shape-2"></div>
									<div class="card-banner-top">
										<div>
											<a
												href="${pageContext.request.contextPath}/classroom/stream?id=${cls.id}"
												class="card-title"> <c:out value="${cls.title}" />
											</a>
											<p class="card-section">
												<c:out value="${cls.section}" />
											</p>
										</div>
										<c:choose>
											<c:when test="${cls.memberRole eq 'OWNER'}">
												<span class="role-pill teaching">Owner</span>
											</c:when>
											<c:when test="${cls.memberRole eq 'TEACHER'}">
												<span class="role-pill teaching">Co-Teacher</span>
											</c:when>
											<c:otherwise>
												<span class="role-pill teaching">Teaching</span>
											</c:otherwise>
										</c:choose>
									</div>
									<p class="card-meta">
										<c:out value="${cls.subtitleText}" />
									</p>
								</header>
								<footer class="card-footer">
									<span class="course-code"><c:out
											value="${cls.courseCode}" /></span>
									<div class="card-actions">
										<c:if test="${cls.memberRole eq 'OWNER'}">
											<!-- 3-Dots Action Menu (Restore / Delete for Owner only) -->
											<div class="card-menu-wrapper">
												<button type="button" class="card-action-btn card-menu-btn"
													aria-label="More options" title="More options">
													<svg width="20" height="20" viewBox="0 0 24 24"
														fill="currentColor" aria-hidden="true">
														<circle cx="12" cy="5" r="2" />
														<circle cx="12" cy="12" r="2" />
														<circle cx="12" cy="19" r="2" />
													</svg>
												</button>
												<div class="card-dropdown-menu">
													<a
														href="${pageContext.request.contextPath}/classroom/restore?id=${cls.id}"
														class="menu-item"> Restore </a>
													<form action="${pageContext.request.contextPath}/classroom/delete" method="post"
														  class="delete-archived-class-form"
														  style="margin:0;">
														<input type="hidden" name="classroomId" value="${cls.id}">
														<button type="submit" class="menu-item text-danger" style="width:100%;text-align:left;">
															Delete
														</button>
													</form>
												</div>
											</div>
										</c:if>
									</div>
								</footer>
							</article>
						</c:forEach>
					</div>

					<c:if test="${empty archivedClasses}">
						<div class="empty-state-box" style="display: block;">
							<p>No archived classes found.</p>
						</div>
					</c:if>

				</main>

				<jsp:include page="../layout/footer.jsp" />
			</div>
		</div>
	</div>

	<script>
		const CONTEXT_PATH = "${pageContext.request.contextPath}";
	</script>
	<script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
	<script
		src="${pageContext.request.contextPath}/resources/js/dashboard.js?v=3"></script>
</body>
</html>