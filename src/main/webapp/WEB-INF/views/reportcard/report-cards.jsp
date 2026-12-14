<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${classroom.className}" /> — Monthly Report Cards | Global Classroom</title>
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

          <!-- ==================== HEADER & OWNER ACTIONS ==================== -->
          <div class="gr-header-bar">
            <div class="cw-tab-page-header" style="padding:0;">
              <h1 class="cw-tab-page-title">Monthly Report Cards</h1>
              <div class="cw-tab-page-meta">
                <span><c:out value="${classroom.className}" /></span>
                <span> · </span>
                <span>Missing assignments count as 0 pts · Excused work excluded</span>
              </div>
            </div>

            <div class="gr-header-actions">
              <a href="${pageContext.request.contextPath}/classroom/grades?id=${classroom.id}" class="cw-btn-secondary">
                Back to Grades
              </a>
              <c:if test="${isOwner}">
                <button type="button" id="open-new-period-btn" class="cw-btn-primary">
                  + New Monthly Period
                </button>
              </c:if>
            </div>
          </div>

          <c:choose>
            <c:when test="${empty page.periods}">
              <div class="cw-empty-state">
                <h3>No grading periods yet</h3>
                <p>
                  <c:choose>
                    <c:when test="${isOwner}">Create a monthly grading period (e.g., December 2026) to generate and publish student report cards.</c:when>
                    <c:otherwise>No monthly report cards have been published yet. Your report card will appear here once your teacher publishes it.</c:otherwise>
                  </c:choose>
                </p>
              </div>
            </c:when>
            <c:otherwise>
              <!-- ==================== PERIOD SELECTOR & CONTROLS ==================== -->
              <div class="rc-period-bar">
                <form method="get" action="${pageContext.request.contextPath}/classroom/reportcard" style="display:flex; flex-wrap:wrap; align-items:center; gap:10px;">
                  <input type="hidden" name="id" value="${classroom.id}" />
                  <label for="rc-period-select" style="font-size:0.86rem; font-weight:700; color:#334155;">Grading Period:</label>
                  <select id="rc-period-select" name="periodId" class="cw-input" style="width:auto; min-width:220px;" onchange="this.form.submit()">
                    <c:forEach var="p" items="${page.periods}">
                      <option value="${p.id}" ${page.selectedPeriod != null and page.selectedPeriod.id eq p.id ? 'selected' : ''}>
                        <c:out value="${p.periodName}" /> (${p.status})
                      </option>
                    </c:forEach>
                  </select>
                  <c:if test="${page.selectedPeriod != null}">
                    <span style="font-size:0.82rem; color:#64748b;"><c:out value="${page.selectedPeriod.dateRangeDisplay}" /></span>
                    <span class="gr-pill ${page.selectedPeriod.open ? 'gr-pill-green' : 'gr-pill-slate'}">
                      <c:out value="${page.selectedPeriod.status}" />
                    </span>
                  </c:if>
                </form>

                <c:if test="${isOwner and page.selectedPeriod != null}">
                  <div style="display:flex; flex-wrap:wrap; align-items:center; gap:8px;">
                    <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/period/status" style="display:inline;">
                      <input type="hidden" name="periodId" value="${page.selectedPeriod.id}" />
                      <input type="hidden" name="classroomId" value="${classroom.id}" />
                      <input type="hidden" name="status" value="${page.selectedPeriod.open ? 'CLOSE' : 'OPEN'}" />
                      <button type="button" class="cw-btn-secondary js-reportcard-confirm"
                              data-confirm-message="${page.selectedPeriod.open ? 'Close this grading period?' : 'Open this grading period?'}">
                        ${page.selectedPeriod.open ? 'Close Period' : 'Open Period'}
                      </button>
                    </form>

                    <c:if test="${page.selectedPeriod.open}">
                      <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/generate" style="display:inline;">
                        <input type="hidden" name="classroomId" value="${classroom.id}" />
                        <input type="hidden" name="periodId" value="${page.selectedPeriod.id}" />
                        <button type="button" class="cw-btn-secondary js-reportcard-confirm"
                                data-confirm-message="Generate or refresh draft report cards for this period?">
                          Generate / Refresh Drafts
                        </button>
                      </form>
                    </c:if>

                    <c:if test="${page.selectedPeriod.open and page.draftCount gt 0}">
                      <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/publish" id="publish-all-form" style="display:inline;">
                        <input type="hidden" name="classroomId" value="${classroom.id}" />
                        <input type="hidden" name="periodId" value="${page.selectedPeriod.id}" />
                        <button type="button" id="publish-all-btn" class="cw-btn-primary js-reportcard-confirm"
                                data-confirm-message="Publish all draft report cards for this period? Students will be notified immediately.">
                          Publish / Republish All (${page.draftCount})
                        </button>
                      </form>
                    </c:if>
                  </div>
                </c:if>
              </div>

              <!-- ==================== REPORT CARDS LIST ==================== -->
              <c:choose>
                <c:when test="${empty page.reportCards}">
                  <div class="cw-empty-state">
                    <h3>No report cards generated for this period yet</h3>
                    <p>
                      <c:choose>
                        <c:when test="${isOwner}">Click <strong>Generate / Refresh Drafts</strong> above to compute student scores for this period.</c:when>
                        <c:otherwise><c:choose><c:when test="${page.publishedCount eq 0}">No monthly report cards have been published yet. Your report card will appear here once your teacher publishes it.</c:when><c:otherwise>No report card has been published for this period yet. Choose another period to view your published report cards.</c:otherwise></c:choose></c:otherwise>
                      </c:choose>
                    </p>
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="rc-card-grid">
                    <c:forEach var="rc" items="${page.reportCards}">
                      <c:set var="failingReportCard" value="${(not empty rc.overallLetterGrade and fn:startsWith(rc.overallLetterGrade, 'F')) or (not empty rc.overallPercentageValue and rc.overallPercentageValue lt 50.0)}" />
                      <div class="rc-card">
                        <div class="rc-card-head">
                          <div class="gr-student-cell">
                            <span class="gr-avatar"><c:out value="${rc.avatarInitials}" /></span>
                            <div>
                              <div class="gr-student-name"><c:out value="${rc.studentName}" /></div>
                              <div style="font-size:0.75rem; color:#64748b;"><c:out value="${rc.periodName}" /></div>
                            </div>
                          </div>
                          <span class="gr-pill ${rc.published ? 'gr-pill-green' : 'gr-pill-blue'}">
                            <c:out value="${rc.status}" />
                          </span>
                        </div>

                        <div class="rc-score-summary">
                          <div>
                            <div style="font-size:0.74rem; color:#64748b;">Score</div>
                            <div style="font-weight:700; color:#0f172a;">${rc.totalPointsEarnedDisplay} / ${rc.totalPointsPossibleDisplay}</div>
                          </div>
                          <div>
                            <div style="font-size:0.74rem; color:#64748b;">Percentage</div>
                            <div style="font-weight:800; color:#0f172a;"><c:out value="${rc.overallPercentageDisplay}" /></div>
                          </div>
                          <div>
                            <div style="font-size:0.74rem; color:#64748b;">Grade</div>
                            <div class="gr-letter-chip"><c:out value="${rc.overallLetterGrade}" /></div>
                          </div>
                        </div>

                        <c:choose>
                          <c:when test="${isOwner and not rc.published and page.selectedPeriod.open}">
                            <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/update" style="display:flex; flex-direction:column; gap:8px;">
                              <input type="hidden" name="reportCardId" value="${rc.id}" />
                              <input type="hidden" name="classroomId" value="${classroom.id}" />
                              <input type="hidden" name="periodId" value="${rc.periodId}" />
                              <div style="display:flex; gap:8px; align-items:center;">
                                <label style="font-size:0.76rem; font-weight:700; color:#475569; min-width:54px;">Grade:</label>
                                <input type="text" name="overallGrade" class="cw-input" style="padding:6px 10px; font-size:0.85rem;" maxlength="10" value="${fn:escapeXml(rc.overallLetterGrade)}" />
                              </div>
                              <textarea name="teacherComment" class="cw-input" rows="2" style="padding:7px 10px; font-size:0.84rem;" placeholder="Add monthly comment for student..."><c:out value="${rc.teacherComment}" /></textarea>
                              <div class="rc-action-grid">
                                <c:choose><c:when test="${failingReportCard}"><span class="rc-no-certificate">No Certificate (Grade F)</span></c:when><c:otherwise><a href="${pageContext.request.contextPath}/classroom/reportcard/${rc.id}/certificate" class="cw-btn-secondary">Preview Certificate</a></c:otherwise></c:choose>
                                <a href="${pageContext.request.contextPath}/classroom/reportcard/${rc.id}/report" class="cw-btn-secondary">View Report Card</a>
                                <button type="button" class="cw-btn-secondary js-reportcard-history" data-report-card-id="${rc.id}" data-student-name="${fn:escapeXml(rc.studentName)}">View Grade History</button>
                                <button type="submit" class="cw-btn-primary">Save Draft</button>
                              </div>
                            </form>
                          </c:when>
                          <c:otherwise>
                            <c:if test="${not isOwner and not empty rc.teacherComment}">
                              <div style="font-size:0.84rem; color:#334155; background:#f8fafc; padding:10px 12px; border-radius:8px;">
                                <c:out value="${rc.teacherComment}" />
                              </div>
                            </c:if>
                            <c:if test="${isOwner and page.selectedPeriod.open}">
                              <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/remarks" style="display:flex; flex-direction:column; gap:8px;">
                                <input type="hidden" name="reportCardId" value="${rc.id}" />
                                <input type="hidden" name="classroomId" value="${classroom.id}" />
                                <label for="remarks-${rc.id}" style="font-size:0.76rem; font-weight:700; color:#475569;">Teacher's Remarks</label>
                                <textarea id="remarks-${rc.id}" name="teacherComment" class="cw-input" rows="3" style="padding:7px 10px; font-size:0.84rem;" placeholder="Add a comment for this student..."><c:out value="${rc.teacherComment}" /></textarea>
                                <button type="submit" class="cw-btn-primary" style="align-self:flex-end; font-size:0.8rem; padding:6px 12px;">Save Remarks</button>
                              </form>
                            </c:if>
                            <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; margin-top:auto; flex-wrap:wrap;">
                              <span style="font-size:0.75rem; color:#64748b;">
                                <c:if test="${rc.published and not empty rc.publishedAtFormatted}">
                                  Published <c:out value="${rc.publishedAtFormatted}" />
                                </c:if>
                              </span>
                              <div class="rc-action-grid rc-action-grid-published">
                                <c:choose><c:when test="${failingReportCard}"><span class="rc-no-certificate">No Certificate (Grade F)</span></c:when><c:otherwise><a href="${pageContext.request.contextPath}/classroom/reportcard/${rc.id}/certificate" class="cw-btn-primary">View / Print Certificate</a></c:otherwise></c:choose>
                                <a href="${pageContext.request.contextPath}/classroom/reportcard/${rc.id}/report" class="cw-btn-secondary">View Report Card</a>
                              </div>
                            </div>
                            <c:if test="${isOwner}">
                              <div style="display:flex; flex-wrap:wrap; gap:8px; margin-top:8px;">
                                <button type="button" class="cw-btn-secondary js-reportcard-history" data-report-card-id="${rc.id}" data-student-name="${fn:escapeXml(rc.studentName)}">View Grade History</button>
                                <c:if test="${rc.published and page.selectedPeriod.open}">
                                  <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/unpublish">
                                    <input type="hidden" name="reportCardId" value="${rc.id}" />
                                    <input type="hidden" name="classroomId" value="${classroom.id}" />
                                    <button type="button" class="cw-btn-secondary js-reportcard-confirm" data-confirm-message="Move this published report card back to draft? The record and remarks will be preserved.">Unpublish (Move to Draft)</button>
                                  </form>
                                </c:if>
                              </div>
                            </c:if>
                          </c:otherwise>
                        </c:choose>
                      </div>
                    </c:forEach>
                  </div>
                </c:otherwise>
              </c:choose>
            </c:otherwise>
          </c:choose>
        </main>
      </div>
    </div>
  </div>

  <c:if test="${isOwner and not empty incompleteAssignments}">
    <div id="incomplete-grades-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="incomplete-grades-title" style="display:flex;">
      <section class="cw-modal" style="max-width:480px; width:100%; max-height:90vh; display:flex; flex-direction:column;">
        <header class="cw-modal-header">
          <h2 id="incomplete-grades-title" class="cw-modal-title">Finish grading first</h2>
          <button type="button" class="cw-modal-close js-close-incomplete" aria-label="Close">&times;</button>
        </header>
        <div class="cw-modal-body" style="overflow-y:auto;">
          <p><c:out value="${errorMessage}" /></p>
          <ul style="margin:0; padding-left:20px; display:flex; flex-direction:column; gap:8px;">
            <c:forEach var="incomplete" items="${incompleteAssignments}">
              <li><strong><c:out value="${incomplete.assignmentTitle}" /></strong> — <c:out value="${incomplete.missingGradeCount}" /> student(s) still need a final grade.</li>
            </c:forEach>
          </ul>
        </div>
        <footer class="cw-modal-footer"><button type="button" class="cw-btn-primary js-go-to-grades">OK</button></footer>
      </section>
    </div>
  </c:if>

  <c:if test="${isOwner}">
    <div id="reportcard-history-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" style="display:none;">
      <section class="cw-modal" style="max-width:480px; width:100%; max-height:90vh; display:flex; flex-direction:column;">
        <header class="cw-modal-header"><h2 id="reportcard-history-title" class="cw-modal-title">Grade History</h2><button type="button" class="cw-modal-close js-close-reportcard-history" aria-label="Close">&times;</button></header>
        <div id="reportcard-history-body" class="cw-modal-body" style="overflow-y:auto;"></div>
        <footer class="cw-modal-footer"><button type="button" class="cw-btn-secondary js-close-reportcard-history">Close</button></footer>
      </section>
    </div>
  </c:if>

  <!-- ==================== CREATE PERIOD MODAL (OWNER ONLY) ==================== -->
  <c:if test="${isOwner}">
    <div id="new-period-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" style="display:none;">
      <div class="cw-modal" style="max-width:460px;">
        <header class="cw-modal-header">
          <h2 class="cw-modal-title">New Monthly Grading Period</h2>
          <button type="button" class="cw-modal-close js-close-period-modal" aria-label="Close">&times;</button>
        </header>
        <form method="post" action="${pageContext.request.contextPath}/classroom/reportcard/period/create">
          <input type="hidden" name="classroomId" value="${classroom.id}" />
          <div class="cw-modal-body">
            <div class="cw-form-group">
              <label class="cw-form-label" for="gp-name">Period Name *</label>
              <input type="text" id="gp-name" name="periodName" class="cw-input" required maxlength="100" placeholder="e.g., December 2026" />
            </div>
            <div class="cw-modal-two-col">
              <div class="cw-form-group" style="margin-bottom:0;">
                <label class="cw-form-label" for="gp-start">Start Date *</label>
                <input type="date" id="gp-start" name="startDate" class="cw-input" required />
              </div>
              <div class="cw-form-group" style="margin-bottom:0;">
                <label class="cw-form-label" for="gp-end">End Date *</label>
                <input type="date" id="gp-end" name="endDate" class="cw-input" required />
              </div>
            </div>
          </div>
          <footer class="cw-modal-footer">
            <button type="button" class="cw-btn-secondary js-close-period-modal">Cancel</button>
            <button type="submit" class="cw-btn-primary">Create Period</button>
          </footer>
        </form>
      </div>
    </div>
  </c:if>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
    (function () {
      var modal = document.getElementById("new-period-modal");
      var openBtn = document.getElementById("open-new-period-btn");
      if (openBtn && modal) {
        openBtn.addEventListener("click", function () { modal.style.display = "flex"; });
        document.querySelectorAll(".js-close-period-modal").forEach(function (b) {
          b.addEventListener("click", function () { modal.style.display = "none"; });
        });
        modal.addEventListener("click", function (e) {
          if (e.target === modal) modal.style.display = "none";
        });
      }

      document.querySelectorAll(".js-reportcard-confirm").forEach(function (button) {
        button.addEventListener("click", async function () {
          var form = button.closest("form");
          if (!form) return;

          var confirmed;
          if (typeof window.aceConfirm === "function") {
            confirmed = await window.aceConfirm({
              title: "Confirm action",
              message: button.dataset.confirmMessage || "Are you sure you want to continue?",
              confirmText: "Confirm"
            });
          } else {
            confirmed = window.confirm(button.dataset.confirmMessage || "Are you sure you want to continue?");
          }

          if (confirmed) {
            if (typeof form.requestSubmit === "function") form.requestSubmit();
            else form.submit();
          }
        });
      });

      var incompleteModal = document.getElementById("incomplete-grades-modal");
      if (incompleteModal) {
        incompleteModal.querySelectorAll(".js-close-incomplete").forEach(function (button) {
          button.addEventListener("click", function () { incompleteModal.style.display = "none"; });
        });
        incompleteModal.querySelector(".js-go-to-grades").addEventListener("click", function () {
          window.location.href = CONTEXT_PATH + "/classroom/grades?id=${classroom.id}";
        });
      }

      var historyModal = document.getElementById("reportcard-history-modal");
      if (historyModal) {
        var historyBody = document.getElementById("reportcard-history-body");
        var historyTitle = document.getElementById("reportcard-history-title");
        historyModal.querySelectorAll(".js-close-reportcard-history").forEach(function (button) {
          button.addEventListener("click", function () { historyModal.style.display = "none"; });
        });
        document.querySelectorAll(".js-reportcard-history").forEach(function (button) {
          button.addEventListener("click", function () {
            historyTitle.textContent = "Grade History — " + button.dataset.studentName;
            historyBody.textContent = "Loading history…";
            historyModal.style.display = "flex";
            fetch(CONTEXT_PATH + "/classroom/reportcard/" + encodeURIComponent(button.dataset.reportCardId) + "/history")
              .then(function (response) { if (!response.ok) throw new Error(); return response.json(); })
              .then(function (entries) {
                if (!entries || entries.length === 0) { historyBody.textContent = "No grade changes recorded yet."; return; }
                var list = document.createElement("div");
                list.style.cssText = "display:flex;flex-direction:column;gap:10px";
                entries.forEach(function (entry) {
                  var row = document.createElement("article");
                  row.style.cssText = "border:1px solid #dadce0;border-radius:8px;padding:12px";
                  var title = document.createElement("strong");
                  title.textContent = (entry.assignmentTitle || "Assignment") + ": " + (entry.oldPointsDisplay || "—") + " → " + (entry.newPointsDisplay || "—");
                  var detail = document.createElement("p");
                  detail.textContent = (entry.oldStatus || "—") + " → " + (entry.newStatus || "—") + " · " + (entry.changedAtFormatted || "");
                  row.append(title, detail);
                  list.appendChild(row);
                });
                historyBody.replaceChildren(list);
              }).catch(function () { historyBody.textContent = "Could not load grade history."; });
          });
        });
      }
    })();
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
</body>
</html>
