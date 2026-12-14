<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${not empty pageTitle ? pageTitle : 'Join class | Global Classroom'}" /></title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=5">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/people.css?v=7">
</head>
<body class="invite-accept-page">

  <header class="invite-accept-topbar">
    <a href="${pageContext.request.contextPath}/dashboard" class="invite-accept-brand-link">
      <div class="brand-icon-box ace-nav-badge">
        <span class="ace-nav-monogram">ACE</span>
      </div>
      <div class="brand-text">
        <span>Global</span> <span class="brand-text-primary">Classroom</span>
      </div>
    </a>

    <c:if test="${not empty invite.signedInEmail}">
      <div class="invite-accept-topbar-user">
        <div class="invite-topbar-user-text">
          <span class="invite-topbar-user-name"><c:out value="${invite.signedInName}" /></span>
          <span class="invite-topbar-user-email"><c:out value="${invite.signedInEmail}" /></span>
        </div>
        <span class="person-avatar"><c:out value="${invite.signedInInitial}" /></span>
      </div>
    </c:if>
  </header>

  <main class="invite-accept-shell">
    <c:choose>
      <c:when test="${not invite.valid}">
        <div class="invite-student-card">
          <div class="invite-student-frame">
            <h1 class="invite-accept-heading">Invitation unavailable</h1>
            <p class="invite-accept-desc"><c:out value="${invite.errorMessage}" /></p>
            <div class="invite-student-actions">
              <a href="${pageContext.request.contextPath}/dashboard" class="invite-primary-pill-btn" style="text-decoration:none;">Go to Dashboard</a>
            </div>
          </div>
        </div>
      </c:when>

      <c:when test="${invite.coTeacherInvite}">
        <!-- CO-TEACHER: PRESTIGIOUS ORNAMENTAL FRAMED CARD -->
        <div class="invite-ornamental-card">
          <div class="invite-ornamental-outer-frame">
            <div class="invite-ornamental-inner-frame">
              <c:if test="${not empty errorMessage}">
                <div class="invite-ornamental-error" role="alert">
                  <span><c:out value="${errorMessage}" /></span>
                </div>
              </c:if>

              <div class="invite-ornamental-brand">
                <div class="brand-icon-box ace-nav-badge">
                  <span class="ace-nav-monogram">ACE</span>
                </div>
                <div class="invite-ornamental-brand-text">
                  <span>Global</span> <span class="brand-accent-blue">Classroom</span>
                </div>
              </div>

              <div class="invite-ornamental-kicker">
                <span class="kicker-rule"></span>
                <span class="kicker-text">WE INVITE YOU TO CO-TEACH</span>
                <span class="kicker-rule"></span>
              </div>

              <h1 class="invite-ornamental-classname"><c:out value="${invite.className}" /></h1>
              <c:if test="${not empty invite.section}">
                <p class="invite-ornamental-section"><c:out value="${invite.section}" /></p>
              </c:if>

              <p class="invite-ornamental-inviter">
                Invited by <strong><c:out value="${invite.inviterName}" /></strong> (<c:out value="${invite.inviterEmail}" />)
              </p>

              <div class="invite-dark-account-box">
                <div class="invite-account-meta">
                  <span class="invite-dark-label">Signed in as</span>
                  <div class="invite-account-user">
                    <span class="person-avatar"><c:out value="${invite.signedInInitial}" /></span>
                    <div class="invite-dark-user-text">
                      <div class="invite-dark-name"><c:out value="${invite.signedInName}" /></div>
                      <div class="invite-dark-email"><c:out value="${invite.signedInEmail}" /></div>
                    </div>
                  </div>
                </div>
                <a href="${pageContext.request.contextPath}/classroom/invite/switch-account?token=${fn:escapeXml(invite.token)}"
                   class="invite-dark-switch-btn">
                  Switch account
                </a>
              </div>

              <c:if test="${not invite.emailMatches}">
                <div class="invite-dark-mismatch-warning" role="alert">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                    <line x1="12" y1="9" x2="12" y2="13"/>
                    <line x1="12" y1="17" x2="12.01" y2="17"/>
                  </svg>
                  <span>
                    This invitation was sent to <strong><c:out value="${invite.invitedEmail}" /></strong>.
                    Please switch account to accept.
                  </span>
                </div>
              </c:if>

              <form action="${pageContext.request.contextPath}/classroom/invite/accept" method="post" class="invite-accept-form">
                <input type="hidden" name="token" value="${fn:escapeXml(invite.token)}">
                <div class="invite-ornamental-actions">
                  <a href="${pageContext.request.contextPath}/dashboard" class="invite-dark-cancel-btn">Cancel</a>
                  <button type="submit"
                          class="invite-gold-accept-btn"
                          <c:if test="${not invite.emailMatches}">disabled</c:if>>
                    Accept Invitation
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </c:when>

      <c:otherwise>
        <!-- STUDENT: SINGLE-FRAME ROYAL-BLUE EDITORIAL CARD -->
        <div class="invite-student-card">
          <div class="invite-student-frame">
            <c:if test="${not empty errorMessage}">
              <div class="alert-banner alert-error" style="width:100%;box-sizing:border-box;">
                <span><c:out value="${errorMessage}" /></span>
              </div>
            </c:if>

            <div class="invite-student-brand">
              <div class="brand-icon-box ace-nav-badge">
                <span class="ace-nav-monogram">ACE</span>
              </div>
              <div class="brand-text">
                <span>Global</span> <span class="brand-text-primary">Classroom</span>
              </div>
            </div>

            <div class="invite-student-kicker">
              <span class="student-kicker-rule"></span>
              <span class="student-kicker-text">YOU ARE INVITED TO JOIN</span>
              <span class="student-kicker-rule"></span>
            </div>

            <h1 class="invite-student-classname"><c:out value="${invite.className}" /></h1>
            <c:if test="${not empty invite.section}">
              <p class="invite-student-section"><c:out value="${invite.section}" /></p>
            </c:if>

            <p class="invite-student-inviter">
              Invited by <strong><c:out value="${invite.inviterName}" /></strong> (<c:out value="${invite.inviterEmail}" />)
            </p>

            <div class="invite-account-box" style="width:100%;box-sizing:border-box;text-align:left;">
              <div class="invite-account-meta">
                <span class="invite-account-label">Signed in as</span>
                <div class="invite-account-user">
                  <span class="person-avatar"><c:out value="${invite.signedInInitial}" /></span>
                  <div>
                    <div class="invite-account-name"><c:out value="${invite.signedInName}" /></div>
                    <div class="invite-account-email"><c:out value="${invite.signedInEmail}" /></div>
                  </div>
                </div>
              </div>
              <a href="${pageContext.request.contextPath}/classroom/invite/switch-account?token=${fn:escapeXml(invite.token)}"
                 class="btn-secondary invite-switch-btn">
                Switch account
              </a>
            </div>

            <c:if test="${not invite.emailMatches}">
              <div class="invite-mismatch-warning" role="alert" style="width:100%;box-sizing:border-box;text-align:left;">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                  <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                  <line x1="12" y1="9" x2="12" y2="13"/>
                  <line x1="12" y1="17" x2="12.01" y2="17"/>
                </svg>
                <span>
                  This invitation was sent to <strong><c:out value="${invite.invitedEmail}" /></strong>.
                  Please switch account to accept.
                </span>
              </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/classroom/invite/accept" method="post" class="invite-accept-form" style="width:100%;">
              <input type="hidden" name="token" value="${fn:escapeXml(invite.token)}">
              <div class="invite-student-actions">
                <a href="${pageContext.request.contextPath}/dashboard" class="invite-cancel-btn">Cancel</a>
                <button type="submit"
                        class="invite-student-join-btn"
                        <c:if test="${not invite.emailMatches}">disabled</c:if>>
                  Join Class
                </button>
              </div>
            </form>
          </div>
        </div>
      </c:otherwise>
    </c:choose>
  </main>

</body>
</html>
