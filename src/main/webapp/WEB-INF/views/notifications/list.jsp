<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Notifications | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/notifications.css?v=3">
</head>
<body>

  <div class="app-shell">
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="notif-center-container" data-unread-count="${feed.unreadCount}">

          <header class="notif-center-header">
            <div>
              <h1 class="notif-center-title">Notifications</h1>
              <p id="notif-page-subtitle" class="notif-center-subtitle">
                <c:choose>
                  <c:when test="${feed.unreadCount > 0}">
                    ${feed.unreadCount} unread notification${feed.unreadCount == 1 ? '' : 's'}
                  </c:when>
                  <c:otherwise>You're all caught up</c:otherwise>
                </c:choose>
              </p>
            </div>

            <div class="notif-header-actions">
              <button type="button" id="page-mark-all-read-btn"
                      class="notif-action-btn is-primary ${feed.unreadCount == 0 ? 'hidden' : ''}">
                Mark all as read
              </button>
              <button type="button" id="page-clear-read-btn"
                      class="notif-action-btn ${empty feed.items ? 'hidden' : ''}">
                Clear read history
              </button>
              <button type="button" id="page-clear-all-btn"
                      class="notif-action-btn is-danger ${empty feed.items ? 'hidden' : ''}">
                Clear all
              </button>
            </div>
          </header>

          <div class="notif-filter-tabs" role="tablist">
            <button type="button" class="notif-filter-tab active" data-filter="all">All</button>
            <button type="button" class="notif-filter-tab" data-filter="unread">
              Unread <span id="tab-unread-count" class="notif-tab-pill ${feed.unreadCount == 0 ? 'hidden' : ''}">${feed.unreadCount}</span>
            </button>
            <c:if test="${feed.classOwner or feed.reportAbuseCount > 0}">
              <button type="button" class="notif-filter-tab is-report-tab" data-filter="report_abuse">
                Report abuse <span id="tab-report-abuse-count" class="notif-tab-pill is-danger-pill ${feed.reportAbuseCount == 0 ? 'hidden' : ''}">${feed.reportAbuseCount}</span>
              </button>
            </c:if>
          </div>

          <c:if test="${feed.classOwner or feed.reportAbuseCount > 0}">
            <section id="report-abuse-owner-section" class="report-abuse-owner-section ${feed.reportAbuseCount == 0 ? 'hidden' : ''}">
              <div class="report-abuse-section-header">
                <div class="report-abuse-section-title-wrap">
                  <span class="report-abuse-badge">Owner Moderation</span>
                  <h2 class="report-abuse-section-title">Report abuse</h2>
                </div>
                <span class="report-abuse-section-hint">Review flagged posts in the stream or mute members from People.</span>
              </div>
              <div id="report-abuse-list" class="notif-center-list">
                <c:forEach var="item" items="${feed.items}">
                  <c:if test="${item.notificationType eq 'REPORT_ABUSE'}">
                    <article class="notif-row-card is-report-abuse ${item.read ? '' : 'is-unread'}"
                             data-id="${item.id}"
                             data-read="${item.read}"
                             data-type="${fn:escapeXml(item.notificationType)}"
                             data-title="${fn:escapeXml(item.title)}"
                             data-time="${fn:escapeXml(item.relativeTime)} · ${fn:escapeXml(item.createdAtFormatted)}"
                             data-target-url="${fn:escapeXml(item.targetUrl)}">
                      <div class="notif-row-main">
                        <div class="notif-row-title-line">
                          <c:if test="${not item.read}">
                            <span class="notif-row-dot is-danger-dot" aria-hidden="true"></span>
                          </c:if>
                          <h2 class="notif-row-title" data-raw-title="${fn:escapeXml(item.title)}"><c:out value="${item.title}" /></h2>
                        </div>
                        <p class="notif-row-msg" data-raw-msg="${fn:escapeXml(item.message)}"><c:out value="${item.message}" /></p>
                        <span class="notif-row-time">
                          <c:out value="${item.relativeTime}" /> &middot; <c:out value="${item.createdAtFormatted}" />
                        </span>
                      </div>

                      <div class="notif-row-actions">
                        <a href="${pageContext.request.contextPath}${fn:escapeXml(item.targetUrl)}"
                           class="notif-row-btn is-review-link review-reported-post-link"
                           data-id="${item.id}">Review post</a>
                        <c:if test="${not empty item.peopleUrl}">
                          <a href="${pageContext.request.contextPath}${fn:escapeXml(item.peopleUrl)}"
                             class="notif-row-btn is-people-link"
                             onclick="event.stopPropagation();">People / Mute</a>
                        </c:if>
                        <c:choose>
                          <c:when test="${not item.read}">
                            <button type="button" class="notif-row-btn mark-single-read-btn" data-id="${item.id}">
                              Mark as read
                            </button>
                          </c:when>
                          <c:otherwise>
                            <button type="button" class="notif-row-btn mark-single-unread-btn" data-id="${item.id}">
                              Mark as unread
                            </button>
                          </c:otherwise>
                        </c:choose>
                        <button type="button" class="notif-row-btn is-delete delete-single-notif-btn" data-id="${item.id}" aria-label="Delete notification">
                          Delete
                        </button>
                      </div>
                    </article>
                  </c:if>
                </c:forEach>
              </div>
            </section>
          </c:if>

          <section id="notif-center-list" class="notif-center-list">
            <c:forEach var="item" items="${feed.items}">
              <c:if test="${item.notificationType ne 'REPORT_ABUSE'}">
                <article class="notif-row-card ${item.read ? '' : 'is-unread'}"
                         data-id="${item.id}"
                         data-read="${item.read}"
                         data-type="${fn:escapeXml(item.notificationType)}"
                         data-title="${fn:escapeXml(item.title)}"
                         data-time="${fn:escapeXml(item.relativeTime)} · ${fn:escapeXml(item.createdAtFormatted)}"
                         data-target-url="${fn:escapeXml(item.targetUrl)}">
                  <div class="notif-row-main">
                    <div class="notif-row-title-line">
                      <c:if test="${not item.read}">
                        <span class="notif-row-dot" aria-hidden="true"></span>
                      </c:if>
                      <h2 class="notif-row-title" data-raw-title="${fn:escapeXml(item.title)}"><c:out value="${item.title}" /></h2>
                    </div>
                    <p class="notif-row-msg" data-raw-msg="${fn:escapeXml(item.message)}"><c:out value="${item.message}" /></p>
                    <span class="notif-row-time">
                      <c:out value="${item.relativeTime}" /> &middot; <c:out value="${item.createdAtFormatted}" />
                    </span>
                  </div>

                  <div class="notif-row-actions">
                    <c:choose>
                      <c:when test="${not item.read}">
                        <button type="button" class="notif-row-btn mark-single-read-btn" data-id="${item.id}">
                          Mark as read
                        </button>
                      </c:when>
                      <c:otherwise>
                        <button type="button" class="notif-row-btn mark-single-unread-btn" data-id="${item.id}">
                          Mark as unread
                        </button>
                      </c:otherwise>
                    </c:choose>
                    <button type="button" class="notif-row-btn is-delete delete-single-notif-btn" data-id="${item.id}" aria-label="Delete notification">
                      Delete
                    </button>
                  </div>
                </article>
              </c:if>
            </c:forEach>
          </section>

          <div id="notif-empty-state" class="notif-empty-card ${empty feed.items ? '' : 'hidden'}">
            <p id="notif-empty-text">You're all caught up — no notifications yet.</p>
          </div>

        </main>

        <jsp:include page="../layout/footer.jsp" />
      </div>
    </div>
  </div>

  <!-- Notification Detail Modal (for removed-from-class / non-navigable alerts) -->
  <div id="notif-detail-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="notif-detail-title">
    <div class="modal-box notif-detail-modal-box">
      <div class="modal-header">
        <h2 id="notif-detail-title" class="modal-title">Notification</h2>
        <button type="button" class="icon-btn" id="close-notif-detail-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>
      <div class="notif-detail-body">
        <p id="notif-detail-message" class="notif-detail-message"></p>
        <span id="notif-detail-time" class="notif-row-time"></span>
      </div>
      <div class="modal-footer">
        <button type="button" id="cancel-notif-detail-btn" class="notif-action-btn">Close</button>
        <a href="${pageContext.request.contextPath}/dashboard" class="notif-action-btn is-primary" style="text-decoration:none;">
          Go to Dashboard
        </a>
      </div>
    </div>
  </div>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/notifications.js?v=4"></script>
</body>
</html>
