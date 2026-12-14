<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Profile &amp; Settings | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/profile.css?v=3">
</head>
<body>

  <div class="app-shell">
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="profile-container" data-timezone="${fn:escapeXml(profile.timezone)}">

          <!-- 1. Profile Summary Card -->
          <section class="profile-card profile-summary-card">
            <div class="profile-summary-left">
              <div id="profile-summary-avatar" class="profile-avatar-lg">
                <c:out value="${profile.initials}" />
              </div>
              <div class="profile-summary-info">
                <h1 id="profile-summary-name" class="profile-summary-name"><c:out value="${profile.fullName}" /></h1>
                <p class="profile-summary-email"><c:out value="${profile.email}" /></p>
                <div class="profile-role-badges">
                  <c:forEach var="roleName" items="${profile.roles}">
                    <span class="profile-role-pill"><c:out value="${roleName}" /></span>
                  </c:forEach>
                </div>
              </div>
            </div>
            <div class="profile-clock-box">
              <span class="profile-clock-label">Local time</span>
              <span id="timezone-live-clock" class="profile-clock-value">--:--</span>
              <span id="timezone-live-label" class="profile-clock-zone"><c:out value="${profile.timezone}" /></span>
            </div>
          </section>

          <!-- 2-Column Main Settings Grid -->
          <div class="profile-grid">
            <!-- Left Column: Personal Info & Timezone + Account & Activity Overview -->
            <div class="profile-left-col">
              <section class="profile-card">
              <header class="profile-card-header">
                <h2 class="profile-section-title">Personal Information &amp; Timezone</h2>
                <p class="profile-section-subtitle">Edit each field individually — changes save immediately to your account.</p>
              </header>

              <div class="profile-field-list">
                <!-- Full Name Row -->
                <div class="profile-field-row" data-field="fullName">
                  <div class="profile-field-label">Full Name</div>
                  <div class="profile-field-content">
                    <div class="profile-field-view">
                      <span class="profile-field-value" id="view-fullName"><c:out value="${profile.fullName}" /></span>
                      <button type="button" class="btn-inline-edit" data-edit-field="fullName">Edit</button>
                    </div>
                    <div class="profile-field-edit hidden" id="edit-box-fullName">
                      <input type="text" id="input-fullName" class="profile-inline-input" maxlength="100" value="${fn:escapeXml(profile.fullName)}">
                      <div class="profile-inline-actions">
                        <button type="button" class="btn-inline-save" data-save-field="fullName">Save</button>
                        <button type="button" class="btn-inline-cancel" data-cancel-field="fullName">Cancel</button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Email Row (Read-Only) -->
                <div class="profile-field-row">
                  <div class="profile-field-label">Email</div>
                  <div class="profile-field-content">
                    <div class="profile-field-view">
                      <span class="profile-field-value"><c:out value="${profile.email}" /></span>
                      <span class="profile-readonly-badge">Verified</span>
                    </div>
                  </div>
                </div>

                <!-- Bio Row -->
                <div class="profile-field-row" data-field="bio">
                  <div class="profile-field-label">Bio</div>
                  <div class="profile-field-content">
                    <div class="profile-field-view">
                      <span class="profile-field-value ${empty profile.bio ? 'is-empty' : ''}" id="view-bio">
                        <c:out value="${not empty profile.bio ? profile.bio : 'Add a short bio...'}" />
                      </span>
                      <button type="button" class="btn-inline-edit" data-edit-field="bio">Edit</button>
                    </div>
                    <div class="profile-field-edit hidden" id="edit-box-bio">
                      <textarea id="input-bio" class="profile-inline-textarea" rows="2" maxlength="500" placeholder="Write a short bio...">${fn:escapeXml(profile.bio)}</textarea>
                      <div class="profile-inline-actions">
                        <button type="button" class="btn-inline-save" data-save-field="bio">Save</button>
                        <button type="button" class="btn-inline-cancel" data-cancel-field="bio">Cancel</button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Phone Row -->
                <div class="profile-field-row" data-field="phone">
                  <div class="profile-field-label">Phone</div>
                  <div class="profile-field-content">
                    <div class="profile-field-view">
                      <span class="profile-field-value ${empty profile.phone ? 'is-empty' : ''}" id="view-phone">
                        <c:out value="${not empty profile.phone ? profile.phone : 'Not provided'}" />
                      </span>
                      <button type="button" class="btn-inline-edit" data-edit-field="phone">Edit</button>
                    </div>
                    <div class="profile-field-edit hidden" id="edit-box-phone">
                      <input type="text" id="input-phone" class="profile-inline-input" maxlength="30" placeholder="+95 9..." value="${fn:escapeXml(profile.phone)}">
                      <div class="profile-inline-actions">
                        <button type="button" class="btn-inline-save" data-save-field="phone">Save</button>
                        <button type="button" class="btn-inline-cancel" data-cancel-field="phone">Cancel</button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Timezone Row -->
                <div class="profile-field-row" data-field="timezone">
                  <div class="profile-field-label">Timezone</div>
                  <div class="profile-field-content">
                    <div class="profile-field-view">
                      <span class="profile-field-value" id="view-timezone"><c:out value="${profile.timezone}" /></span>
                      <button type="button" class="btn-inline-edit" data-edit-field="timezone">Edit</button>
                    </div>
                    <div class="profile-field-edit hidden" id="edit-box-timezone">
                      <div class="profile-timezone-edit-row">
                        <select id="input-timezone" class="profile-inline-input">
                          <c:forEach var="tz" items="${availableTimezones}">
                            <option value="${fn:escapeXml(tz)}" <c:if test="${profile.timezone eq tz}">selected</c:if>>
                              <c:out value="${tz}" />
                            </option>
                          </c:forEach>
                        </select>
                        <button type="button" id="detect-timezone-btn" class="btn-detect-tz">Detect browser timezone</button>
                      </div>
                      <div class="profile-inline-actions">
                        <button type="button" class="btn-inline-save" data-save-field="timezone">Save</button>
                        <button type="button" class="btn-inline-cancel" data-cancel-field="timezone">Cancel</button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              </section>

              <!-- Account & Activity Overview Card -->
              <section class="profile-card profile-overview-card">
                <div>
                  <header class="profile-card-header">
                    <h2 class="profile-section-title">Account &amp; Activity Overview</h2>
                    <p class="profile-section-subtitle">
                      Member since <strong><c:out value="${profile.memberSinceFormatted}" /></strong>
                    </p>
                  </header>

                  <div class="profile-stats-row">
                    <div class="profile-stat-pill">
                      <span class="profile-stat-value">${teachingCount}</span>
                      <span class="profile-stat-label">Teaching Classes</span>
                    </div>
                    <div class="profile-stat-pill">
                      <span class="profile-stat-value">${enrolledCount}</span>
                      <span class="profile-stat-label">Enrolled Classes</span>
                    </div>
                    <div class="profile-stat-pill">
                      <span class="profile-stat-value">${unreadNotificationCount}</span>
                      <span class="profile-stat-label">Unread Notifications</span>
                    </div>
                  </div>
                </div>

                <div class="profile-quick-actions">
                  <a href="${pageContext.request.contextPath}/notifications" class="profile-quick-link">
                    Notification Center
                  </a>
                  <a href="${pageContext.request.contextPath}/classroom/archived" class="profile-quick-link">
                    Archived Classes
                  </a>
                </div>
              </section>
            </div>

            <!-- Right Column: Reminder Preferences + Collapsible Security & Password -->
            <div class="profile-right-stack">
              <section class="profile-card">
                <header class="profile-card-header">
                  <h2 class="profile-section-title">Deadline Reminder Preferences</h2>
                  <p class="profile-section-subtitle">Choose which assignment deadline alerts appear in your notification bell.</p>
                </header>

                <div class="profile-toggles-list">
                  <label class="profile-toggle-row">
                    <div>
                      <div class="profile-toggle-title">24-hour reminder</div>
                      <div class="profile-toggle-desc">Notify me 24 hours before an unsubmitted assignment is due.</div>
                    </div>
                    <input type="checkbox" class="pref-toggle-cb" id="pref-notify24h" <c:if test="${profile.notify24h}">checked</c:if>>
                  </label>

                  <label class="profile-toggle-row">
                    <div>
                      <div class="profile-toggle-title">2-hour warning</div>
                      <div class="profile-toggle-desc">Notify me 2 hours before the submission deadline.</div>
                    </div>
                    <input type="checkbox" class="pref-toggle-cb" id="pref-notify2h" <c:if test="${profile.notify2h}">checked</c:if>>
                  </label>

                  <label class="profile-toggle-row">
                    <div>
                      <div class="profile-toggle-title">1-hour urgent warning</div>
                      <div class="profile-toggle-desc">Send an urgent reminder 1 hour before the assignment closes.</div>
                    </div>
                    <input type="checkbox" class="pref-toggle-cb" id="pref-notify1h" <c:if test="${profile.notify1h}">checked</c:if>>
                  </label>

                  <label class="profile-toggle-row">
                    <div>
                      <div class="profile-toggle-title">Overdue alert</div>
                      <div class="profile-toggle-desc">Alert me if an assignment deadline passes without a submission.</div>
                    </div>
                    <input type="checkbox" class="pref-toggle-cb" id="pref-notifyOverdue" <c:if test="${profile.notifyOverdue}">checked</c:if>>
                  </label>
                </div>
              </section>

              <section id="security-password-card" class="profile-card">
                <button type="button"
                        id="toggle-password-accordion-btn"
                        class="profile-accordion-trigger"
                        aria-expanded="false"
                        aria-controls="password-accordion-body">
                  <div>
                    <h2 class="profile-section-title">Security &amp; Password</h2>
                    <p class="profile-section-subtitle">Update your account password</p>
                  </div>
                  <svg class="accordion-chevron" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <polyline points="6 9 12 15 18 9" />
                  </svg>
                </button>

                <div id="password-accordion-body" class="profile-accordion-body hidden">
                  <form id="change-password-form" class="profile-password-form">
                    <div class="profile-pw-group">
                      <label for="current-password" class="profile-pw-label">Current password</label>
                      <div class="profile-pw-wrap">
                        <input type="password" id="current-password" name="currentPassword" class="profile-inline-input" required>
                        <button type="button" class="pw-eye-btn" data-target="current-password" aria-label="Toggle password visibility">Show</button>
                      </div>
                    </div>

                    <div class="profile-pw-group">
                      <label for="new-password" class="profile-pw-label">New password</label>
                      <div class="profile-pw-wrap">
                        <input type="password" id="new-password" name="newPassword" class="profile-inline-input" minlength="8" required>
                        <button type="button" class="pw-eye-btn" data-target="new-password" aria-label="Toggle password visibility">Show</button>
                      </div>
                    </div>

                    <div class="profile-pw-group">
                      <label for="confirm-password" class="profile-pw-label">Confirm new password</label>
                      <div class="profile-pw-wrap">
                        <input type="password" id="confirm-password" name="confirmPassword" class="profile-inline-input" minlength="8" required>
                        <button type="button" class="pw-eye-btn" data-target="confirm-password" aria-label="Toggle password visibility">Show</button>
                      </div>
                    </div>

                    <div class="profile-pw-footer">
                      <button type="submit" id="save-password-btn" class="btn-inline-save">Update password</button>
                    </div>
                    <div class="profile-forgot-password">
                      <a href="${pageContext.request.contextPath}/forgot-password">Forgot your password?</a>
                    </div>
                  </form>
                </div>
              </section>
            </div>
          </div>

        </main>

        <jsp:include page="../layout/footer.jsp" />
      </div>
    </div>
  </div>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/profile.js?v=2"></script>
</body>
</html>
