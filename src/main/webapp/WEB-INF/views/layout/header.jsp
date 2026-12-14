<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<header class="top-header">
  <!-- Left: Sidebar Toggle Button & Brand Logo -->
  <div class="header-left">
    <button id="sidebar-toggle-btn" type="button" aria-label="Toggle navigation sidebar" aria-expanded="true" class="icon-btn">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <line x1="3" y1="6" x2="21" y2="6" />
        <line x1="3" y1="12" x2="21" y2="12" />
        <line x1="3" y1="18" x2="21" y2="18" />
      </svg>
    </button>
		<a href="${pageContext.request.contextPath}/dashboard"
			class="brand-logo">
			<div class="brand-icon-box ace-nav-badge">
				<span class="ace-nav-monogram">ACE</span>
			</div>
			<div class="brand-text">
				<span>Global</span> <span class="brand-text-primary">Classroom</span>
			</div>
		</a>
	</div>

  <!-- Right: Create/Join Class (+), Notifications, Profile Avatar -->
  <div class="header-right">
    <!-- '+' Dropdown Wrapper -->
    <div class="add-class-wrapper">
      <button id="add-class-btn" type="button" title="Create or join a class" aria-expanded="false" class="icon-btn icon-btn-tinted">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <line x1="12" y1="5" x2="12" y2="19" />
          <line x1="5" y1="12" x2="19" y2="12" />
        </svg>
      </button>

      <!-- Dropdown Menu -->
      <div id="add-class-menu" class="dropdown-menu hidden">
        <button type="button" id="open-join-modal-btn" class="dropdown-item">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4" />
            <polyline points="10 17 15 12 10 7" />
            <line x1="15" y1="12" x2="3" y2="12" />
          </svg>
          <span>Join class</span>
        </button>
        <button type="button" id="open-create-modal-btn" class="dropdown-item">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2" />
            <line x1="12" y1="8" x2="12" y2="16" />
            <line x1="8" y1="12" x2="16" y2="12" />
          </svg>
          <span>Create class</span>
        </button>
      </div>
    </div>

    <!-- Notifications Dropdown Wrapper -->
    <div class="notification-menu-wrapper">
      <button id="notification-bell-btn"
              type="button"
              title="Notifications"
              class="icon-btn"
              aria-haspopup="true"
              aria-expanded="false"
              aria-label="Notifications">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
          <path d="M13.73 21a2 2 0 0 1-3.46 0" />
        </svg>
        <span id="notification-unread-dot" class="unread-dot hidden" aria-hidden="true"></span>
        <span id="notification-unread-badge" class="unread-badge hidden" aria-hidden="true">0</span>
      </button>

      <div id="notification-dropdown" class="notification-dropdown hidden" role="dialog" aria-label="Notifications">
        <div class="notification-dropdown-header">
          <span class="notification-dropdown-title">Notifications</span>
          <button type="button" id="mark-all-read-btn" class="notification-mark-all-btn hidden">Mark all as read</button>
        </div>
        <div id="notification-list" class="notification-list">
          <div class="notification-empty">You're all caught up — no notifications yet.</div>
        </div>
        <a href="${pageContext.request.contextPath}/notifications" class="notification-dropdown-footer">
          View all notifications
        </a>
      </div>
    </div>
    <script>window.ACE_CONTEXT_PATH = "${pageContext.request.contextPath}";</script>

  <c:set var="rawName" value="${not empty sessionScope.loggedInUser.fullName ? fn:trim(sessionScope.loggedInUser.fullName) : 'U'}" />
    <c:set var="userInitials" value="${fn:toUpperCase(fn:substring(rawName, 0, 1))}" />

    <!-- Account Popover Wrapper -->
    <div class="account-menu-wrapper">
      <button id="account-menu-btn"
              type="button"
              title="${fn:escapeXml(not empty sessionScope.loggedInUser.fullName ? sessionScope.loggedInUser.fullName : 'Account & Preferences')}"
              class="user-avatar-link user-avatar-badge"
              aria-haspopup="true"
              aria-expanded="false"
              aria-label="Account menu">
        <span><c:out value="${userInitials}" /></span>
      </button>

      <div id="account-popover" class="account-popover hidden" role="dialog" aria-label="Account menu">
        <div class="account-popover-header">
          <button id="close-account-popover-btn" type="button" class="account-popover-close" aria-label="Close account menu">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <line x1="18" y1="6" x2="6" y2="18" />
              <line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="account-popover-card">
          <div class="account-popover-avatar" aria-hidden="true">
            <c:out value="${userInitials}" />
          </div>
          <p class="account-popover-name">
            <c:out value="${not empty sessionScope.loggedInUser.fullName ? sessionScope.loggedInUser.fullName : 'Global Classroom User'}" />
          </p>
          <p class="account-popover-email">
            <c:out value="${not empty sessionScope.loggedInUser.email ? sessionScope.loggedInUser.email : 'user@globalclassroom.edu'}" />
          </p>
          <a href="${pageContext.request.contextPath}/profile" class="account-manage-btn">
            Manage your Account
          </a>
        </div>

        <a href="${pageContext.request.contextPath}/logout" class="account-signout-btn">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
            <polyline points="16 17 21 12 16 7" />
            <line x1="21" y1="12" x2="9" y2="12" />
          </svg>
          <span>Sign out</span>
        </a>

        <div class="account-popover-footer">
          <a href="#">Privacy Policy</a>
          <span>•</span>
          <a href="#">Terms of Service</a>
        </div>
      </div>
    </div>
  </div>
