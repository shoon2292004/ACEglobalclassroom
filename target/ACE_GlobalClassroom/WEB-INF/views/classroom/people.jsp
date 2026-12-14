<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${classroom.className}" /> — People | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=5">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/people.css?v=7">
</head>
<body>

  <div class="app-shell">
    <!-- 1. Top Header -->
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <!-- 2. Left Sidebar -->
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="classroom-container people-container"
              data-classroom-id="${classroom.id}"
              data-sort-by="${fn:escapeXml(people.sortBy)}"
              data-is-teacher-or-owner="${isTeacherOrOwner}"
              data-is-owner="${isOwner}"
              data-is-co-teacher="${isCoTeacher}">

          <!-- Flash Alerts -->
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

          <!-- ==================== CLASS BANNER ==================== -->
          <section class="stream-hero-banner people-hero-compact ${bannerTheme} ${not empty bannerImageUrl ? 'has-banner-image' : ''}"
                   <c:if test="${not empty bannerImageUrl}">style="background-image: url('${pageContext.request.contextPath}${fn:escapeXml(bannerImageUrl)}');"</c:if>>
            <div class="hero-rings" aria-hidden="true"></div>
            <div class="hero-top-row hero-top-row-end">
              <div class="instructor-pill">
                <span class="instructor-initial"><c:out value="${classroom.teacherInitial}" /></span>
                <span class="instructor-name"><c:out value="${classroom.teacherFullName}" /></span>
              </div>
            </div>
            <div class="hero-bottom-row">
              <div class="hero-bottom-info">
                <h1 class="hero-class-title"><c:out value="${classroom.className}" /></h1>
                <p class="hero-class-meta">
                  <c:if test="${not empty classroom.section}">
                    <span><c:out value="${classroom.section}" /></span>
                  </c:if>
                  <c:if test="${not empty classroom.section and not empty classroom.subject}">
                    <span> · </span>
                  </c:if>
                  <c:if test="${not empty classroom.subject}">
                    <span><c:out value="${classroom.subject}" /></span>
                  </c:if>
                </p>
              </div>
            </div>
          </section>

          <!-- ==================== 5-TAB SUB-NAVIGATION ==================== -->
          <nav class="classroom-tabs" aria-label="Classroom sections">
            <a href="${pageContext.request.contextPath}/classroom/stream?id=${classroom.id}" class="classroom-tab">
              Stream
            </a>
            <a href="${pageContext.request.contextPath}/assignment?classId=${classroom.id}" class="classroom-tab">
              Classwork
            </a>
            <a href="${pageContext.request.contextPath}/classroom/people?id=${classroom.id}" class="classroom-tab active">
              People
            </a>
            <a href="${pageContext.request.contextPath}/classroom/grades?id=${classroom.id}" class="classroom-tab">
              Grades
            </a>
            <a href="${pageContext.request.contextPath}/classroom/leaderboard?id=${classroom.id}" class="classroom-tab">
              Leaderboard
            </a>
          </nav>

          <!-- ==================== PEOPLE SECTIONS (STITCH ROUNDED CARDS) ==================== -->
          <div class="people-sections">

            <!-- 1. TEACHERS CARD -->
            <section class="people-card" aria-labelledby="teachers-heading">
              <header class="people-card-header">
                <div class="people-heading-group">
                  <h2 id="teachers-heading" class="people-section-title">Teachers</h2>
                  <span class="people-count-pill">${people.teacherCount}</span>
                </div>
                <c:if test="${isTeacherOrOwner}">
                  <button type="button" id="open-invite-teachers-btn" class="people-invite-btn"
                          title="Invite teachers" aria-label="Invite teachers">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                      <path d="M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                      <circle cx="8.5" cy="7" r="4"/>
                      <line x1="20" y1="8" x2="20" y2="14"/>
                      <line x1="23" y1="11" x2="17" y2="11"/>
                    </svg>
                  </button>
                </c:if>
              </header>

              <div class="people-list">
                <c:forEach var="member" items="${people.teachers}">
                  <div class="person-row" data-member-id="${member.memberId}">
                    <div class="person-identity">
                      <span class="person-avatar person-avatar-teacher"><c:out value="${member.initial}" /></span>
                      <div class="person-text">
                        <div class="person-name-row">
                          <span class="person-name"><c:out value="${member.fullName}" /></span>
                          <c:choose>
                            <c:when test="${member.role eq 'OWNER'}">
                              <span class="people-role-badge badge-teacher">Teacher</span>
                            </c:when>
                            <c:otherwise>
                              <span class="people-role-badge badge-coteacher">Co-teacher</span>
                            </c:otherwise>
                          </c:choose>
                        </div>
                        <c:if test="${isTeacherOrOwner}">
                          <span class="person-email"><c:out value="${member.email}" /></span>
                        </c:if>
                      </div>
                    </div>

                    <!-- Role-Differentiated Teachers Menu:
                         Owner: NO menu on Owner row; Email/Make class owner/Remove on Co-teacher rows.
                         Co-teacher: Email on Owner/other Co-teacher rows; Leave class on OWN row.
                         Student: ZERO menus. -->
                    <c:choose>
                      <c:when test="${isOwner and member.role eq 'TEACHER'}">
                        <div class="person-row-menu-wrap">
                          <button type="button" class="icon-btn-sm row-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Co-teacher actions">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                              <circle cx="12" cy="5" r="2" />
                              <circle cx="12" cy="12" r="2" />
                              <circle cx="12" cy="19" r="2" />
                            </svg>
                          </button>
                          <div class="person-row-dropdown hidden">
                            <a href="mailto:${fn:escapeXml(member.email)}" class="person-dropdown-item">Email</a>
                            <button type="button" class="person-dropdown-item make-owner-btn"
                                    data-member-id="${member.memberId}" data-name="${fn:escapeXml(member.fullName)}">
                              Make class owner
                            </button>
                            <button type="button" class="person-dropdown-item text-danger remove-member-btn"
                                    data-member-id="${member.memberId}" data-name="${fn:escapeXml(member.fullName)}">
                              Remove
                            </button>
                          </div>
                        </div>
                      </c:when>
                      <c:when test="${isCoTeacher and member.userId eq currentUserId}">
                        <div class="person-row-menu-wrap">
                          <button type="button" class="icon-btn-sm row-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Your options">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                              <circle cx="12" cy="5" r="2" />
                              <circle cx="12" cy="12" r="2" />
                              <circle cx="12" cy="19" r="2" />
                            </svg>
                          </button>
                          <div class="person-row-dropdown hidden">
                            <button type="button" class="person-dropdown-item text-danger leave-class-btn">
                              Leave class
                            </button>
                          </div>
                        </div>
                      </c:when>
                      <c:when test="${isCoTeacher}">
                        <div class="person-row-menu-wrap">
                          <button type="button" class="icon-btn-sm row-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Teacher actions">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                              <circle cx="12" cy="5" r="2" />
                              <circle cx="12" cy="12" r="2" />
                              <circle cx="12" cy="19" r="2" />
                            </svg>
                          </button>
                          <div class="person-row-dropdown hidden">
                            <a href="mailto:${fn:escapeXml(member.email)}" class="person-dropdown-item">Email</a>
                          </div>
                        </div>
                      </c:when>
                    </c:choose>
                  </div>
                </c:forEach>

                <!-- Pending Teacher Invitations (Owner / Co-teacher Only) -->
                <c:if test="${isTeacherOrOwner}">
                  <c:forEach var="inv" items="${people.pendingTeacherInvitations}">
                    <div class="person-row person-row-invited" data-invitation-id="${inv.id}">
                      <div class="person-identity">
                        <span class="person-avatar person-avatar-invited">
                          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                            <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                            <polyline points="22,6 12,13 2,6"/>
                          </svg>
                        </span>
                        <div class="person-text">
                          <span class="person-name person-invited-label">
                            <c:out value="${inv.email}" /> (invited)
                          </span>
                          <span class="person-email">Co-teacher invitation · Sent <c:out value="${inv.createdAtFormatted}" /></span>
                        </div>
                      </div>
                      <c:if test="${inv.canManage}">
                        <div class="person-row-menu-wrap">
                          <button type="button" class="icon-btn-sm row-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Invitation actions">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                              <circle cx="12" cy="5" r="2" />
                              <circle cx="12" cy="12" r="2" />
                              <circle cx="12" cy="19" r="2" />
                            </svg>
                          </button>
                          <div class="person-row-dropdown hidden">
                            <button type="button" class="person-dropdown-item resend-invite-btn" data-invitation-id="${inv.id}">
                              Resend invite
                            </button>
                            <button type="button" class="person-dropdown-item text-danger revoke-invite-btn" data-invitation-id="${inv.id}">
                              Cancel invite
                            </button>
                          </div>
                        </div>
                      </c:if>
                    </div>
                  </c:forEach>
                </c:if>
              </div>
            </section>

            <!-- 2. STUDENTS / CLASSMATES CARD -->
            <section class="people-card" aria-labelledby="students-heading">
              <header class="people-card-header">
                <div class="people-heading-group">
                  <h2 id="students-heading" class="people-section-title">
                    <c:out value="${isTeacherOrOwner ? 'Students' : 'Classmates'}" />
                  </h2>
                  <span class="people-count-text">
                    ${people.studentCount} ${people.studentCount == 1 ? 'student' : 'students'}
                  </span>
                </div>

                <c:if test="${isTeacherOrOwner}">
                  <div class="people-header-actions">
                    <a href="${pageContext.request.contextPath}/classroom/people?id=${classroom.id}${people.sortBy eq 'az' ? '' : '&sort=az'}"
                       class="people-sort-btn ${people.sortBy eq 'az' ? 'is-active' : ''}"
                       title="${people.sortBy eq 'az' ? 'Reset default order' : 'Sort A-Z'}"
                       aria-label="Sort students A-Z">
                      <span>A–Z</span>
                    </a>
                    <button type="button" id="open-invite-students-btn" class="people-invite-btn"
                            title="Invite students" aria-label="Invite students">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                        <circle cx="8.5" cy="7" r="4"/>
                        <line x1="20" y1="8" x2="20" y2="14"/>
                        <line x1="23" y1="11" x2="17" y2="11"/>
                      </svg>
                    </button>
                  </div>
                </c:if>
              </header>

              <!-- Bulk Actions Bar (Teacher / Owner Only) -->
              <c:if test="${isTeacherOrOwner and (not empty people.students)}">
                <div class="people-bulk-bar">
                  <label class="people-select-all">
                    <input type="checkbox" id="select-all-students-cb">
                    <span>Select all</span>
                  </label>

                  <div class="bulk-actions-wrapper">
                    <button type="button" id="bulk-actions-btn" class="bulk-actions-btn" disabled aria-expanded="false">
                      <span>Actions</span>
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="6 9 12 15 18 9"/>
                      </svg>
                    </button>
                    <div id="bulk-actions-menu" class="person-row-dropdown hidden">
                      <button type="button" id="bulk-email-btn" class="person-dropdown-item">Email students</button>
                      <button type="button" id="bulk-mute-btn" class="person-dropdown-item">Mute</button>
                      <button type="button" id="bulk-unmute-btn" class="person-dropdown-item">Unmute</button>
                      <button type="button" id="bulk-remove-btn" class="person-dropdown-item text-danger">Remove</button>
                    </div>
                  </div>
                </div>
              </c:if>

              <div class="people-list">
                <c:choose>
                  <c:when test="${empty people.students and (not isTeacherOrOwner or empty people.pendingStudentInvitations)}">
                    <div class="people-empty-state">
                      <p>
                        <c:choose>
                          <c:when test="${isTeacherOrOwner}">
                            No students enrolled yet. Invite students by email or share your class code.
                          </c:when>
                          <c:otherwise>
                            No other classmates in this class yet.
                          </c:otherwise>
                        </c:choose>
                      </p>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <c:forEach var="st" items="${people.students}">
                      <div class="person-row" data-member-id="${st.memberId}">
                        <div class="person-identity">
                          <c:if test="${isTeacherOrOwner}">
                            <input type="checkbox" class="student-row-cb" value="${st.memberId}"
                                   data-email="${fn:escapeXml(st.email)}"
                                   aria-label="Select ${fn:escapeXml(st.fullName)}">
                          </c:if>
                          <span class="person-avatar"><c:out value="${st.initial}" /></span>
                          <div class="person-text">
                            <div class="person-name-row">
                              <span class="person-name"><c:out value="${st.fullName}" /></span>
                              <span class="people-role-badge badge-student">Student</span>
                              <c:if test="${isTeacherOrOwner and st.muted}">
                                <span class="people-role-badge badge-muted">Muted</span>
                              </c:if>
                            </div>
                            <c:if test="${isTeacherOrOwner}">
                              <span class="person-email"><c:out value="${st.email}" /></span>
                            </c:if>
                          </div>
                        </div>

                        <c:if test="${isTeacherOrOwner}">
                          <div class="person-row-menu-wrap">
                            <button type="button" class="icon-btn-sm row-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Student actions">
                              <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <circle cx="12" cy="5" r="2" />
                                <circle cx="12" cy="12" r="2" />
                                <circle cx="12" cy="19" r="2" />
                              </svg>
                            </button>
                            <div class="person-row-dropdown hidden">
                              <a href="mailto:${fn:escapeXml(st.email)}" class="person-dropdown-item">Email</a>
                              <button type="button" class="person-dropdown-item toggle-mute-btn"
                                      data-member-id="${st.memberId}" data-muted="${st.muted}">
                                <c:out value="${st.muted ? 'Unmute' : 'Mute'}" />
                              </button>
                              <button type="button" class="person-dropdown-item text-danger remove-member-btn"
                                      data-member-id="${st.memberId}" data-name="${fn:escapeXml(st.fullName)}">
                                Remove
                              </button>
                            </div>
                          </div>
                        </c:if>
                      </div>
                    </c:forEach>

                    <!-- Pending Student Invitations (Owner / Co-teacher Only) -->
                    <c:if test="${isTeacherOrOwner}">
                      <c:forEach var="inv" items="${people.pendingStudentInvitations}">
                        <div class="person-row person-row-invited" data-invitation-id="${inv.id}">
                          <div class="person-identity">
                            <span class="person-avatar person-avatar-invited">
                              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                                <polyline points="22,6 12,13 2,6"/>
                              </svg>
                            </span>
                            <div class="person-text">
                              <span class="person-name person-invited-label">
                                <c:out value="${inv.email}" /> (invited)
                              </span>
                              <span class="person-email">Student invitation · Sent <c:out value="${inv.createdAtFormatted}" /></span>
                            </div>
                          </div>
                          <c:if test="${inv.canManage}">
                            <div class="person-row-menu-wrap">
                              <button type="button" class="icon-btn-sm row-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Invitation actions">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                  <circle cx="12" cy="5" r="2" />
                                  <circle cx="12" cy="12" r="2" />
                                  <circle cx="12" cy="19" r="2" />
                                </svg>
                              </button>
                              <div class="person-row-dropdown hidden">
                                <button type="button" class="person-dropdown-item resend-invite-btn" data-invitation-id="${inv.id}">
                                  Resend invite
                                </button>
                                <button type="button" class="person-dropdown-item text-danger revoke-invite-btn" data-invitation-id="${inv.id}">
                                  Cancel invite
                                </button>
                              </div>
                            </div>
                          </c:if>
                        </div>
                      </c:forEach>
                    </c:if>
                  </c:otherwise>
                </c:choose>
              </div>
            </section>

          </div>
        </main>

        <!-- 3. Footer -->
        <jsp:include page="../layout/footer.jsp" />
      </div>
    </div>
  </div>

  <!-- ==================== TEACHER/OWNER ONLY: INVITE TEACHERS MODAL ==================== -->
  <c:if test="${isTeacherOrOwner}">
    <div id="invite-teachers-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="invite-teachers-title">
      <div class="modal-box people-invite-modal-box">
        <div class="modal-header">
          <h2 id="invite-teachers-title" class="modal-title">Invite teachers</h2>
          <button type="button" class="icon-btn" id="close-invite-teachers-btn" aria-label="Close">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="modal-form">
          <div class="form-group">
            <label for="invite-teachers-input" class="form-label">Type an email address and press Enter</label>
            <div id="invite-teachers-chips" class="email-chip-box">
              <input type="text" id="invite-teachers-input" class="email-chip-input" placeholder="teacher@school.edu">
            </div>
            <div id="invite-teachers-suggestion" class="email-suggestion-box hidden"></div>
          </div>

          <p class="invite-info-note">
            Teachers you add can do everything you can, except delete the class. Co-teachers can only join via direct email invitation.
          </p>
          <p id="invite-teachers-error" class="modal-inline-error hidden"></p>

          <div class="modal-footer">
            <button type="button" class="btn-secondary" id="cancel-invite-teachers-btn">Cancel</button>
            <button type="button" class="btn-primary" id="submit-invite-teachers-btn">Invite</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== TEACHER/OWNER ONLY: INVITE STUDENTS MODAL ==================== -->
    <div id="invite-students-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="invite-students-title">
      <div class="modal-box people-invite-modal-box">
        <div class="modal-header">
          <h2 id="invite-students-title" class="modal-title">Invite students</h2>
          <button type="button" class="icon-btn" id="close-invite-students-btn" aria-label="Close">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="modal-form">
          <!-- Class Code Only Card (No Open Shareable Auto-Join Link) -->
          <div class="invite-code-card">
            <div class="invite-code-info">
              <span class="invite-code-label">Class code</span>
              <span class="invite-code-val">Code: <strong id="invite-modal-class-code"><c:out value="${classroom.classCode}" /></strong></span>
            </div>
            <button type="button" id="invite-modal-copy-code-btn" class="btn-copy-code" data-code="${fn:escapeXml(classroom.classCode)}">
              <span id="invite-modal-copy-label">Copy</span>
            </button>
          </div>

          <div class="invite-or-divider"><span>OR</span></div>

          <div class="form-group">
            <label for="invite-students-input" class="form-label">Send direct invitations</label>
            <div id="invite-students-chips" class="email-chip-box">
              <input type="text" id="invite-students-input" class="email-chip-input" placeholder="student@school.edu">
            </div>
            <div id="invite-students-suggestion" class="email-suggestion-box hidden"></div>
          </div>
          <p id="invite-students-error" class="modal-inline-error hidden"></p>

          <div class="modal-footer">
            <button type="button" class="btn-secondary" id="cancel-invite-students-btn">Cancel</button>
            <button type="button" class="btn-primary" id="submit-invite-students-btn">Invite</button>
          </div>
        </div>
      </div>
    </div>
  </c:if>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/people.js?v=3"></script>
</body>
</html>
