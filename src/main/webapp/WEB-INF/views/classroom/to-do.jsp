<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>To-do | Global Classroom</title>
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
            <h1 class="cw-list-page-title">To-do</h1>
            <select id="td-class-filter" class="cw-status-select" aria-label="Filter by class">
              <option value="">All classes</option>
              <c:forEach var="cls" items="${page.enrolledClasses}">
                <option value="${cls.id}" <c:if test="${page.selectedClassroomId != null and page.selectedClassroomId == cls.id}">selected</c:if>>
                  <c:out value="${cls.title}" />
                </option>
              </c:forEach>
            </select>
          </div>

          <div class="cw-subtabs" role="tablist">
            <button type="button" class="cw-subtab-btn is-active" data-td-tab="assigned">
              Assigned (${fn:length(page.assignedItems)})
            </button>
            <button type="button" class="cw-subtab-btn" data-td-tab="missing">
              Missing (${fn:length(page.missingItems)})
            </button>
            <button type="button" class="cw-subtab-btn" data-td-tab="done">
              Done (${fn:length(page.doneItems)})
            </button>
          </div>

          <!-- ASSIGNED TAB (GROUPED BY DUE BUCKET) -->
          <section id="td-panel-assigned">
            <c:choose>
              <c:when test="${empty page.assignedItems}">
                <div class="cw-empty-state">
                  <h3>No pending assignments</h3>
                  <p>You have no upcoming unsubmitted work right now.</p>
                </div>
              </c:when>
              <c:otherwise>
                <c:forEach var="bucketCode" items="${fn:split('THIS_WEEK,NEXT_WEEK,LATER,NO_DUE_DATE', ',')}">
                  <c:set var="hasBucketItems" value="false" />
                  <c:forEach var="item" items="${page.assignedItems}">
                    <c:if test="${item.dueBucket eq bucketCode}">
                      <c:set var="hasBucketItems" value="true" />
                    </c:if>
                  </c:forEach>

                  <c:if test="${hasBucketItems}">
                    <h2 class="cw-bucket-heading">
                      <c:choose>
                        <c:when test="${bucketCode eq 'THIS_WEEK'}">This week</c:when>
                        <c:when test="${bucketCode eq 'NEXT_WEEK'}">Next week</c:when>
                        <c:when test="${bucketCode eq 'LATER'}">Later</c:when>
                        <c:otherwise>No due date</c:otherwise>
                      </c:choose>
                    </h2>
                    <div class="cw-feed">
                      <c:forEach var="item" items="${page.assignedItems}">
                        <c:if test="${item.dueBucket eq bucketCode}">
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
                                  <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-do" class="cw-card-title">
                                    <c:out value="${item.title}" />
                                  </a>
                                </div>
                                <div class="cw-card-meta">
                                  <span><strong><c:out value="${item.className}" /></strong></span>
                                  <span>·</span>
                                  <span><c:out value="${item.dueFormatted}" /></span>
                                </div>
                              </div>
                            </div>
                            <div class="cw-card-right">
                              <span class="cw-pill cw-pill-neutral"><c:out value="${item.statusLabel}" /></span>
                              <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-do" class="cw-btn-secondary">Open</a>
                            </div>
                          </article>
                        </c:if>
                      </c:forEach>
                    </div>
                  </c:if>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </section>

          <!-- MISSING TAB -->
          <section id="td-panel-missing" class="cw-feed" style="display:none;">
            <c:choose>
              <c:when test="${empty page.missingItems}">
                <div class="cw-empty-state">
                  <h3>No missing work</h3>
                  <p>Great job keeping up with all your assignment deadlines!</p>
                </div>
              </c:when>
              <c:otherwise>
                <c:forEach var="item" items="${page.missingItems}">
                  <article class="cw-card">
                    <div class="cw-card-left">
                      <div class="cw-icon-circle cw-icon-assignment" style="background:#fee2e2; color:#b91c1c;" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <circle cx="12" cy="12" r="10"></circle>
                          <line x1="12" y1="8" x2="12" y2="12"></line>
                          <line x1="12" y1="16" x2="12.01" y2="16"></line>
                        </svg>
                      </div>
                      <div class="cw-card-body">
                        <div class="cw-card-title-row">
                          <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-do" class="cw-card-title">
                            <c:out value="${item.title}" />
                          </a>
                        </div>
                        <div class="cw-card-meta">
                          <span><strong><c:out value="${item.className}" /></strong></span>
                          <span>·</span>
                          <span><c:out value="${item.dueFormatted}" /></span>
                        </div>
                      </div>
                    </div>
                    <div class="cw-card-right">
                      <span class="cw-pill cw-pill-red"><c:out value="${item.statusLabel}" /></span>
                      <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-do" class="cw-btn-secondary">Open</a>
                    </div>
                  </article>
                </c:forEach>
              </c:otherwise>
            </c:choose>
          </section>

          <!-- DONE TAB -->
          <section id="td-panel-done" class="cw-feed" style="display:none;">
            <c:choose>
              <c:when test="${empty page.doneItems}">
                <div class="cw-empty-state">
                  <h3>No completed assignments yet</h3>
                  <p>Turned-in, graded, and excused assignments will appear here.</p>
                </div>
              </c:when>
              <c:otherwise>
                <c:forEach var="item" items="${page.doneItems}">
                  <article class="cw-card">
                    <div class="cw-card-left">
                      <div class="cw-icon-circle cw-icon-material" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                          <path d="M9 11l3 3L22 4"></path>
                          <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"></path>
                        </svg>
                      </div>
                      <div class="cw-card-body">
                        <div class="cw-card-title-row">
                          <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-do" class="cw-card-title">
                            <c:out value="${item.title}" />
                          </a>
                        </div>
                        <div class="cw-card-meta">
                          <span><strong><c:out value="${item.className}" /></strong></span>
                          <span>·</span>
                          <span><c:out value="${item.dueFormatted}" /></span>
                        </div>
                      </div>
                    </div>
                    <div class="cw-card-right">
                      <span class="cw-pill ${item.status eq 'GRADED' ? 'cw-pill-blue' : (item.status eq 'EXCUSED' ? 'cw-pill-purple' : (item.status eq 'TURNED_IN_LATE' ? 'cw-pill-amber' : 'cw-pill-green'))}">
                        <c:out value="${item.statusLabel}" />
                        <c:if test="${not empty item.scoreText}"> · <c:out value="${item.scoreText}" /></c:if>
                      </span>
                      <a href="${pageContext.request.contextPath}${item.detailUrl}&from=to-do" class="cw-btn-secondary">Open</a>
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
      var filter = document.getElementById("td-class-filter");
      if (filter) {
        filter.addEventListener("change", function () {
          var cid = filter.value;
          window.location.href = CONTEXT_PATH + "/classroom/to-do" + (cid ? "?classroomId=" + encodeURIComponent(cid) : "");
        });
      }
      var btns = document.querySelectorAll("[data-td-tab]");
      var p1 = document.getElementById("td-panel-assigned");
      var p2 = document.getElementById("td-panel-missing");
      var p3 = document.getElementById("td-panel-done");
      btns.forEach(function (b) {
        b.addEventListener("click", function () {
          var tab = b.dataset.tdTab;
          btns.forEach(function (x) { x.classList.toggle("is-active", x === b); });
          if (p1 && p2 && p3) {
            p1.style.display = tab === "assigned" ? "block" : "none";
            p2.style.display = tab === "missing" ? "flex" : "none";
            p3.style.display = tab === "done" ? "flex" : "none";
          }
        });
      });
    })();
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
</body>
</html>
