<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Global Classroom — My Classes</title>
<link rel="icon" href="data:,">

<!-- Pure CSS Files -->
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/theme.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/layout.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/resources/css/dashboard.css">
</head>
<body>

	<div class="app-shell">

		<!-- 1. Include Top Header -->
		<jsp:include page="../layout/header.jsp" />

		<!-- App Body -->
		<div class="app-body">

			<!-- 2. Include Left Sidebar -->
			<jsp:include page="../layout/sidebar.jsp" />

			<!-- Main Content Workspace + Footer -->
			<div class="main-wrapper">
				<main class="dashboard-container">

					<c:if test="${not empty successMessage}">
						<div class="alert-banner alert-success">
							<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
								<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
								<polyline points="22 4 12 14.01 9 11.01" />
							</svg>
							<span><c:out value="${successMessage}" /></span>
						</div>
					</c:if>

					<c:if test="${not empty errorMessage}">
						<div class="alert-banner alert-error">
							<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
								<circle cx="12" cy="12" r="10" />
								<line x1="12" y1="8" x2="12" y2="12" />
								<line x1="12" y1="16" x2="12.01" y2="16" />
							</svg>
							<span><c:out value="${errorMessage}" /></span>
						</div>
					</c:if>

					<!-- Top Title & Role Filter Tabs (All / Teaching / Enrolled) -->
					<div class="dashboard-topbar">
						<div>
							<h1 class="page-title">My Classes</h1>
							<p id="course-count-label" class="course-subtitle">${not empty totalCourses ? totalCourses : 0} active courses · Fall 2026</p>
						</div>

						<div class="filter-tabs-group" role="tablist">
							<button type="button" data-filter="all" class="filter-tab active">
								All Classes</button>
							<button type="button" data-filter="teaching" class="filter-tab">
								<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
									<rect x="2" y="3" width="20" height="14" rx="2" ry="2" />
									<line x1="8" y1="21" x2="16" y2="21" />
									<line x1="12" y1="17" x2="12" y2="21" />
								</svg>
								Teaching
							</button>
							<button type="button" data-filter="enrolled" class="filter-tab">
								<svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
									<path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/>
								</svg>
								Enrolled
							</button>
						</div>
					</div>

					<!-- Class Cards Grid -->
					<div class="class-grid" id="classesGrid">

						<!-- TEACHING CARDS -->
						<c:forEach var="cls" items="${teachingClasses}">
							<article data-role="teaching"
									 data-class-id="${cls.id}"
									 data-title="${fn:escapeXml(cls.title)}"
									 data-section="${fn:escapeXml(cls.section)}"
									 data-subject="${fn:escapeXml(cls.courseCode)}"
									 draggable="true"
									 class="class-card">
								<header class="card-banner ${cls.bannerTheme} ${not empty cls.bannerImageUrl ? 'has-banner-image' : ''}"
										<c:if test="${not empty cls.bannerImageUrl}">style="background-image: url('${pageContext.request.contextPath}${fn:escapeXml(cls.bannerImageUrl)}');"</c:if>>
									<div class="banner-shape-1"></div>
									<div class="banner-shape-2"></div>
									<div class="card-banner-top">
										<div>
											<a href="${pageContext.request.contextPath}/classroom/stream?id=${cls.id}" class="card-title">
												<c:out value="${cls.title}" />
											</a>
											<p class="card-section"><c:out value="${cls.section}" /></p>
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
									<p class="card-meta"><c:out value="${cls.subtitleText}" /></p>
								</header>
								<footer class="card-footer">
									<span class="course-code"><c:out value="${cls.courseCode}" /></span>
									<div class="card-actions">
										<a href="${pageContext.request.contextPath}/classroom/classwork?id=${cls.id}" title="Classwork" class="card-action-btn">
											<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
												<path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2" />
												<rect x="8" y="2" width="8" height="4" rx="1" ry="1" />
												<line x1="8" y1="11" x2="16" y2="11" />
												<line x1="8" y1="15" x2="13" y2="15" />
											</svg>
										</a>
										<a href="${pageContext.request.contextPath}/classroom/leaderboard?id=${cls.id}" title="Leaderboard" class="card-action-btn">
											<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
												<path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6" />
												<path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18" />
												<path d="M4 22h16" />
												<path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22" />
												<path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22" />
												<path d="M18 2H6v7a6 6 0 0 0 12 0V2Z" />
											</svg>
										</a>

										<!-- 3-Dots Action Menu (Teaching / Owner) -->
										<div class="card-menu-wrapper">
											<button type="button" class="card-action-btn card-menu-btn" aria-label="More options" title="More options">
												<svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
													<circle cx="12" cy="5" r="2" />
													<circle cx="12" cy="12" r="2" />
													<circle cx="12" cy="19" r="2" />
												</svg>
											</button>
											<div class="card-dropdown-menu">
												<button type="button" class="menu-item" onclick="copyInviteLink('${cls.classCode}')">
													Copy invite link
												</button>
												<button type="button" class="menu-item" onclick="openEditClassModal(${cls.id})">
													Edit
												</button>
												<button type="button" class="menu-item" onclick="copyClass(${cls.id})">
													Copy
												</button>
												<c:if test="${cls.memberRole eq 'OWNER'}">
													<button type="button" class="menu-item text-danger" onclick="archiveClass(${cls.id})">
														Archive
													</button>
													<button type="button" class="menu-item text-danger" onclick="deleteClass(${cls.id})">
														Delete
													</button>
												</c:if>
											</div>
										</div>
									</div>
								</footer>
							</article>
						</c:forEach>

						<!-- ENROLLED CARDS -->
						<c:forEach var="cls" items="${enrolledClasses}">
							<article data-role="enrolled" data-class-id="${cls.id}" draggable="true" class="class-card">
								<header class="card-banner ${cls.bannerTheme} ${not empty cls.bannerImageUrl ? 'has-banner-image' : ''}"
										<c:if test="${not empty cls.bannerImageUrl}">style="background-image: url('${pageContext.request.contextPath}${fn:escapeXml(cls.bannerImageUrl)}');"</c:if>>
									<div class="banner-shape-1"></div>
									<div class="banner-shape-2"></div>
									<div class="card-banner-top">
										<div>
											<a href="${pageContext.request.contextPath}/classroom/stream?id=${cls.id}" class="card-title">
												<c:out value="${cls.title}" />
											</a>
											<p class="card-section"><c:out value="${cls.section}" /></p>
										</div>
										<span class="role-pill enrolled">Enrolled</span>
									</div>
									<p class="card-meta"><c:out value="${cls.subtitleText}" /></p>
								</header>
								<footer class="card-footer">
									<span class="course-code"><c:out value="${cls.courseCode}" /></span>
									<div class="card-actions">
										<a href="${pageContext.request.contextPath}/classroom/classwork?id=${cls.id}" title="Your Work" class="card-action-btn">
											<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
												<path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2" />
												<rect x="8" y="2" width="8" height="4" rx="1" ry="1" />
												<circle cx="12" cy="12" r="2" />
												<path d="M9 18a3 3 0 0 1 6 0" />
											</svg>
										</a>
										<a href="${pageContext.request.contextPath}/classroom/leaderboard?id=${cls.id}" title="Leaderboard" class="card-action-btn">
											<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
												<path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6" />
												<path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18" />
												<path d="M4 22h16" />
												<path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22" />
												<path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22" />
												<path d="M18 2H6v7a6 6 0 0 0 12 0V2Z" />
											</svg>
										</a>

										<!-- 3-Dots Action Menu (Enrolled) -->
										<div class="card-menu-wrapper">
											<button type="button" class="card-action-btn card-menu-btn" aria-label="More options" title="More options">
												<svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
													<circle cx="12" cy="5" r="2" />
													<circle cx="12" cy="12" r="2" />
													<circle cx="12" cy="19" r="2" />
												</svg>
											</button>
											<div class="card-dropdown-menu">
												<button type="button" class="menu-item hide-toggle-item" onclick="toggleHideClass(${cls.id})">
													Hide
												</button>
												<button type="button" class="menu-item text-danger" onclick="unenrollClass(${cls.id})">
													Unenroll
												</button>
											</div>
										</div>
									</div>
								</footer>
							</article>
						</c:forEach>

					</div>

					<!-- Hidden Classes Toggle Pill Button -->
					<div class="hidden-classes-bar" id="hiddenClassesBar" style="display: none;">
						<button type="button" class="btn-show-hidden" id="toggleHiddenBtn" onclick="toggleShowHiddenClasses()">
							Show hidden classes (0)
						</button>
					</div>

					<!-- Empty State Message -->
					<div id="empty-state-box" class="empty-state-box" style="${empty teachingClasses and empty enrolledClasses ? 'display: block;' : 'display: none;'}">
						<p>No classrooms found in this category.</p>
					</div>

				</main>

				<!-- 3. Include Footer -->
				<jsp:include page="../layout/footer.jsp" />
			</div>

		</div>
	</div>

	<!-- Edit Class Modal (Owner / Co-Teacher) -->
	<div id="edit-class-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="edit-class-modal-title">
		<div class="modal-box" style="max-width: 460px;">
			<div class="modal-header">
				<h2 id="edit-class-modal-title" class="modal-title">Edit class</h2>
				<button type="button" class="icon-btn" id="close-edit-class-modal-btn" aria-label="Close">
					<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
						<line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
					</svg>
				</button>
			</div>
			<form action="${pageContext.request.contextPath}/classroom/edit" method="post" class="modal-form">
				<input type="hidden" id="edit-class-id" name="classroomId">
				<div class="form-group">
					<label for="edit-class-name" class="form-label">Class name <span style="color:#dc2626;">*</span></label>
					<input type="text" id="edit-class-name" name="className" class="form-input" maxlength="100" required>
				</div>
				<div class="form-group">
					<label for="edit-class-section" class="form-label">Section</label>
					<input type="text" id="edit-class-section" name="section" class="form-input" maxlength="100" placeholder="e.g. Section A">
				</div>
				<div class="form-group">
					<label for="edit-class-subject" class="form-label">Subject</label>
					<input type="text" id="edit-class-subject" name="subject" class="form-input" maxlength="100" placeholder="e.g. Computer Science">
				</div>
				<div class="modal-footer">
					<button type="button" class="btn-secondary" id="cancel-edit-class-modal-btn">Cancel</button>
					<button type="submit" class="btn-primary">Save</button>
				</div>
			</form>
		</div>
	</div>

	<script>
		const CONTEXT_PATH = "${pageContext.request.contextPath}";
	</script>
	<!-- Vanilla JS Files -->
	<script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
	<script src="${pageContext.request.contextPath}/resources/js/dashboard.js?v=3"></script>
</body>
</html>