<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Calendar | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=6">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classwork.css?v=5">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/calendar.css?v=1">
</head>
<body>

  <div class="app-shell">
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="classroom-container cal-container"
              data-viewer-timezone="${fn:escapeXml(page.viewerTimezone)}">

          <div class="cal-toolbar">
            <div class="cal-toolbar-left">
              <h1 class="cal-title">Calendar</h1>
              <span class="cal-tz-pill"><c:out value="${page.viewerTimezone}" /></span>
              <div class="cal-nav-group">
                <button type="button" id="cal-today-btn" class="cal-nav-btn">Today</button>
                <button type="button" id="cal-prev-btn" class="cal-nav-btn is-icon" aria-label="Previous">&lsaquo;</button>
                <span id="cal-period-label" class="cal-period-label"></span>
                <button type="button" id="cal-next-btn" class="cal-nav-btn is-icon" aria-label="Next">&rsaquo;</button>
              </div>
            </div>

            <div class="cal-toolbar-right">
              <div class="cw-filter-group" role="tablist" aria-label="Calendar view mode">
                <button type="button" class="cw-filter-pill is-active" data-cal-view="month">Month</button>
                <button type="button" class="cw-filter-pill" data-cal-view="week">Week</button>
              </div>

              <select id="cal-class-filter" class="cw-status-select" aria-label="Filter by class">
                <option value="">All classes</option>
                <c:forEach var="cls" items="${page.filterClasses}">
                  <option value="${cls.id}" <c:if test="${page.selectedClassroomId != null and page.selectedClassroomId == cls.id}">selected</c:if>>
                    <c:out value="${cls.title}" />
                  </option>
                </c:forEach>
              </select>
            </div>
          </div>

          <div class="cal-legend">
            <span class="cal-legend-item"><span class="cal-legend-dot" style="background:#4f46e5;"></span>Teaching</span>
            <span class="cal-legend-item"><span class="cal-legend-dot" style="background:#2563eb;"></span>Assigned / Graded</span>
            <span class="cal-legend-item"><span class="cal-legend-dot" style="background:#16a34a;"></span>Turned In</span>
            <span class="cal-legend-item"><span class="cal-legend-dot" style="background:#b91c1c;"></span>Missing</span>
            <span class="cal-legend-item"><span class="cal-legend-dot" style="background:#7c3aed;"></span>Excused</span>
          </div>

          <!-- Hidden server-escaped event store -->
          <div id="cal-events-store" style="display:none;">
            <c:forEach var="ev" items="${page.events}">
              <span class="js-cal-event"
                    data-assignment-id="${ev.assignmentId}"
                    data-classroom-id="${ev.classroomId}"
                    data-class-name="${fn:escapeXml(ev.className)}"
                    data-title="${fn:escapeXml(ev.title)}"
                    data-date="${fn:escapeXml(ev.dueDateLocal)}"
                    data-time="${fn:escapeXml(ev.dueTimeFormatted)}"
                    data-due="${fn:escapeXml(ev.dueFormatted)}"
                    data-status="${fn:escapeXml(ev.status)}"
                    data-status-label="${fn:escapeXml(ev.statusLabel)}"
                    data-role-label="${fn:escapeXml(ev.roleLabel)}"
                    data-detail-url="${fn:escapeXml(ev.detailUrl)}"></span>
            </c:forEach>
          </div>

          <!-- MONTH VIEW -->
          <section id="cal-month-view" class="cal-month-wrap">
            <div class="cal-weekdays">
              <div class="cal-weekday">Sun</div>
              <div class="cal-weekday">Mon</div>
              <div class="cal-weekday">Tue</div>
              <div class="cal-weekday">Wed</div>
              <div class="cal-weekday">Thu</div>
              <div class="cal-weekday">Fri</div>
              <div class="cal-weekday">Sat</div>
            </div>
            <div id="cal-month-grid" class="cal-month-grid"></div>
          </section>

          <!-- WEEK VIEW -->
          <section id="cal-week-view" class="cal-week-grid" style="display:none;"></section>

        </main>
      </div>
    </div>
  </div>

  <!-- DAY DEADLINES MODAL (+N more) -->
  <div id="cal-day-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="cal-day-modal-title">
    <div class="cw-modal-dialog cw-modal-box is-compact">
      <header class="cw-modal-header">
        <h2 id="cal-day-modal-title" class="cw-modal-title">Deadlines</h2>
        <button type="button" class="cw-modal-close js-close-day-modal" aria-label="Close">&times;</button>
      </header>
      <div id="cal-day-modal-body" class="cw-modal-body"></div>
      <footer class="cw-modal-footer">
        <button type="button" class="cw-btn-secondary js-close-day-modal">Close</button>
      </footer>
    </div>
  </div>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/calendar.js?v=1"></script>
</body>
</html>
