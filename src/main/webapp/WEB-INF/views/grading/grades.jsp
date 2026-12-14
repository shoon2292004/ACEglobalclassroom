<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${classroom.className}" /> — Grades | Global Classroom</title>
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

          <c:if test="${not empty successMessage}">
            <div class="alert-banner alert-success"><span><c:out value="${successMessage}" /></span></div>
          </c:if>
          <c:if test="${not empty errorMessage}">
            <div class="alert-banner alert-error"><span><c:out value="${errorMessage}" /></span></div>
          </c:if>

          <!-- ==================== 5-TAB SUB-NAVIGATION ==================== -->
          <nav class="classroom-tabs" aria-label="Classroom sections">
            <a href="${pageContext.request.contextPath}/classroom/stream?id=${classroom.id}" class="classroom-tab">Stream</a>
            <a href="${pageContext.request.contextPath}/classroom/classwork?id=${classroom.id}" class="classroom-tab">Classwork</a>
            <a href="${pageContext.request.contextPath}/classroom/people?id=${classroom.id}" class="classroom-tab">People</a>
            <a href="${pageContext.request.contextPath}/classroom/grades?id=${classroom.id}" class="classroom-tab active">Grades</a>
            <a href="${pageContext.request.contextPath}/classroom/leaderboard?id=${classroom.id}" class="classroom-tab">Leaderboard</a>
          </nav>

          <!-- ==================== HEADER & ACTIONS ==================== -->
          <div class="gr-header-bar">
            <div class="cw-tab-page-header" style="padding:0;">
              <h1 class="cw-tab-page-title"><c:out value="${classroom.className}" /> — Grades</h1>
              <div class="cw-tab-page-meta">
                <c:if test="${not empty classroom.section}"><span><c:out value="${classroom.section}" /></span></c:if>
                <c:if test="${not empty classroom.section and not empty classroom.subject}"><span> · </span></c:if>
                <c:if test="${not empty classroom.subject}"><span><c:out value="${classroom.subject}" /></span></c:if>
              </div>
            </div>

            <div class="gr-header-actions">
              <c:if test="${isOwner or isStudent}">
                <a href="${pageContext.request.contextPath}/classroom/reportcard?id=${classroom.id}" class="cw-btn-primary">Monthly Report Cards</a>
              </c:if>
              <c:if test="${isTeacherOrOwner}">
                <a href="${pageContext.request.contextPath}/classroom/grades/export?id=${classroom.id}" class="cw-btn-secondary">
                  Export CSV
                </a>
              </c:if>
            </div>
          </div>

          <c:choose>
            <c:when test="${isTeacherOrOwner}">
              <!-- ==================== TEACHER / OWNER GRADEBOOK MATRIX ==================== -->
              <c:choose>
                <c:when test="${empty page.columns}">
                  <div class="cw-empty-state">
                    <h3>No assignments yet</h3>
                    <p>Create assignments in the Classwork tab to start tracking student grades here.</p>
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="gr-matrix-card">
                    <div class="gr-matrix-scroll gr-teacher-matrix-scroll">
                      <table class="gr-matrix-table gr-teacher-matrix-table">
                        <thead>
                          <tr>
                            <th class="gr-sticky-col">
                              <div style="font-size:0.9rem; font-weight:700; color:#0f172a;">Students</div>
                              <div style="font-size:0.75rem; color:#64748b; font-weight:500;">${page.enrolledCount} enrolled</div>
                            </th>
                            <c:forEach var="col" items="${page.columns}">
                              <th class="gr-assignment-col">
                                <div class="gr-col-due"><c:out value="${col.dueFormatted}" /></div>
                                <a href="${pageContext.request.contextPath}/assignment/detail?id=${col.assignmentId}&from=grades"
                                   class="gr-col-title">
                                  <c:out value="${col.title}" />
                                </a>
                                <div class="gr-col-meta">
                                  <span>Out of ${col.maxScoreDisplay}</span>
                                  <c:if test="${not col.canManage}">
                                    <span class="gr-lock-badge" title="Created by ${fn:escapeXml(col.authorName)}">Read-only</span>
                                  </c:if>
                                </div>
                              </th>
                            </c:forEach>
                            <th class="gr-summary-col">
                              <div class="gr-col-due">Summary</div>
                              <div style="font-size:0.88rem; font-weight:700; color:#0f172a;">Overall %</div>
                              <div class="gr-col-meta"><span>Graded work</span></div>
                            </th>
                            <th class="gr-scale-col">
                              <div class="gr-col-due">Scale</div>
                              <div style="font-size:0.88rem; font-weight:700; color:#0f172a;">Grade</div>
                              <div class="gr-col-meta"><span>Letter</span></div>
                            </th>
                          </tr>
                        </thead>
                        <tbody>
                          <!-- Class Average Row -->
                          <tr class="gr-avg-row">
                            <td class="gr-sticky-col">Class average</td>
                            <c:forEach var="col" items="${page.columns}">
                              <td>
                                <c:out value="${col.classAverageDisplay}" />
                                <c:if test="${col.classAveragePercent ne '—'}">
                                  <span style="font-size:0.74rem; color:#475569; font-weight:600;"> (<c:out value="${col.classAveragePercent}" />)</span>
                                </c:if>
                              </td>
                            </c:forEach>
                            <td class="gr-summary-col"><c:out value="${page.overallClassAverageDisplay}" /></td>
                            <td class="gr-scale-col">—</td>
                          </tr>

                          <c:forEach var="row" items="${page.rows}">
                            <tr>
                              <td class="gr-sticky-col">
                                <div class="gr-student-cell">
                                  <span class="gr-avatar"><c:out value="${row.avatarInitials}" /></span>
                                  <div>
                                    <div class="gr-student-name"><c:out value="${row.studentName}" /></div>
                                    <div style="font-size:0.74rem; color:#64748b;"><c:out value="${row.studentEmail}" /></div>
                                  </div>
                                </div>
                              </td>

                              <c:forEach var="cell" items="${row.cells}">
                                <td>
                                  <c:choose>
                                    <c:when test="${cell.status eq 'NOT_ASSIGNED'}">
                                      <span style="color:#94a3b8;">—</span>
                                    </c:when>
                                    <c:when test="${cell.graded}">
                                      <div style="display:flex; align-items:center; gap:4px;">
                                        <a href="${pageContext.request.contextPath}/assignment/detail?id=${cell.assignmentId}&studentId=${row.studentId}&from=grades"
                                           class="gr-cell-link">
                                          <c:out value="${cell.scoreDisplay}" />
                                        </a>
                                        <c:if test="${cell.hasHistory}">
                                          <button type="button"
                                                  class="gr-history-btn js-grade-history-btn"
                                                  data-record-id="${cell.recordId}"
                                                  data-assignment-title="${fn:escapeXml(col.title)}"
                                                  data-student-name="${fn:escapeXml(row.studentName)}"
                                                  title="View grade change history"
                                                  aria-label="Grade change history">
                                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                              <circle cx="12" cy="12" r="10"></circle>
                                              <polyline points="12 6 12 12 16 14"></polyline>
                                            </svg>
                                          </button>
                                        </c:if>
                                      </div>
                                    </c:when>
                                    <c:when test="${cell.turnedIn}">
                                      <a href="${pageContext.request.contextPath}/assignment/detail?id=${cell.assignmentId}&studentId=${row.studentId}&from=grades"
                                         class="gr-cell-link">
                                        <span class="gr-pill gr-pill-green">Turned in</span>
                                      </a>
                                    </c:when>
                                    <c:when test="${cell.missing}">
                                      <a href="${pageContext.request.contextPath}/assignment/detail?id=${cell.assignmentId}&studentId=${row.studentId}&from=grades"
                                         class="gr-cell-link">
                                        <span class="gr-pill gr-pill-red">Missing</span>
                                      </a>
                                    </c:when>
                                    <c:when test="${cell.excused}">
                                      <a href="${pageContext.request.contextPath}/assignment/detail?id=${cell.assignmentId}&studentId=${row.studentId}&from=grades"
                                         class="gr-cell-link">
                                        <span class="gr-pill gr-pill-purple">Excused</span>
                                      </a>
                                      <c:if test="${cell.hasHistory}">
                                        <button type="button" class="gr-history-btn js-grade-history-btn" data-record-id="${cell.recordId}" data-student-name="${fn:escapeXml(row.studentName)}" data-assignment-title="${fn:escapeXml(col.title)}" title="View grade change history" aria-label="Grade change history">View Log</button>
                                      </c:if>
                                    </c:when>
                                    <c:otherwise>
                                      <a href="${pageContext.request.contextPath}/assignment/detail?id=${cell.assignmentId}&studentId=${row.studentId}&from=grades"
                                         class="gr-cell-link">
                                        <span class="gr-pill gr-pill-slate">Assigned</span>
                                      </a>
                                    </c:otherwise>
                                  </c:choose>
                                </td>
                              </c:forEach>

                              <td class="gr-summary-col">
                                <span class="gr-overall-badge"><c:out value="${row.overallPercentDisplay}" /></span>
                              </td>
                              <td class="gr-scale-col">
                                <span class="gr-letter-chip"><c:out value="${row.overallLetterGrade}" /></span>
                              </td>
                            </tr>
                          </c:forEach>
                        </tbody>
                      </table>
                    </div>
                  </div>
                </c:otherwise>
              </c:choose>
            </c:when>

            <c:otherwise>
              <!-- ==================== STUDENT PERSONAL GRADES VIEW ==================== -->
              <c:choose>
                <c:when test="${empty page.rows or empty page.columns}">
                  <div class="cw-empty-state">
                    <h3>No graded assignments yet</h3>
                    <p>Your assignment scores and published monthly report cards will appear here.</p>
                  </div>
                </c:when>
                <c:otherwise>
                  <c:set var="myRow" value="${page.rows[0]}" />
                  <div class="gr-kpi-strip">
                    <div class="gr-kpi-card">
                      <div class="gr-kpi-label">Overall Average</div>
                      <div class="gr-kpi-value"><c:out value="${myRow.overallPercentDisplay}" /></div>
                    </div>
                    <div class="gr-kpi-card">
                      <div class="gr-kpi-label">Current Grade</div>
                      <div class="gr-kpi-value" style="color:#2563eb;"><c:out value="${myRow.overallLetterGrade}" /></div>
                    </div>
                    <div class="gr-kpi-card">
                      <div class="gr-kpi-label">Points Earned</div>
                      <div class="gr-kpi-value">${myRow.totalEarnedDisplay} / ${myRow.totalPossibleDisplay}</div>
                    </div>
                    <div class="gr-kpi-card">
                      <div class="gr-kpi-label">Missing Work</div>
                      <div class="gr-kpi-value" style="color:#b91c1c;">${myRow.missingCount}</div>
                    </div>
                  </div>

                  <div class="gr-matrix-card">
                    <div class="gr-matrix-scroll">
                      <table class="gr-matrix-table">
                        <thead>
                          <tr>
                            <th>Assignment</th>
                            <th>Due Date</th>
                            <th>Status</th>
                            <th>Score</th>
                            <th>Feedback</th>
                            <th style="text-align:right;">History</th>
                          </tr>
                        </thead>
                        <tbody>
                          <c:forEach var="col" items="${page.columns}" varStatus="st">
                            <c:set var="cell" value="${myRow.cells[st.index]}" />
                            <c:if test="${cell.status ne 'NOT_ASSIGNED'}">
                              <tr>
                                <td>
                                  <a href="${pageContext.request.contextPath}/assignment/detail?id=${col.assignmentId}&from=grades"
                                     class="gr-col-title" style="margin-bottom:0;">
                                    <c:out value="${col.title}" />
                                  </a>
                                </td>
                                <td style="font-size:0.84rem; color:#64748b;"><c:out value="${col.dueFormatted}" /></td>
                                <td>
                                  <span class="gr-pill ${cell.graded ? 'gr-pill-blue' : (cell.turnedIn ? 'gr-pill-green' : (cell.missing ? 'gr-pill-red' : (cell.excused ? 'gr-pill-purple' : 'gr-pill-slate')))}">
                                    <c:out value="${cell.statusLabel}" />
                                  </span>
                                </td>
                                <td style="font-weight:700;"><c:out value="${cell.scoreDisplay}" /></td>
                                <td style="font-size:0.84rem; color:#475569;">
                                  <c:out value="${not empty cell.gradeFeedback ? cell.gradeFeedback : '—'}" />
                                </td>
                                <td style="text-align:right;">
                                  <c:if test="${cell.hasHistory}">
                                    <button type="button"
                                            class="cw-btn-xs js-grade-history-btn"
                                            data-record-id="${cell.recordId}"
                                            data-assignment-title="${fn:escapeXml(col.title)}">
                                      View Log
                                    </button>
                                  </c:if>
                                </td>
                              </tr>
                            </c:if>
                          </c:forEach>
                        </tbody>
                      </table>
                    </div>
                  </div>
                </c:otherwise>
              </c:choose>
            </c:otherwise>
          </c:choose>
        </main>
      </div>
    </div>
  </div>

  <!-- ==================== GRADE CHANGE HISTORY MODAL ==================== -->
  <div id="grade-history-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" style="display:none;">
    <div class="cw-modal" style="max-width:480px;">
      <header class="cw-modal-header">
        <h2 id="grade-history-title" class="cw-modal-title">Grade Change History</h2>
        <button type="button" class="cw-modal-close js-close-grade-history" aria-label="Close">&times;</button>
      </header>
      <div id="grade-history-body" class="cw-modal-body" style="max-height:60vh; overflow-y:auto;">
        <p style="color:#64748b;">Loading...</p>
      </div>
      <footer class="cw-modal-footer">
        <button type="button" class="cw-btn-secondary js-close-grade-history">Close</button>
      </footer>
    </div>
  </div>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
    (function () {
      var modal = document.getElementById("grade-history-modal");
      var titleEl = document.getElementById("grade-history-title");
      var bodyEl = document.getElementById("grade-history-body");
      if (!modal) return;

      document.querySelectorAll(".js-close-grade-history").forEach(function (btn) {
        btn.addEventListener("click", function () {
          modal.style.display = "none";
        });
      });

      modal.addEventListener("click", function (e) {
        if (e.target === modal) modal.style.display = "none";
      });

      document.querySelectorAll(".js-grade-history-btn").forEach(function (btn) {
        btn.addEventListener("click", function () {
          var recordId = btn.getAttribute("data-record-id");
          var assignmentTitle = btn.getAttribute("data-assignment-title") || "Assignment";
          var label = btn.getAttribute("data-student-name") || assignmentTitle;
          titleEl.textContent = "Grade History — " + label;
          bodyEl.innerHTML = "<p style='color:#64748b;'>Loading audit log...</p>";
          modal.style.display = "flex";

          fetch(CONTEXT_PATH + "/classroom/grades/history?recordId=" + encodeURIComponent(recordId))
            .then(function (r) {
              if (!r.ok) throw new Error("Could not load grade history.");
              return r.json();
            })
            .then(function (entries) {
              if (!entries || entries.length === 0) {
                bodyEl.innerHTML = "<p style='color:#64748b; text-align:center; padding:16px 0;'>No grade changes recorded yet.</p>";
                return;
              }
              var html = "<div style='display:flex; flex-direction:column; gap:10px;'>";
              entries.forEach(function (item) {
                html += "<div style='border:1px solid #e2e8f0; border-radius:10px; padding:12px; background:#f8fafc;'>"
                  + "<div style='display:flex; justify-content:space-between; align-items:center; margin-bottom:4px;'>"
                  + "<strong style='color:#0f172a; font-size:0.9rem;'>" + escapeHtml(item.assignmentTitle || assignmentTitle) + ": " + escapeHtml(item.oldPointsDisplay) + " → " + escapeHtml(item.newPointsDisplay) + "</strong>"
                  + "<span style='font-size:0.76rem; color:#64748b;'>" + escapeHtml(item.changedAtFormatted) + "</span>"
                  + "</div>"
                  + "<div style='font-size:0.82rem; color:#475569;'>Changed by <strong>" + escapeHtml(item.changedByName) + "</strong></div>"
                  + ((item.oldStatus || item.newStatus) ? "<div style='font-size:0.8rem; color:#64748b;'>" + escapeHtml(item.oldStatus || "—") + " → " + escapeHtml(item.newStatus || "—") + "</div>" : "")
                  + (item.reason ? "<div style='font-size:0.8rem; color:#64748b; margin-top:4px;'>" + escapeHtml(item.reason) + "</div>" : "")
                  + "</div>";
              });
              html += "</div>";
              bodyEl.innerHTML = html;
            })
            .catch(function (err) {
              bodyEl.innerHTML = "<p style='color:#b91c1c;'>" + escapeHtml(err.message) + "</p>";
            });
        });
      });

      function escapeHtml(str) {
        if (!str) return "";
        return String(str)
          .replace(/&/g, "&amp;")
          .replace(/</g, "&lt;")
          .replace(/>/g, "&gt;")
          .replace(/"/g, "&quot;");
      }
    })();
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
</body>
</html>