</header>

<!-- ==================== JOIN CLASS MODAL ==================== -->
<div id="join-class-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="join-modal-title">
  <div class="modal-box">
    <div class="modal-header">
      <h2 id="join-modal-title" class="modal-title">Join class</h2>
      <button type="button" class="icon-btn close-modal-btn" data-target="join-class-modal" aria-label="Close modal">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <line x1="18" y1="6" x2="6" y2="18" />
          <line x1="6" y1="6" x2="18" y2="18" />
        </svg>
      </button>
    </div>

    <form action="${pageContext.request.contextPath}/classroom/join" method="post" class="modal-form">
      <p class="modal-desc">Ask your teacher for the class code, then enter it here.</p>

      <div class="form-group">
        <label for="join-class-code" class="form-label">Class code</label>
        <input type="text" id="join-class-code" name="classCode" required maxlength="15"
               placeholder="e.g. A7X9K2" class="form-input mono-input">
      </div>

      <div class="modal-footer">
        <button type="button" class="btn-secondary close-modal-btn" data-target="join-class-modal">Cancel</button>
        <button type="submit" class="btn-primary">Join</button>
      </div>
    </form>
  </div>
</div>

<!-- ==================== CREATE CLASS MODAL ==================== -->
<div id="create-class-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="create-modal-title">
  <div class="modal-box">
    <div class="modal-header">
      <h2 id="create-modal-title" class="modal-title">Create class</h2>
      <button type="button" class="icon-btn close-modal-btn" data-target="create-class-modal" aria-label="Close modal">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <line x1="18" y1="6" x2="6" y2="18" />
          <line x1="6" y1="6" x2="18" y2="18" />
        </svg>
      </button>
    </div>

    <form action="${pageContext.request.contextPath}/classroom/create" method="post" class="modal-form">
      <div class="form-group">
        <label for="create-class-title" class="form-label">Class name (required)</label>
        <input type="text" id="create-class-title" name="title" required maxlength="150"
               placeholder="e.g. Java Web Development" class="form-input">
      </div>

      <div class="form-group">
        <label for="create-class-section" class="form-label">Section</label>
        <input type="text" id="create-class-section" name="section" maxlength="100"
               placeholder="e.g. Section B · Fall 2026" class="form-input">
      </div>

      <div class="form-group">
        <label for="create-course-code" class="form-label">Subject / Course code (required)</label>
        <input type="text" id="create-course-code" name="courseCode" required maxlength="30"
               placeholder="e.g. CS-312" class="form-input">
      </div>

      <div class="form-group">
        <label for="create-banner-theme" class="form-label">Banner theme</label>
        <select id="create-banner-theme" name="bannerTheme" class="form-input">
          <option value="bg-banner-blue">Royal Blue</option>
          <option value="bg-banner-teal">Ocean Teal</option>
          <option value="bg-banner-indigo">Deep Indigo</option>
          <option value="bg-banner-amber">Warm Amber</option>
          <option value="bg-banner-emerald">Forest Emerald</option>
          <option value="bg-banner-rose">Crimson Rose</option>
        </select>
      </div>

      <div class="modal-footer">
        <button type="button" class="btn-secondary close-modal-btn" data-target="create-class-modal">Cancel</button>
        <button type="submit" class="btn-primary">Create</button>
      </div>
    </form>
  </div>
</div>
