<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>To review | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=5">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classwork.css?v=3">
</head>
<body>

  <div class="app-shell">
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="classroom-container classwork-container">

          <div class="cw-list-page-head">
            <h1 class="cw-list-page-title">To review</h1>
            <select id="tr-class-filter" class="cw-status-select" aria-label="Filter by class">
              <option value="">All classes</option>
              <c:forEach var="cls" items="${page.teachingClasses}">
                <option value="${cls.id}" <c:if test="${page.selectedClassroomId != null and page.selectedClassroomId == cls.id}">selected</c:if>>
                  <c:out value="${cls.title}" />
                </option>
              </c:forEach>
            </select>
          </div>

          <div class="cw-subtabs" role="tablist">
            <button type="button" class="cw-subtab-btn is-active" data-tr-tab="to-review">
              To review (${fn:length(page.toReviewItems)})
            </button>
            <button type="button" class="cw-subtab-btn" data-tr-tab="reviewed">
              Reviewed (${fn:length(page.reviewedItems)})
            </button>
          </div>

          <!-- TO REVIEW LIST -->
          <section id="tr-panel-to-review" class="cw-feed">
            <c:choose>
              <c:when test="${empty page.toReviewItems}">
                <div class="cw-empty-state">
                  <h3>All caught up!</h3>
                  <p>There are no assignments awaiting review right now.</p>
                </div>
              </c:when>
              <c:otherwise>
                <c:forEach var="item" items="${page.toReviewItems}">
                  <article class="cw-card">
                    <div class="cw-card-left">
                      <div class="cw-icon-circle cw-icon-assignment" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                          <polyline points="14 2 14 8 20 8"></polyline>
                          <line x1="16" y1="13" x2="8" y2="13"></line>
                          <line x1="16" y1="17" x2="8" y2="17"></line>
                        </svg>
                      </div>
                      <div class="cw-card-body">
                        <div class="cw-card-title-row">
                          <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-review" class="cw-card-title">
                            <c:out value="${item.title}" />
                          </a>
                          <c:if test="${item.pendingRequestCount gt 0}">
                            <span class="cw-pill cw-pill-amber">${item.pendingRequestCount} Pending req</span>
                          </c:if>
                        </div>
                        <div class="cw-card-meta">
                          <span><strong><c:out value="${item.className}" /></strong></span>
                          <span>·</span>
                          <span><c:out value="${item.dueFormatted}" /></span>
                        </div>
                      </div>
                    </div>
                    <div class="cw-card-right">
                      <span class="cw-teacher-counts">
                        <strong>${item.turnedInCount}</strong> Turned in ·
                        <strong>${item.notSubmittedCount}</strong> Not submitted ·
                        <strong>${item.gradedCount}</strong> Graded
                      </span>
                      <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-review" class="cw-btn-secondary">Review</a>
                    </div>
                  </article>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </section>

          <!-- REVIEWED LIST -->
          <section id="tr-panel-reviewed" class="cw-feed" style="display:none;">
            <c:choose>
              <c:when test="${empty page.reviewedItems}">
                <div class="cw-empty-state">
                  <h3>No fully reviewed assignments yet</h3>
                  <p>Assignments appear here once all turned-in work has been graded.</p>
                </div>
              </c:when>
              <c:otherwise>
                <c:forEach var="item" items="${page.reviewedItems}">
                  <article class="cw-card">
                    <div class="cw-card-left">
                      <div class="cw-icon-circle cw-icon-assignment" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <path d="M9 11l3 3L22 4"></path>
                          <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"></path>
                        </svg>
                      </div>
                      <div class="cw-card-body">
                        <div class="cw-card-title-row">
                          <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-review" class="cw-card-title">
                            <c:out value="${item.title}" />
                          </a>
                          <span class="cw-pill cw-pill-green">Reviewed</span>
                        </div>
                        <div class="cw-card-meta">
                          <span><strong><c:out value="${item.className}" /></strong></span>
                          <span>·</span>
                          <span><c:out value="${item.dueFormatted}" /></span>
                        </div>
                      </div>
                    </div>
                    <div class="cw-card-right">
                      <span class="cw-teacher-counts">
                        <strong>${item.gradedCount}</strong> Graded ·
                        <strong>${item.notSubmittedCount}</strong> Not submitted
                      </span>
                      <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-review" class="cw-btn-secondary">Open</a>
                    </div>
                  </article>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </section>

        </main>
      </div>
    </div>
  </div>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
    (function () {
      var filter = document.getElementById("tr-class-filter");
      if (filter) {
        filter.addEventListener("change", function () {
          var cid = filter.value;
          window.location.href = CONTEXT_PATH + "/classroom/to-review" + (cid ? "?classroomId=" + encodeURIComponent(cid) : "");
        });
      }
      var btns = document.querySelectorAll("[data-tr-tab]");
      var p1 = document.getElementById("tr-panel-to-review");
      var p2 = document.getElementById("tr-panel-reviewed");
      btns.forEach(function (b) {
        b.addEventListener("click", function () {
          var tab = b.dataset.trTab;
          btns.forEach(function (x) { x.classList.toggle("is-active", x === b); });
          if (p1 && p2) {
            p1.style.display = tab === "to-review" ? "flex" : "none";
            p2.style.display = tab === "reviewed" ? "flex" : "none";
          }
        });
      });
    })();
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
</body>
</html>
