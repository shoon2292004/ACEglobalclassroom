<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<aside id="app-sidebar" aria-label="Primary sidebar navigation" class="app-sidebar">
  <div class="sidebar-top">

    <!-- General Navigation -->
    <nav class="sidebar-group">
     <a href="${pageContext.request.contextPath}/dashboard" data-sidebar-filter="all"
         class="sidebar-link ${empty activeClassId and activePage != 'archived' and activePage != 'notifications' and activePage != 'profile' and activePage != 'to-review' and activePage != 'to-do' and activePage != 'calendar' ? 'active' : ''}">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
          <path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/>
        </svg>
        <span>Home (Classes)</span>
      </a>
      <a href="${pageContext.request.contextPath}/calendar" class="sidebar-link ${activePage == 'calendar' ? 'active' : ''}">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
          <line x1="16" y1="2" x2="16" y2="6" />
          <line x1="8" y1="2" x2="8" y2="6" />
          <line x1="3" y1="10" x2="21" y2="10" />
        </svg>
        <span>Calendar</span>
      </a>
    </nav>

    <hr class="sidebar-divider">

    <!-- TEACHING Section (Hide/Show ပါဝင်သည်) -->
    <div class="sidebar-group">
      <button type="button" class="sidebar-section-btn toggle-section-btn" data-target="teaching-list">
        <div class="btn-left">
          <span>TEACHING</span>
          <span class="sidebar-badge">${not empty teachingClasses ? fn:length(teachingClasses) : 0}</span>
        </div>
        <!-- မြှားပုံစံ Icon (Chevron) -->
        <svg class="chevron-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="6 9 12 15 18 9"></polyline>
        </svg>
      </button>

      <!-- Hide/Show လုပ်မည့် အပိုင်း -->
      <div id="teaching-list" class="collapsible-content">
        <!-- ၁။ To review ထည့်ထားသော နေရာ -->
        <a href="${pageContext.request.contextPath}/classroom/to-review" class="sidebar-link ${activePage == 'to-review' ? 'active' : ''}">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
            <polyline points="14 2 14 8 20 8"></polyline>
            <line x1="16" y1="13" x2="8" y2="13"></line>
            <line x1="16" y1="17" x2="8" y2="17"></line>
          </svg>
          <span>To review</span>
        </a>

        <c:forEach var="cls" items="${teachingClasses}">
          <a href="${pageContext.request.contextPath}/classroom/stream?id=${cls.id}"
             class="sidebar-link ${activeClassId == cls.id ? 'active' : ''}">
            <span class="class-avatar-circle ${cls.bannerTheme}"><c:out value="${cls.initials}"/></span>
            <span class="sidebar-class-name"><c:out value="${cls.title}"/></span>
          </a>
        </c:forEach>
      </div>
    </div>

    <hr class="sidebar-divider">

    <!-- ENROLLED Section (Hide/Show ပါဝင်သည်) -->
    <div class="sidebar-group">
      <button type="button" class="sidebar-section-btn toggle-section-btn" data-target="enrolled-list">
        <div class="btn-left">
          <span>ENROLLED</span>
          <span class="sidebar-badge">${not empty enrolledClasses ? fn:length(enrolledClasses) : 0}</span>
        </div>
        <!-- မြှားပုံစံ Icon (Chevron) -->
        <svg class="chevron-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="6 9 12 15 18 9"></polyline>
        </svg>
      </button>

      <!-- Hide/Show လုပ်မည့် အပိုင်း -->
      <div id="enrolled-list" class="collapsible-content">
        <a href="${pageContext.request.contextPath}/classroom/to-do" class="sidebar-link ${activePage == 'to-do' ? 'active' : ''}">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M9 11l3 3L22 4" />
            <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11" />
          </svg>
          <span>To-do</span>
        </a>
        <c:forEach var="cls" items="${enrolledClasses}">
          <a href="${pageContext.request.contextPath}/classroom/stream?id=${cls.id}"
             class="sidebar-link ${activeClassId == cls.id ? 'active' : ''}">
            <span class="class-avatar-circle ${cls.bannerTheme}"><c:out value="${cls.initials}"/></span>
            <span class="sidebar-class-name"><c:out value="${cls.title}"/></span>
          </a>
        </c:forEach>
      </div>
    </div>

    <hr class="sidebar-divider">

    <!-- ၂။ Archived classes ထည့်ထားသော နေရာ -->
    <div class="sidebar-group">
      <a href="${pageContext.request.contextPath}/classroom/archived"
         class="sidebar-link ${activePage == 'archived' ? 'active' : ''}">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <polyline points="21 8 21 21 3 21 3 8"></polyline>
          <rect x="1" y="3" width="22" height="5"></rect>
          <line x1="10" y1="12" x2="14" y2="12"></line>
        </svg>
        <span>Archived classes</span>
        <c:if test="${not empty archivedCount and archivedCount > 0}">
          <span class="sidebar-badge">${archivedCount}</span>
        </c:if>
      </a>
      <a href="${pageContext.request.contextPath}/notifications"
         class="sidebar-link ${activePage == 'notifications' ? 'active' : ''}">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
          <path d="M13.73 21a2 2 0 0 1-3.46 0" />
        </svg>
        <span>Notifications</span>
        <span id="sidebar-notif-badge" class="sidebar-badge hidden">0</span>
      </a>
    </div>

  </div>

  <!-- Bottom Pinned Settings -->
  <div class="sidebar-bottom">
    <a href="${pageContext.request.contextPath}/profile"
       class="sidebar-link ${activePage == 'profile' ? 'active' : ''}">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <circle cx="12" cy="12" r="3" />
        <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z" />
      </svg>
      <span>Settings &amp; Preferences</span>
    </a>
  </div>
</aside>