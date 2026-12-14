<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${classroom.className}" /> — Classwork | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=5">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classwork.css?v=2">
</head>
<body>

  <div class="app-shell">
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="classroom-container classwork-container"
              data-classroom-id="${classroom.id}"
              data-viewer-timezone="${fn:escapeXml(page.viewerTimezone)}"
              data-flash-success="${fn:escapeXml(successMessage)}"
              data-flash-error="${fn:escapeXml(errorMessage)}">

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

          <!-- ==================== 5-TAB SUB-NAVIGATION ==================== -->
          <nav class="classroom-tabs" aria-label="Classroom sections">
            <a href="${pageContext.request.contextPath}/classroom/stream?id=${classroom.id}" class="classroom-tab">
              Stream
            </a>
            <a href="${pageContext.request.contextPath}/classroom/classwork?id=${classroom.id}" class="classroom-tab active">
              Classwork
            </a>
            <a href="${pageContext.request.contextPath}/classroom/people?id=${classroom.id}" class="classroom-tab">
              People
            </a>
            <a href="${pageContext.request.contextPath}/classroom/grades?id=${classroom.id}" class="classroom-tab">
              Grades
            </a>
            <a href="${pageContext.request.contextPath}/classroom/leaderboard?id=${classroom.id}" class="classroom-tab">
              Leaderboard
            </a>
          </nav>

          <!-- ==================== COMPACT CLASS HEADER ==================== -->
          <div class="cw-tab-page-header" style="padding-top: 14px;">
            <h1 class="cw-tab-page-title"><c:out value="${classroom.className}" /></h1>
            <div class="cw-tab-page-meta">
              <c:if test="${not empty classroom.section}"><span><c:out value="${classroom.section}" /></span></c:if>
              <c:if test="${not empty classroom.section and not empty classroom.subject}"><span> · </span></c:if>
              <c:if test="${not empty classroom.subject}"><span><c:out value="${classroom.subject}" /></span></c:if>
            </div>
          </div>

          <!-- ==================== CLASSWORK TOOLBAR ==================== -->
          <div class="classwork-toolbar">
            <div class="classwork-toolbar-left">
              <c:if test="${isTeacherOrOwner}">
                <div class="cw-create-wrapper">
                  <button type="button" id="cw-create-toggle" class="cw-btn-primary" aria-expanded="false">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                      <line x1="12" y1="5" x2="12" y2="19"></line>
                      <line x1="5" y1="12" x2="19" y2="12"></line>
                    </svg>
                    <span>Create</span>
                  </button>
                  <div id="cw-create-menu" class="cw-create-menu" role="menu">
                    <button type="button" id="open-create-assignment-btn" class="cw-create-option" role="menuitem">
                      <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                        <polyline points="14 2 14 8 20 8"></polyline>
                        <line x1="16" y1="13" x2="8" y2="13"></line>
                        <line x1="16" y1="17" x2="8" y2="17"></line>
                      </svg>
                      <span>Assignment</span>
                    </button>
                    <button type="button" id="open-create-material-btn" class="cw-create-option" role="menuitem">
                      <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="#15803d" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"></path>
                        <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"></path>
                      </svg>
                      <span>Material</span>
                    </button>
                  </div>
                </div>
                <c:if test="${page.pendingRequestTotal gt 0}">
                  <span class="cw-pill cw-pill-amber">${page.pendingRequestTotal} Pending Requests</span>
                </c:if>
              </c:if>

              <c:if test="${isStudent}">
                <button type="button" id="open-student-work-btn" class="cw-btn-secondary">
                  <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"></path>
                    <rect x="8" y="2" width="8" height="4" rx="1" ry="1"></rect>
                    <path d="M9 14l2 2 4-4"></path>
                  </svg>
                  <span>View your work</span>
                </button>
              </c:if>
            </div>

            <div class="classwork-toolbar-right">
              <div class="cw-filter-group" role="tablist" aria-label="Filter classwork type">
                <button type="button" class="cw-filter-pill is-active" data-type-filter="ALL">
                  All items (${page.assignmentCount + page.materialCount})
                </button>
                <button type="button" class="cw-filter-pill" data-type-filter="ASSIGNMENT">
                  Assignments (${page.assignmentCount})
                </button>
                <button type="button" class="cw-filter-pill" data-type-filter="MATERIAL">
                  Materials (${page.materialCount})
                </button>
              </div>

              <c:if test="${isStudent}">
                <select id="cw-student-status-filter" class="cw-status-select" aria-label="Filter by status">
                  <option value="ALL">All statuses</option>
                  <option value="NOT_SUBMITTED">Not Submitted</option>
                  <option value="TURNED_IN">Turned In</option>
                  <option value="MISSING">Missing</option>
                  <option value="GRADED">Graded</option>
                  <option value="EXCUSED">Excused</option>
                </select>
              </c:if>
            </div>
          </div>

          <!-- ==================== CLASSWORK FEED ==================== -->
          <section id="cw-feed" class="cw-feed">
            <c:forEach var="item" items="${page.items}">
              <c:choose>
                <c:when test="${item.itemType eq 'ASSIGNMENT'}">
                  <article class="cw-card"
                           data-item-type="ASSIGNMENT"
                           data-student-status="${item.studentStatus}">
                    <div class="cw-card-head">
                      <div class="cw-card-left">
                        <div class="cw-icon-circle cw-icon-assignment" aria-hidden="true">
                          <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                            <polyline points="14 2 14 8 20 8"></polyline>
                            <line x1="16" y1="13" x2="8" y2="13"></line>
                            <line x1="16" y1="17" x2="8" y2="17"></line>
                          </svg>
                        </div>
                        <div class="cw-card-body">
                          <div class="cw-card-title-row">
                            <a href="${pageContext.request.contextPath}${item.detailUrl}" class="cw-card-title">
                              <c:out value="${item.title}" />
                            </a>
                            <c:if test="${item.dueWithin24Hours}">
                              <span class="cw-pill cw-due-urgent">Due soon</span>
                            </c:if>
                            <c:if test="${isTeacherOrOwner and item.pendingRequestCount gt 0}">
                              <span class="cw-pill cw-pill-amber">${item.pendingRequestCount} Pending</span>
                            </c:if>
                          </div>
                        </div>
                      </div>

                      <div class="cw-card-right">
                        <span class="cw-card-due-inline"><c:out value="${item.dueFormatted}" /></span>

                        <c:if test="${isStudent}">
                          <c:choose>
                            <c:when test="${item.studentStatus eq 'TURNED_IN' or item.studentStatus eq 'SUBMITTED'}">
                              <span class="cw-pill cw-pill-green"><c:out value="${item.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${item.studentStatus eq 'TURNED_IN_LATE'}">
                              <span class="cw-pill cw-pill-amber"><c:out value="${item.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${item.studentStatus eq 'MISSING'}">
                              <span class="cw-pill cw-pill-red"><c:out value="${item.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${item.studentStatus eq 'GRADED'}">
                              <span class="cw-pill cw-pill-blue">
                                <c:out value="${item.studentStatusLabel}" />
                                <c:if test="${not empty item.studentScoreText}"> · <c:out value="${item.studentScoreText}" /></c:if>
                              </span>
                            </c:when>
                            <c:when test="${item.studentStatus eq 'EXCUSED'}">
                              <span class="cw-pill cw-pill-purple"><c:out value="${item.studentStatusLabel}" /></span>
                            </c:when>
                            <c:otherwise>
                              <span class="cw-pill cw-pill-neutral"><c:out value="${item.studentStatusLabel}" /></span>
                            </c:otherwise>
                          </c:choose>
                        </c:if>

                        <c:if test="${isTeacherOrOwner and item.canManage}">
                          <div class="cw-kebab-wrapper">
                            <button type="button" class="cw-kebab-btn js-kebab-toggle" title="More actions" aria-label="Assignment actions" aria-expanded="false">
                              <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <circle cx="12" cy="5" r="2"></circle>
                                <circle cx="12" cy="12" r="2"></circle>
                                <circle cx="12" cy="19" r="2"></circle>
                              </svg>
                            </button>
                            <div class="cw-kebab-menu" role="menu">
                              <button type="button"
                                      class="cw-kebab-option js-edit-assignment"
                                      role="menuitem"
                                      data-assignment-id="${item.id}"
                                      data-title="${fn:escapeXml(item.title)}"
                                      data-description="${fn:escapeXml(item.description)}"
                                      data-max-score="${item.maxScore}"
                                      data-max-attempts="${item.maxAttempts}"
                                      data-due-date="${fn:escapeXml(item.dueDateLocal)}"
                                      data-due-time="${fn:escapeXml(item.dueTimeLocal)}"
                                      data-allow-late="${item.allowLateSubmission}"
                                      data-assigned-ids="${fn:escapeXml(item.assignedStudentIdsCsv)}">
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                  <path d="M12 20h9"></path>
                                  <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path>
                                </svg>
                                <span>Edit</span>
                              </button>
                              <form method="post" action="${pageContext.request.contextPath}/classroom/classwork/assignment/delete" class="js-delete-form">
                                <input type="hidden" name="assignmentId" value="${item.id}" />
                                <input type="hidden" name="classroomId" value="${classroom.id}" />
                                <button type="button"
                                        class="cw-kebab-option is-danger js-delete-btn"
                                        role="menuitem"
                                        data-delete-label="assignment"
                                        data-item-name="${fn:escapeXml(item.title)}">
                                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <polyline points="3 6 5 6 21 6"></polyline>
                                    <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"></path>
                                    <path d="M10 11v6"></path>
                                    <path d="M14 11v6"></path>
                                  </svg>
                                  <span>Delete</span>
                                </button>
                              </form>
                            </div>
                          </div>
                        </c:if>
                      </div>
                    </div>

                    <div class="cw-card-drawer">
                      <div class="cw-card-drawer-top">
                        <div class="cw-card-drawer-desc">
                          <div style="font-size:0.78rem; color:#64748b; margin-bottom:8px;">
                            Posted <c:out value="${item.postedAtFormatted}" /> · ${item.maxScore} points
                            <c:if test="${item.maxAttempts != null}"> · Max ${item.maxAttempts} attempts</c:if>
                          </div>
                          <c:choose>
                            <c:when test="${not empty item.description}">${item.description}</c:when>
                            <c:otherwise><span style="color:#64748b;">No additional instructions.</span></c:otherwise>
                          </c:choose>
                          <c:if test="${not empty item.attachments}">
                            <div class="cw-classwork-attachments">
                              <c:forEach var="att" items="${item.attachments}">
                                <div class="cw-classwork-attachment">
                                  <span class="cw-attachment-type cw-type-${att.type eq 'YOUTUBE' ? 'video' : fn:toLowerCase(att.type)}"><c:out value="${att.type eq 'YOUTUBE' ? 'VIDEO' : (att.type eq 'FILE' ? 'FILE' : 'LINK')}" /></span>
                                  <span class="cw-attachment-info">
                                    <span class="cw-attachment-name" title="${fn:escapeXml(att.type eq 'FILE' ? att.fileName : att.title)}"><c:out value="${att.type eq 'FILE' ? att.fileName : att.title}" /></span>
                                    <span class="cw-attachment-label"><c:out value="${att.type eq 'YOUTUBE' ? 'YouTube video' : (att.type eq 'FILE' ? 'File attachment' : 'External link')}" /></span>
                                  </span>
                                  <span class="cw-attachment-actions">
                                    <c:choose>
                                      <c:when test="${att.type eq 'FILE'}"><a href="${pageContext.request.contextPath}${att.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a><a href="${pageContext.request.contextPath}${att.downloadUrl}" class="cw-attachment-action">Download</a></c:when>
                                      <c:otherwise><a href="${fn:escapeXml(att.url)}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a></c:otherwise>
                                    </c:choose>
                                  </span>
                                </div>
                              </c:forEach>
                            </div>
                          </c:if>
                        </div>
                        <c:if test="${isTeacherOrOwner and item.canManage}">
                          <div class="cw-card-drawer-stats">
                            <div>
                              <div class="cw-drawer-stat-num">${item.turnedInCount}</div>
                              <div class="cw-drawer-stat-lbl">Turned in</div>
                            </div>
                            <div>
                              <div class="cw-drawer-stat-num">${item.notSubmittedCount}</div>
                              <div class="cw-drawer-stat-lbl">Assigned</div>
                            </div>
                          </div>
                        </c:if>
                      </div>
                      <div class="cw-card-drawer-footer">
                        <a href="${pageContext.request.contextPath}${item.detailUrl}" class="cw-btn-secondary">
                          View instructions
                        </a>
                      </div>
                    </div>
                  </article>
                </c:when>

                <c:otherwise>
                  <article id="material-item-${item.id}" class="cw-card cw-material-card"
                           data-item-type="MATERIAL"
                           data-student-status="MATERIAL">
                    <div class="cw-card-head">
                      <div class="cw-card-left">
                        <div class="cw-icon-circle cw-icon-material" aria-hidden="true">
                          <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"></path>
                            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"></path>
                          </svg>
                        </div>
                        <div class="cw-card-body">
                          <div class="cw-card-title-row">
                            <span class="cw-card-title"><c:out value="${item.title}" /></span>
                            <span class="cw-pill cw-pill-neutral"><c:choose><c:when test="${item.linkMaterial}">LINK</c:when><c:otherwise>FILES</c:otherwise></c:choose></span>
                          </div>
                        </div>
                      </div>

                      <div class="cw-card-right">
                        <span class="cw-card-due-inline">Posted <c:out value="${item.postedAtFormatted}" /></span>
                        <c:if test="${isTeacherOrOwner and item.canManage}">
                          <div class="cw-kebab-wrapper">
                            <button type="button" class="cw-kebab-btn js-kebab-toggle" title="More actions" aria-label="Material actions" aria-expanded="false">
                              <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                <circle cx="12" cy="5" r="2"></circle>
                                <circle cx="12" cy="12" r="2"></circle>
                                <circle cx="12" cy="19" r="2"></circle>
                              </svg>
                            </button>
                            <div class="cw-kebab-menu" role="menu">
                              <button type="button"
                                      class="cw-kebab-option js-edit-material"
                                      role="menuitem"
                                      data-material-id="${item.id}"
                                      data-title="${fn:escapeXml(item.title)}"
                                      data-description="${fn:escapeXml(item.description)}"
                                      data-source-type="${item.linkMaterial ? 'LINK' : 'FILE'}"
                                      data-external-url="${fn:escapeXml(item.materialExternalUrl)}"
                                      data-file-name="${fn:escapeXml(item.materialFileName)}">
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                  <path d="M12 20h9"></path>
                                  <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path>
                                </svg>
                                <span>Edit</span>
                              </button>
                              <form method="post" action="${pageContext.request.contextPath}/classroom/classwork/material/delete" class="js-delete-form">
                                <input type="hidden" name="materialId" value="${item.id}" />
                                <input type="hidden" name="classroomId" value="${classroom.id}" />
                                <button type="button"
                                        class="cw-kebab-option is-danger js-delete-btn"
                                        role="menuitem"
                                        data-delete-label="material"
                                        data-item-name="${fn:escapeXml(item.title)}">
                                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                    <polyline points="3 6 5 6 21 6"></polyline>
                                    <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"></path>
                                    <path d="M10 11v6"></path>
                                    <path d="M14 11v6"></path>
                                  </svg>
                                  <span>Delete</span>
                                </button>
                              </form>
                            </div>
                          </div>
                        </c:if>
                      </div>
                    </div>

                    <div class="cw-card-drawer">
                      <c:if test="${not empty item.description}">
                        <div class="cw-material-description">${item.description}</div>
                      </c:if>
                      <c:if test="${item.linkMaterial and not empty item.materialExternalUrl}">
                        <div class="cw-attachment-grid">
                          <a href="${fn:escapeXml(item.materialExternalUrl)}" target="_blank" rel="noopener noreferrer" class="cw-attachment-card">
                            <span class="cw-attachment-type cw-type-link">LINK</span>
                            <span class="cw-attachment-info">
                              <span class="cw-attachment-name" title="${fn:escapeXml(item.materialExternalUrl)}"><c:out value="${item.materialExternalUrl}" /></span>
                              <span class="cw-attachment-label">External link</span>
                            </span>
                            <span class="cw-attachment-actions">
                              <span class="cw-attachment-action">Open</span>
                            </span>
                          </a>
                        </div>
                      </c:if>
                      <c:if test="${not empty item.materialFiles or (empty item.materialFiles and not empty item.materialDownloadUrl and !item.linkMaterial)}">
                      <div class="cw-attachment-grid">
                        <c:forEach var="mf" items="${item.materialFiles}">
                          <c:set var="lowerFileName" value="${fn:toLowerCase(mf.fileName)}" />
                          <c:set var="extension" value="${fn:substringAfter(lowerFileName, '.')}" />
                          <c:choose>
                            <c:when test="${fn:endsWith(lowerFileName, '.pdf')}"><c:set var="fileBadge" value="PDF"/><c:set var="fileLabel" value="PDF Document"/></c:when>
                            <c:when test="${fn:endsWith(lowerFileName, '.mp4') or fn:endsWith(lowerFileName, '.mov') or fn:endsWith(lowerFileName, '.webm') or fn:endsWith(lowerFileName, '.avi')}"><c:set var="fileBadge" value="VIDEO"/><c:set var="fileLabel" value="Video · ${fn:toUpperCase(extension)}"/></c:when>
                            <c:when test="${fn:endsWith(lowerFileName, '.jpg') or fn:endsWith(lowerFileName, '.jpeg') or fn:endsWith(lowerFileName, '.png') or fn:endsWith(lowerFileName, '.gif') or fn:endsWith(lowerFileName, '.webp') or fn:endsWith(lowerFileName, '.svg')}"><c:set var="fileBadge" value="IMG"/><c:set var="fileLabel" value="Image · ${fn:toUpperCase(extension)}"/></c:when>
                            <c:otherwise><c:set var="fileBadge" value="FILE"/><c:set var="fileLabel" value="File · ${fn:toUpperCase(extension)}"/></c:otherwise>
                          </c:choose>
                          <div class="cw-attachment-card">
                            <span class="cw-attachment-type cw-type-${fn:toLowerCase(fileBadge)}"><c:out value="${fileBadge}" /></span>
                            <span class="cw-attachment-info">
                              <span class="cw-attachment-name" title="${fn:escapeXml(mf.fileName)}"><c:out value="${mf.fileName}" /></span>
                              <span class="cw-attachment-label"><c:out value="${fileLabel}" /></span>
                            </span>
                            <span class="cw-attachment-actions">
                              <a href="${pageContext.request.contextPath}${mf.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a>
                              <a href="${pageContext.request.contextPath}${mf.downloadUrl}" class="cw-attachment-action">Download</a>
                            </span>
                          </div>
                        </c:forEach>
                        <c:if test="${empty item.materialFiles and not empty item.materialDownloadUrl and !item.linkMaterial}">
                          <c:set var="lowerFileName" value="${fn:toLowerCase(item.materialFileName)}" />
                          <c:set var="extension" value="${fn:substringAfter(lowerFileName, '.') }" />
                          <c:choose>
                            <c:when test="${fn:endsWith(lowerFileName, '.pdf')}"><c:set var="fileBadge" value="PDF"/><c:set var="fileLabel" value="PDF Document"/></c:when>
                            <c:when test="${fn:endsWith(lowerFileName, '.mp4') or fn:endsWith(lowerFileName, '.mov') or fn:endsWith(lowerFileName, '.webm') or fn:endsWith(lowerFileName, '.avi')}"><c:set var="fileBadge" value="VIDEO"/><c:set var="fileLabel" value="Video · ${fn:toUpperCase(extension)}"/></c:when>
                            <c:when test="${fn:endsWith(lowerFileName, '.jpg') or fn:endsWith(lowerFileName, '.jpeg') or fn:endsWith(lowerFileName, '.png') or fn:endsWith(lowerFileName, '.gif') or fn:endsWith(lowerFileName, '.webp') or fn:endsWith(lowerFileName, '.svg')}"><c:set var="fileBadge" value="IMG"/><c:set var="fileLabel" value="Image · ${fn:toUpperCase(extension)}"/></c:when>
                            <c:otherwise><c:set var="fileBadge" value="FILE"/><c:set var="fileLabel" value="File · ${fn:toUpperCase(extension)}"/></c:otherwise>
                          </c:choose>
                          <div class="cw-attachment-card">
                            <span class="cw-attachment-type cw-type-${fn:toLowerCase(fileBadge)}"><c:out value="${fileBadge}" /></span>
                            <span class="cw-attachment-info">
                              <span class="cw-attachment-name" title="${fn:escapeXml(item.materialFileName)}"><c:out value="${item.materialFileName}" /></span>
                              <span class="cw-attachment-label"><c:out value="${fileLabel}" /></span>
                            </span>
                            <span class="cw-attachment-actions">
                              <a href="${pageContext.request.contextPath}${item.materialDownloadUrl}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a>
                              <a href="${pageContext.request.contextPath}${item.materialDownloadUrl}" class="cw-attachment-action">Download</a>
                            </span>
                          </div>
                        </c:if>
                      </div>
                      </c:if>
                      <c:if test="${not empty item.attachments}">
                        <div class="cw-classwork-attachments">
                          <c:forEach var="att" items="${item.attachments}">
                            <div class="cw-classwork-attachment">
                              <span class="cw-attachment-type cw-type-${att.type eq 'YOUTUBE' ? 'video' : fn:toLowerCase(att.type)}"><c:out value="${att.type eq 'YOUTUBE' ? 'VIDEO' : (att.type eq 'FILE' ? 'FILE' : 'LINK')}" /></span>
                              <span class="cw-attachment-info"><span class="cw-attachment-name" title="${fn:escapeXml(att.type eq 'FILE' ? att.fileName : att.title)}"><c:out value="${att.type eq 'FILE' ? att.fileName : att.title}" /></span><span class="cw-attachment-label"><c:out value="${att.type eq 'YOUTUBE' ? 'YouTube video' : (att.type eq 'FILE' ? 'File attachment' : 'External link')}" /></span></span>
                              <span class="cw-attachment-actions"><c:choose><c:when test="${att.type eq 'FILE'}"><a href="${pageContext.request.contextPath}${att.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a><a href="${pageContext.request.contextPath}${att.downloadUrl}" class="cw-attachment-action">Download</a></c:when><c:otherwise><a href="${fn:escapeXml(att.url)}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a></c:otherwise></c:choose></span>
                            </div>
                          </c:forEach>
                        </div>
                      </c:if>
                    </div>
                  </article>
                </c:otherwise>
              </c:choose>
            </c:forEach>
          </section>

          <div id="cw-empty-state" class="cw-empty-state" <c:if test="${not empty page.items}">style="display:none;"</c:if>>
            <svg width="42" height="42" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
              <polyline points="14 2 14 8 20 8"></polyline>
            </svg>
            <h3>No classwork items to display</h3>
            <p>
              <c:choose>
                <c:when test="${isTeacherOrOwner}">Use <strong>+ Create</strong> to post an assignment or share course materials.</c:when>
                <c:otherwise>Your teacher hasn't posted any matching assignments or materials yet.</c:otherwise>
              </c:choose>
            </p>
          </div>

        </main>
      </div>
    </div>
  </div>

  <!-- ==================== TEACHER ASSIGNMENT CREATE / EDIT MODAL ==================== -->
  <c:if test="${isTeacherOrOwner}">
    <div id="assignment-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="assignment-modal-title">
      <div class="cw-modal-dialog cw-modal-box">
        <header class="cw-modal-header">
          <h2 id="assignment-modal-title" class="cw-modal-title">Create Assignment</h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="assignment-modal" aria-label="Close">&times;</button>
        </header>
        <form id="assignment-form" class="cw-modal-form" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/classroom/classwork/assignment/save">
          <input type="hidden" id="assign-id" name="assignmentId" value="" />
          <input type="hidden" id="assign-classroom-id" name="classroomId" value="${classroom.id}" />
          <input type="hidden" id="assign-return-to" name="returnTo" value="classwork" />
          <div class="cw-modal-body">
            <div class="cw-modal-two-col">
              <div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-title">Title *</label>
                  <input type="text" id="assign-title" name="title" class="cw-input" maxlength="150" required placeholder="e.g., Week 4 Problem Set" />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-desc-editor">Instructions (optional)</label>
                  <input type="hidden" id="assign-desc" name="description" value="" />
                  <div class="cw-rich-box">
                    <div class="ann-editor-toolbar" role="toolbar" aria-label="Formatting options">
                      <button type="button" class="fmt-btn js-rich-cmd" data-target="assign-desc-editor" data-cmd="bold" title="Bold"><b>B</b></button>
                      <button type="button" class="fmt-btn js-rich-cmd" data-target="assign-desc-editor" data-cmd="italic" title="Italic"><i>I</i></button>
                      <button type="button" class="fmt-btn js-rich-cmd" data-target="assign-desc-editor" data-cmd="underline" title="Underline"><u>U</u></button>
                      <button type="button" class="fmt-btn js-rich-cmd" data-target="assign-desc-editor" data-cmd="insertUnorderedList" title="Bulleted list">•≡</button>
                      <button type="button" class="fmt-btn js-rich-cmd" data-target="assign-desc-editor" data-cmd="removeFormat" title="Clear formatting">Tx</button>
                    </div>
                    <div id="assign-desc-editor"
                         class="cw-rich-editor"
                         contenteditable="true"
                         data-placeholder="Describe expectations, deliverables, and grading rubric..."></div>
                  </div>
                </div>
                <div class="cw-form-group">
                  <input type="file" id="assign-files" name="files" multiple class="cw-hidden-file-input" aria-label="Upload assignment attachments" />
                  <div id="assign-attachments-preview" class="ann-attachments-preview hidden"></div>
                  <div class="ann-attach-bar">
                    <span class="ann-attach-label">Attach</span>
                    <div class="ann-attach-actions">
                      <button type="button" class="ann-attach-btn js-cw-attach-youtube" data-prefix="assign" title="Add YouTube video"><svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"/></svg><span>YouTube</span></button>
                      <button type="button" class="ann-attach-btn js-cw-attach-file" data-prefix="assign" title="Upload file"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg><span>Upload file</span></button>
                      <button type="button" class="ann-attach-btn js-cw-attach-link" data-prefix="assign" title="Add link"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg><span>Add link</span></button>
                    </div>
                  </div>
                  <div id="assign-attachment-metadata"></div>
                </div>
              </div>
              <div class="cw-modal-sidebar-box">
                <div class="cw-form-group" id="assign-for-group">
                  <span class="cw-form-label">For</span>
                  <div id="assign-for-picker" class="cw-assign-picker">
                    <button type="button" id="assign-for-trigger" class="cw-assign-trigger" aria-expanded="false">
                      <span id="assign-for-summary"><c:out value="${classroom.className}" /></span>
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <polyline points="6 9 12 15 18 9"></polyline>
                      </svg>
                    </button>
                    <div id="assign-for-dropdown" class="cw-assign-dropdown">
                      <c:forEach var="tcls" items="${page.teachingClasses}">
                        <label class="cw-assign-option">
                          <input type="checkbox"
                                 class="js-assign-class-cb"
                                 name="targetClassroomIds"
                                 value="${tcls.id}"
                                 data-class-name="${fn:escapeXml(tcls.title)}"
                                 <c:if test="${tcls.id == classroom.id}">checked data-is-current="true"</c:if> />
                          <span><c:out value="${tcls.title}" /></span>
                        </label>
                      </c:forEach>
                    </div>
                  </div>
                </div>
                <div class="cw-form-group">
                  <span class="cw-form-label">Assign to</span>
                  <div id="assign-to-picker" class="cw-assign-picker">
                    <button type="button" id="assign-to-trigger" class="cw-assign-trigger" aria-expanded="false">
                      <span id="assign-to-summary">All students</span>
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <polyline points="6 9 12 15 18 9"></polyline>
                      </svg>
                    </button>
                    <div id="assign-to-dropdown" class="cw-assign-dropdown">
                      <label class="cw-assign-option">
                        <input type="checkbox" id="assign-to-all-cb" name="assignToAll" value="true" checked />
                        <span><strong>All students</strong></span>
                      </label>
                      <c:if test="${not empty page.classroomStudents}">
                        <hr class="cw-assign-divider" />
                        <c:forEach var="stu" items="${page.classroomStudents}">
                          <label class="cw-assign-option">
                            <input type="checkbox" class="js-assign-student-cb" name="selectedStudentIds" value="${stu.id}" checked />
                            <span><c:out value="${stu.fullName}" /></span>
                          </label>
                        </c:forEach>
                      </c:if>
                    </div>
                  </div>
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-max-score">Points (0–100)</label>
                  <input type="number" id="assign-max-score" name="maxScore" class="cw-input" value="100.00" step="0.5" min="0" max="100" required />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-max-attempts">Max Attempts (1–20, optional)</label>
                  <input type="number" id="assign-max-attempts" name="maxAttempts" class="cw-input" min="1" step="1" max="20" placeholder="Unlimited" />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-due-date">Due Date (optional · <c:out value="${page.viewerTimezone}" />)</label>
                  <input type="date" id="assign-due-date" name="dueDateLocal" class="cw-input" />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-due-hour">Due Time (optional)</label>
                  <input type="hidden" id="assign-due-time" name="dueTimeLocal" value="" />
                  <div id="assign-due-time-picker" class="cw-time-picker-row">
                    <select id="assign-due-hour" class="cw-select" aria-label="Due hour"></select>
                    <select id="assign-due-minute" class="cw-select" aria-label="Due minute"></select>
                    <select id="assign-due-period" class="cw-select" aria-label="AM or PM"></select>
                  </div>
                </div>
                <div class="cw-toggle-row">
                  <label class="cw-form-label" for="assign-allow-late" style="margin:0;">Allow late submissions</label>
                  <input type="checkbox" id="assign-allow-late" name="allowLateSubmission" value="true" />
                </div>
              </div>
            </div>
          </div>
          <footer class="cw-modal-footer">
            <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="assignment-modal">Cancel</button>
            <button type="submit" id="assign-submit-btn" class="cw-btn-primary">Create Assignment</button>
          </footer>
        </form>
      </div>
    </div>

    <!-- ==================== TEACHER MATERIAL CREATE / EDIT MODAL ==================== -->
    <div id="material-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="material-modal-title">
      <div class="cw-modal-dialog cw-modal-box is-compact">
        <header class="cw-modal-header">
          <h2 id="material-modal-title" class="cw-modal-title">Share Material</h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="material-modal" aria-label="Close">&times;</button>
        </header>
        <form id="material-form" class="cw-modal-form" method="post" action="${pageContext.request.contextPath}/classroom/classwork/material/save" enctype="multipart/form-data">
          <input type="hidden" id="mat-id" name="materialId" value="" />
          <input type="hidden" name="classroomId" value="${classroom.id}" />
          <input type="hidden" id="mat-url" name="externalUrl" value="" />
          <div class="cw-modal-body">
            <div class="cw-form-group">
              <label class="cw-form-label" for="mat-title">Title *</label>
              <input type="text" id="mat-title" name="title" class="cw-input" maxlength="150" required placeholder="e.g., Lecture 5 Slides" />
            </div>
            <div class="cw-form-group">
              <label class="cw-form-label" for="mat-desc-editor">Description (optional)</label>
              <textarea id="mat-desc" name="description" class="cw-hidden-file-input" tabindex="-1" aria-hidden="true"></textarea>
              <div class="cw-rich-box">
                <div class="ann-editor-toolbar" role="toolbar" aria-label="Formatting options">
                  <button type="button" class="fmt-btn js-rich-cmd" data-target="mat-desc-editor" data-cmd="bold" title="Bold"><b>B</b></button>
                  <button type="button" class="fmt-btn js-rich-cmd" data-target="mat-desc-editor" data-cmd="italic" title="Italic"><i>I</i></button>
                  <button type="button" class="fmt-btn js-rich-cmd" data-target="mat-desc-editor" data-cmd="underline" title="Underline"><u>U</u></button>
                  <button type="button" class="fmt-btn js-rich-cmd" data-target="mat-desc-editor" data-cmd="insertUnorderedList" title="Bulleted list">•≡</button>
                  <button type="button" class="fmt-btn js-rich-cmd" data-target="mat-desc-editor" data-cmd="removeFormat" title="Clear formatting">Tx</button>
                </div>
                <div id="mat-desc-editor" class="cw-rich-editor" contenteditable="true" data-placeholder="Add study notes or reading guidance..."></div>
              </div>
            </div>
            <div id="mat-file-group" class="cw-form-group">
              <input type="file" id="mat-files" name="files" multiple class="cw-hidden-file-input" aria-label="Upload material attachments" />
              <div id="mat-attachments-preview" class="ann-attachments-preview hidden"></div>
              <div class="ann-attach-bar">
                <span class="ann-attach-label">Attach</span>
                <div class="ann-attach-actions">
                  <button type="button" class="ann-attach-btn js-cw-attach-youtube" data-prefix="mat" title="Add YouTube video"><svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"/></svg><span>YouTube</span></button>
                  <button type="button" class="ann-attach-btn js-cw-attach-file" data-prefix="mat" title="Upload file"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg><span>Upload file</span></button>
                  <button type="button" class="ann-attach-btn js-cw-attach-link" data-prefix="mat" title="Add link"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg><span>Add link</span></button>
                </div>
              </div>
              <div id="mat-attachment-metadata"></div>
              <small id="mat-existing-file-note" style="color:#64748b; display:none;"></small>
            </div>
          </div>
          <footer class="cw-modal-footer">
            <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="material-modal">Cancel</button>
            <button type="submit" id="mat-submit-btn" class="cw-btn-primary">Post Material</button>
          </footer>
        </form>
      </div>
    </div>
  </c:if>

  <div id="cw-youtube-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="cw-youtube-title">
    <div class="modal-box sub-modal-box">
      <div class="modal-header"><h2 id="cw-youtube-title" class="modal-title">Insert YouTube video</h2><button type="button" class="icon-btn js-cw-close-submodal" aria-label="Close">&times;</button></div>
      <div class="modal-form">
        <div class="form-group"><label for="cw-youtube-url" class="form-label">YouTube URL</label><input type="url" id="cw-youtube-url" class="form-input" placeholder="https://www.youtube.com/watch?v=..."></div>
        <div class="form-group"><label for="cw-youtube-name" class="form-label">Title (optional)</label><input type="text" id="cw-youtube-name" class="form-input" maxlength="200" placeholder="e.g. Lesson overview"></div>
        <p id="cw-youtube-error" class="modal-inline-error hidden"></p>
        <div class="modal-footer"><button type="button" class="btn-secondary js-cw-close-submodal">Cancel</button><button type="button" id="cw-youtube-add" class="btn-primary">Add video</button></div>
      </div>
    </div>
  </div>
  <div id="cw-link-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="cw-link-title">
    <div class="modal-box sub-modal-box">
      <div class="modal-header"><h2 id="cw-link-title" class="modal-title">Add link</h2><button type="button" class="icon-btn js-cw-close-submodal" aria-label="Close">&times;</button></div>
      <div class="modal-form">
        <div class="form-group"><label for="cw-link-url" class="form-label">Link URL</label><input type="url" id="cw-link-url" class="form-input" placeholder="https://example.com/resource"></div>
        <div class="form-group"><label for="cw-link-name" class="form-label">Display title (optional)</label><input type="text" id="cw-link-name" class="form-input" maxlength="200" placeholder="e.g. Course syllabus"></div>
        <p id="cw-link-error" class="modal-inline-error hidden"></p>
        <div class="modal-footer"><button type="button" class="btn-secondary js-cw-close-submodal">Cancel</button><button type="button" id="cw-link-add" class="btn-primary">Add link</button></div>
      </div>
    </div>
  </div>

  <!-- ==================== STUDENT "VIEW YOUR WORK" MODAL ==================== -->
  <c:if test="${isStudent}">
    <div id="student-work-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="student-work-title">
      <div class="cw-modal-dialog">
        <header class="cw-modal-header">
          <h2 id="student-work-title" class="cw-modal-title">Your Work — <c:out value="${classroom.className}" /></h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="student-work-modal" aria-label="Close">&times;</button>
        </header>
        <div class="cw-modal-body">
          <c:choose>
            <c:when test="${empty page.studentWorkItems}">
              <p style="color:#64748b; text-align:center; padding:24px 0;">No assignments have been posted in this class yet.</p>
            </c:when>
            <c:otherwise>
              <div class="cw-table-wrap">
                <table class="cw-table">
                  <thead>
                    <tr>
                      <th>Assignment</th>
                      <th>Due</th>
                      <th>Status</th>
                      <th>Score</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    <c:forEach var="work" items="${page.studentWorkItems}">
                      <tr>
                        <td><strong><c:out value="${work.title}" /></strong></td>
                        <td><c:out value="${work.dueFormatted}" /></td>
                        <td>
                          <c:choose>
                            <c:when test="${work.studentStatus eq 'TURNED_IN' or work.studentStatus eq 'SUBMITTED'}">
                              <span class="cw-pill cw-pill-green"><c:out value="${work.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${work.studentStatus eq 'TURNED_IN_LATE'}">
                              <span class="cw-pill cw-pill-amber"><c:out value="${work.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${work.studentStatus eq 'MISSING'}">
                              <span class="cw-pill cw-pill-red"><c:out value="${work.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${work.studentStatus eq 'GRADED'}">
                              <span class="cw-pill cw-pill-blue"><c:out value="${work.studentStatusLabel}" /></span>
                            </c:when>
                            <c:when test="${work.studentStatus eq 'EXCUSED'}">
                              <span class="cw-pill cw-pill-purple"><c:out value="${work.studentStatusLabel}" /></span>
                            </c:when>
                            <c:otherwise>
                              <span class="cw-pill cw-pill-neutral"><c:out value="${work.studentStatusLabel}" /></span>
                            </c:otherwise>
                          </c:choose>
                        </td>
                        <td>
                          <c:choose>
                            <c:when test="${not empty work.studentScoreText}">
                              <c:out value="${work.studentScoreText}" />
                            </c:when>
                            <c:otherwise>— / ${work.maxScore}</c:otherwise>
                          </c:choose>
                        </td>
                        <td style="text-align:right;">
                          <a href="${pageContext.request.contextPath}${work.detailUrl}" class="cw-btn-secondary">Open</a>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:otherwise>
          </c:choose>
        </div>
        <footer class="cw-modal-footer">
          <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="student-work-modal">Close</button>
        </footer>
      </div>
    </div>
  </c:if>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/classwork.js?v=4"></script>
  <c:if test="${not empty focusMaterialId}"><script>window.addEventListener("load", function () { var target = document.getElementById("material-item-${focusMaterialId}"); if (target) { target.scrollIntoView({ behavior: "smooth", block: "center" }); target.classList.add("is-expanded"); } });</script></c:if>
</body>
</html>
