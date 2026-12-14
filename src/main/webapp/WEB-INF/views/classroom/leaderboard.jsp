<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${classroom.className}" /> — Leaderboard | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=5">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classwork.css?v=1">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/grading.css?v=1">
</head>
<body>

  <div class="app-shell">
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="classroom-container classwork-container"
              data-classroom-id="${classroom.id}"
              data-flash-success="${fn:escapeXml(successMessage)}"
              data-flash-error="${fn:escapeXml(errorMessage)}">

          <!-- ==================== 5-TAB SUB-NAVIGATION ==================== -->
          <nav class="classroom-tabs" aria-label="Classroom sections">
            <a href="${pageContext.request.contextPath}/classroom/stream?id=${classroom.id}" class="classroom-tab">Stream</a>
            <a href="${pageContext.request.contextPath}/classroom/classwork?id=${classroom.id}" class="classroom-tab">Classwork</a>
            <a href="${pageContext.request.contextPath}/classroom/people?id=${classroom.id}" class="classroom-tab">People</a>
            <a href="${pageContext.request.contextPath}/classroom/grades?id=${classroom.id}" class="classroom-tab">Grades</a>
            <a href="${pageContext.request.contextPath}/classroom/leaderboard?id=${classroom.id}" class="classroom-tab active">Leaderboard</a>
          </nav>

          <!-- ==================== HEADER & PERIOD FILTER ==================== -->
          <div class="gr-header-bar">
            <div class="cw-tab-page-header" style="padding:0;">
              <h1 class="cw-tab-page-title"><c:out value="${classroom.className}" /> — Leaderboard</h1>
              <div class="cw-tab-page-meta">
                <span>Showing standings for <strong><c:out value="${page.selectedPeriodLabel}" /></strong></span>
              </div>
            </div>

            <form method="get" action="${pageContext.request.contextPath}/classroom/leaderboard" class="gr-header-actions">
              <input type="hidden" name="id" value="${classroom.id}" />
              <select name="periodId" class="cw-input" style="width:auto; min-width:200px;" onchange="this.form.submit()">
                <option value="">All Graded Work</option>
                <c:forEach var="p" items="${page.periods}">
                  <option value="${p.id}" ${page.selectedPeriodId eq p.id ? 'selected' : ''}>
                    <c:out value="${p.periodName}" />
                  </option>
                </c:forEach>
              </select>
            </form>
          </div>

          <c:choose>
            <c:when test="${empty page.standings}">
              <div class="cw-empty-state">
                <h3>No student standings yet</h3>
                <p>Once students enroll and receive grades, monthly rankings will appear here.</p>
              </div>
            </c:when>
            <c:otherwise>
              <!-- ==================== TOP 3 PODIUM ==================== -->
              <div class="lb-podium-grid">
                <c:choose>
                  <c:when test="${fn:length(page.podiumTop3) >= 2}">
                    <c:set var="second" value="${page.podiumTop3[1]}" />
                    <div class="lb-podium-card">
                      <div class="lb-podium-avatar"><c:out value="${second.avatarInitials}" /></div>
                      <div class="lb-rank-badge lb-rank-silver">Silver #2</div>
                      <div class="lb-podium-name"><c:out value="${second.studentName}" /></div>
                      <div class="lb-podium-pts"><c:out value="${second.totalPointsDisplay}" /></div>
                    </div>
                  </c:when>
                  <c:otherwise><div></div></c:otherwise>
                </c:choose>

                <c:if test="${fn:length(page.podiumTop3) >= 1}">
                  <c:set var="first" value="${page.podiumTop3[0]}" />
                  <div class="lb-podium-card is-first">
                    <div class="lb-podium-avatar"><c:out value="${first.avatarInitials}" /></div>
                    <div class="lb-rank-badge lb-rank-gold">Gold #1</div>
                    <div class="lb-podium-name"><c:out value="${first.studentName}" /></div>
                    <div class="lb-podium-pts"><c:out value="${first.totalPointsDisplay}" /></div>
                  </div>
                </c:if>

                <c:choose>
                  <c:when test="${fn:length(page.podiumTop3) >= 3}">
                    <c:set var="third" value="${page.podiumTop3[2]}" />
                    <div class="lb-podium-card">
                      <div class="lb-podium-avatar"><c:out value="${third.avatarInitials}" /></div>
                      <div class="lb-rank-badge lb-rank-bronze">Bronze #3</div>
                      <div class="lb-podium-name"><c:out value="${third.studentName}" /></div>
                      <div class="lb-podium-pts"><c:out value="${third.totalPointsDisplay}" /></div>
                    </div>
                  </c:when>
                  <c:otherwise><div></div></c:otherwise>
                </c:choose>
              </div>

              <!-- ==================== STUDENT PERSONAL RANK BANNER ==================== -->
              <c:if test="${not isTeacherOrOwner and page.currentStudentRank != null}">
                <div class="lb-progress-banner">
                  <div>
                    <div style="font-weight:800; color:#1e3a8a; font-size:0.98rem;">
                      Your Current Rank: #${page.currentStudentRank} — <c:out value="${page.currentStudentGapToTop10}" />
                    </div>
                    <div style="font-size:0.82rem; color:#475569; margin-top:2px;">
                      <c:out value="${page.currentStudentPointsDisplay}" /> earned · Top 10 threshold: <c:out value="${page.currentStudentTop10ThresholdDisplay}" />
                    </div>
                  </div>
                  <div>
                    <div style="display:flex; justify-content:space-between; font-size:0.78rem; font-weight:700; color:#1d4ed8;">
                      <span>Top 10 Progress</span>
                      <span>${page.currentStudentProgressPercent}%</span>
                    </div>
                    <div class="lb-progress-track">
                      <div class="lb-progress-fill" style="width:${page.currentStudentProgressPercent}%;"></div>
                    </div>
                  </div>
                </div>
              </c:if>

              <!-- ==================== FULL STANDINGS TABLE ==================== -->
              <div class="gr-matrix-card">
                <div style="padding:14px 18px; border-bottom:1px solid #e2e8f0; display:flex; justify-content:space-between; align-items:center;">
                  <strong style="font-size:0.95rem; color:#0f172a;">Class Standings</strong>
                  <span style="font-size:0.8rem; color:#64748b;">${fn:length(page.standings)} students</span>
                </div>
                <div class="gr-matrix-scroll">
                  <table class="gr-matrix-table">
                    <thead>
                      <tr>
                        <th style="width:76px;">Rank</th>
                        <th>Student</th>
                        <th>Completed</th>
                        <th>Avg. Score</th>
                        <th style="text-align:right;">Total Points</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="entry" items="${page.standings}">
                        <tr class="${entry.currentUser ? 'lb-row-me' : ''}">
                          <td style="font-weight:800; color:#334155;">#${entry.rank}</td>
                          <td>
                            <div class="gr-student-cell">
                              <span class="gr-avatar"><c:out value="${entry.avatarInitials}" /></span>
                              <span class="gr-student-name">
                                <c:out value="${entry.studentName}" />
                                <c:if test="${entry.currentUser}">
                                  <span class="gr-pill gr-pill-blue" style="margin-left:6px;">You</span>
                                </c:if>
                              </span>
                            </div>
                          </td>
                          <td>
                            <span class="gr-pill gr-pill-green"><c:out value="${entry.completedDisplay}" /></span>
                          </td>
                          <td>
                            <span class="gr-pill gr-pill-blue"><c:out value="${entry.avgScoreDisplay}" /></span>
                          </td>
                          <td style="text-align:right; font-weight:800; color:#0f172a;">
                            <c:out value="${entry.totalPointsDisplay}" />
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>
              </div>
            </c:otherwise>
          </c:choose>
        </main>
      </div>
    </div>
  </div>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
</body>
</html>
