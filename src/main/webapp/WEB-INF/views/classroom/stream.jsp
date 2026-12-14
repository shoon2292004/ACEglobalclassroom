<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${classroom.className}" /> — Stream | Global Classroom</title>
  <link rel="icon" href="data:,">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classroom.css?v=6">
</head>
<body>

  <div class="app-shell">
    <!-- 1. Top Header -->
    <jsp:include page="../layout/header.jsp" />

    <div class="app-body">
      <!-- 2. Left Sidebar -->
      <jsp:include page="../layout/sidebar.jsp" />

      <div class="main-wrapper">
        <main class="classroom-container">

          <!-- Flash Alerts -->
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
          <nav class="classroom-tabs" aria-label="Classroom sections" style="margin-bottom: 18px;">
            <a href="${pageContext.request.contextPath}/classroom/stream?id=${classroom.id}" class="classroom-tab active">
              Stream
            </a>
            <a href="${pageContext.request.contextPath}/classroom/classwork?id=${classroom.id}" class="classroom-tab">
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

          <!-- ==================== HERO BANNER ==================== -->
          <div class="hero-banner-shell">
            <section id="stream-hero-banner"
                     class="stream-hero-banner ${bannerTheme} ${not empty bannerImageUrl ? 'has-banner-image' : ''}"
                     <c:if test="${not empty bannerImageUrl}">style="background-image: url('${pageContext.request.contextPath}${fn:escapeXml(bannerImageUrl)}');"</c:if>>
              <div class="hero-rings" aria-hidden="true"></div>

              <div class="hero-top-row hero-top-row-end">
                <!-- Instructor Pill -->
                <div class="instructor-pill">
                  <span class="instructor-initial">
                    <c:out value="${classroom.teacherInitial}" />
                  </span>
                  <span class="instructor-name"><c:out value="${classroom.teacherFullName}" /></span>
                </div>
              </div>

              <div class="hero-bottom-row">
                <div class="hero-bottom-info">
                  <h1 class="hero-class-title"><c:out value="${classroom.className}" /></h1>
                  <p class="hero-class-meta">
                    <c:if test="${not empty classroom.section}">
                      <span><c:out value="${classroom.section}" /></span>
                    </c:if>
                    <c:if test="${not empty classroom.section and not empty classroom.subject}">
                      <span> · </span>
                    </c:if>
                    <c:if test="${not empty classroom.subject}">
                      <span><c:out value="${classroom.subject}" /></span>
                    </c:if>
                  </p>
                </div>

                <div class="hero-bottom-actions">
                  <c:if test="${isTeacherOrOwner}">
                    <button type="button" id="open-customize-appearance-btn" class="hero-action-btn"
                            title="Customize appearance" aria-label="Customize appearance">
                      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M12 20h9" />
                        <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z" />
                      </svg>
                    </button>
                  </c:if>
                  <button type="button" id="toggle-class-info-btn" class="hero-action-btn"
                          title="View class information" aria-label="View class information" aria-expanded="false">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                      <circle cx="12" cy="12" r="10" />
                      <line x1="12" y1="16" x2="12" y2="12" />
                      <line x1="12" y1="8" x2="12.01" y2="8" />
                    </svg>
                  </button>
                </div>
              </div>
            </section>

            <!-- Expandable Class Information Drawer -->
            <div id="class-info-drawer" class="class-info-drawer hidden">
              <c:if test="${isTeacherOrOwner}">
                <div class="class-info-row">
                  <span class="class-info-label">Class code</span>
                  <span id="class-info-code-value" class="class-info-value mono-value"><c:out value="${classroom.classCode}" /></span>
                </div>
              </c:if>
              <div class="class-info-row">
                <span class="class-info-label">Subject</span>
                <span class="class-info-value">
                  <c:out value="${not empty classroom.subject ? classroom.subject : '—'}" />
                </span>
              </div>
              <div class="class-info-row">
                <span class="class-info-label">Section</span>
                <span class="class-info-value">
                  <c:out value="${not empty classroom.section ? classroom.section : '—'}" />
                </span>
              </div>
              <div class="class-info-row">
                <span class="class-info-label">Teacher</span>
                <span class="class-info-value"><c:out value="${classroom.teacherFullName}" /></span>
              </div>
            </div>
          </div>

          <!-- ==================== 2-COLUMN STREAM BODY ==================== -->
          <div class="stream-grid">

            <!-- LEFT COLUMN: Class Code (Teacher/Owner only) & Upcoming Assignments -->
            <aside class="stream-sidebar">
              <c:if test="${isTeacherOrOwner}">
                <div id="class-code-card" class="class-code-card" data-code="${fn:escapeXml(classroom.classCode)}">
                  <div class="class-code-card-header">
                    <span class="class-code-card-title">Class code</span>
                    <div class="class-code-menu-wrapper">
                      <button type="button" id="class-code-menu-btn" class="icon-btn-sm"
                              aria-haspopup="true" aria-expanded="false" aria-label="Class code options" title="More options">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                          <circle cx="12" cy="5" r="2" />
                          <circle cx="12" cy="12" r="2" />
                          <circle cx="12" cy="19" r="2" />
                        </svg>
                      </button>
                      <div id="class-code-dropdown-menu" class="class-code-dropdown hidden">
                        <button type="button" id="menu-copy-class-code-btn" class="class-code-dropdown-item">Copy class code</button>
                        <button type="button" id="menu-display-class-code-btn" class="class-code-dropdown-item">Display</button>
                        <button type="button" id="menu-reset-class-code-btn" class="class-code-dropdown-item">Reset class code</button>
                        <button type="button" id="menu-hide-class-code-btn" class="class-code-dropdown-item">Hide</button>
                      </div>
                    </div>
                  </div>
                  <div class="class-code-card-body">
                    <span id="class-code-card-value" class="class-code-value"><c:out value="${classroom.classCode}" /></span>
                    <button type="button" id="open-class-code-modal-btn" class="icon-btn-sm"
                            title="Display class code" aria-label="Display class code fullscreen">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <polyline points="15 3 21 3 21 9" />
                        <polyline points="9 21 3 21 3 15" />
                        <line x1="21" y1="3" x2="14" y2="10" />
                        <line x1="3" y1="21" x2="10" y2="14" />
                      </svg>
                    </button>
                  </div>
                  <span id="class-code-copy-feedback" class="class-code-copied-toast hidden">Class code copied</span>
                </div>

                <button type="button" id="show-class-code-pill" class="show-class-code-pill hidden">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                    <circle cx="12" cy="12" r="3" />
                  </svg>
                  <span>Show class code</span>
                </button>
              </c:if>

              <div class="upcoming-card">
                <div class="upcoming-header">
                  <h2 class="upcoming-title">Upcoming</h2>
                  <c:if test="${not empty upcomingAssignments}">
                    <span class="due-badge">${fn:length(upcomingAssignments)} due</span>
                  </c:if>
                </div>

                <c:choose>
                  <c:when test="${not empty upcomingAssignments}">
                    <div class="upcoming-list">
                      <c:forEach var="item" items="${upcomingAssignments}">
                        <a href="${pageContext.request.contextPath}/assignment/detail?id=${item.id}" class="upcoming-item">
                          <span class="upcoming-due"><c:out value="${item.dueFormatted}" /></span>
                          <span class="upcoming-name"><c:out value="${item.title}" /></span>
                        </a>
                      </c:forEach>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <p class="upcoming-empty">Woohoo, no work due soon! Enjoy your free time 🎉</p>
                  </c:otherwise>
                </c:choose>

                <div class="upcoming-footer">
                  <a href="${pageContext.request.contextPath}/classroom/classwork?id=${classroom.id}" class="view-all-link">
                    View all →
                  </a>
                </div>
              </div>
            </aside>

            <!-- RIGHT COLUMN: New Announcement Action & Feed -->
            <section class="stream-feed"
                     data-classroom-id="${classroom.id}"
                     data-classroom-name="${fn:escapeXml(classroom.className)}"
                     data-teacher-id="${classroom.teacherId}"
                     data-current-user-id="${sessionScope.loggedInUser.id}"
                     data-current-user-name="${fn:escapeXml(sessionScope.loggedInUser.fullName)}"
                     data-current-user-initial="${fn:toUpperCase(fn:substring(sessionScope.loggedInUser.fullName, 0, 1))}"
                     data-is-teacher-or-owner="${isTeacherOrOwner}"
                     data-is-muted-student="${classroom.mutedStudent}"
                     data-current-member-role="${currentMemberRole}">

              <!-- Role-Aware "New announcement" Trigger (Teacher/Owner OR Unmuted Active Student) -->
              <c:if test="${classroom.mutedStudent}">
                <div class="alert-banner alert-error">
                  <span>You are muted by your teacher and cannot post announcements or comments in this classroom.</span>
                </div>
              </c:if>
              <c:if test="${(isTeacherOrOwner or isStudent) and not classroom.mutedStudent}">
                <div class="stream-top-actions">
                  <button type="button" class="new-announcement-btn" id="open-announcement-modal-btn">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M12 20h9" />
                      <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z" />
                    </svg>
                    <span><c:out value="${isTeacherOrOwner ? 'New announcement' : 'Share something with your class'}" /></span>
                  </button>
                </div>
              </c:if>

              <!-- Announcements Feed Container -->
              <div id="announcements-feed-list">
                <c:forEach var="feedItem" items="${streamFeed}">
                  <c:choose>
                    <c:when test="${feedItem.type eq 'ANNOUNCEMENT'}">
                      <c:set var="post" value="${feedItem.announcement}" />
                      <article class="post-card ${post.status eq 'Draft' ? 'is-draft-card' : ''}"
                               id="post-${post.id}"
                               data-post-id="${post.id}"
                               data-author-id="${post.authorId}"
                               data-author-name="${fn:escapeXml(post.authorName)}">
                        <header class="post-header" style="display:flex; justify-content:space-between; align-items:flex-start;">
                          <div class="post-author-info">
                            <div class="avatar-circle">
                              <c:out value="${post.authorInitial}" />
                            </div>
                            <div>
                              <div class="post-author-row">
                                <span class="post-author-name"><c:out value="${post.authorName}" /></span>
                                <c:choose>
                                  <c:when test="${post.authorRole eq 'TEACHER'}">
                                    <span class="role-badge-coteacher">Co-teacher</span>
                                  </c:when>
                                  <c:when test="${post.instructorPost}">
                                    <span class="role-badge-instructor">Teacher</span>
                                  </c:when>
                                  <c:otherwise>
                                    <span class="role-badge-student">Student</span>
                                  </c:otherwise>
                                </c:choose>
                                <c:if test="${post.status eq 'Draft'}">
                                  <span class="post-status-badge post-status-draft">Draft</span>
                                </c:if>
                                <c:if test="${not post.targetAllStudents}">
                                  <span class="post-target-badge" title="<c:out value='${fn:join(post.recipientNames, ", ")}' />">
                                    For ${post.recipientCount} ${post.recipientCount == 1 ? 'student' : 'students'}
                                  </span>
                                </c:if>
                              </div>
                              <span class="post-timestamp"><c:out value="${post.createdAtFormatted}" /></span>
                            </div>
                          </div>

                          <div class="post-header-actions">
                            <c:if test="${post.status eq 'Draft' and sessionScope.loggedInUser.id == post.authorId}">
                              <button type="button" class="btn-publish-draft" data-id="${post.id}">Publish now</button>
                            </c:if>
                            <div class="post-menu-wrapper">
                              <button type="button" class="icon-btn-sm post-menu-btn"
                                      aria-haspopup="true" aria-expanded="false"
                                      aria-label="Post options" title="More options">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                  <circle cx="12" cy="5" r="2" />
                                  <circle cx="12" cy="12" r="2" />
                                  <circle cx="12" cy="19" r="2" />
                                </svg>
                              </button>
                              <div class="post-dropdown-menu hidden">
                                <c:if test="${sessionScope.loggedInUser.id == post.authorId}">
                                  <button type="button" class="post-dropdown-item edit-post-btn" data-id="${post.id}">Edit</button>
                                  <button type="button" class="post-dropdown-item move-post-top-btn" data-id="${post.id}">Move to top</button>
                                </c:if>
                                <button type="button" class="post-dropdown-item copy-post-link-btn" data-id="${post.id}">Copy link</button>
                                <c:if test="${sessionScope.loggedInUser.id != post.authorId}">
                                  <button type="button" class="post-dropdown-item report-post-btn" data-id="${post.id}" data-author="${fn:escapeXml(post.authorName)}">Report abuse</button>
                                </c:if>
                                <c:if test="${sessionScope.loggedInUser.id == post.authorId or isTeacherOrOwner}">
                                  <button type="button" class="post-dropdown-item is-danger delete-post-btn" data-id="${post.id}">Delete</button>
                                </c:if>
                              </div>
                            </div>
                          </div>
                        </header>

                        <div class="post-body">
                          <c:if test="${not empty post.content}">
                            <div class="post-rich-content">${post.content}</div>
                          </c:if>

                          <c:if test="${not empty post.attachments}">
                            <div class="post-attachments-list">
                              <c:forEach var="att" items="${post.attachments}">
                                <c:choose>
                                  <c:when test="${att.attachmentType eq 'YOUTUBE'}">
                                    <a href="${fn:escapeXml(att.url)}" target="_blank" rel="noopener noreferrer"
                                       class="post-attachment-card ann-attachment-card att-youtube"
                                       data-att-type="YOUTUBE"
                                       data-att-title="${fn:escapeXml(att.title)}"
                                       data-att-url="${fn:escapeXml(att.url)}"
                                       data-youtube-id="${fn:escapeXml(att.youtubeVideoId)}">
                                      <div class="att-thumb-box">
                                        <img src="https://img.youtube.com/vi/${fn:escapeXml(att.youtubeVideoId)}/hqdefault.jpg"
                                             alt="${fn:escapeXml(att.title)}" loading="lazy">
                                        <span class="att-yt-play" aria-hidden="true">▶</span>
                                      </div>
                                      <div class="att-card-info">
                                        <span class="att-card-title"><c:out value="${att.title}" /></span>
                                        <span class="att-card-meta">YouTube video</span>
                                      </div>
                                    </a>
                                  </c:when>
                                  <c:when test="${att.attachmentType eq 'FILE'}">
                                    <div class="post-attachment-card att-file">
                                      <a href="${pageContext.request.contextPath}${att.downloadUrl}" target="_blank" rel="noopener"
                                         class="att-file-main ann-attachment-card"
                                         data-att-type="FILE"
                                         data-att-title="${fn:escapeXml(att.originalFileName)}"
                                         data-att-url="${pageContext.request.contextPath}${att.downloadUrl}"
                                         data-att-download-url="${pageContext.request.contextPath}${att.downloadUrl}?download=true"
                                         data-att-mime="${fn:escapeXml(att.mimeType)}"
                                         data-att-size="${fn:escapeXml(att.fileSizeFormatted)}">
                                        <div class="att-icon-badge att-icon-file" aria-hidden="true">
                                          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                                            <polyline points="14 2 14 8 20 8"/>
                                          </svg>
                                        </div>
                                        <div class="att-card-info">
                                          <span class="att-card-title"><c:out value="${att.originalFileName}" /></span>
                                          <span class="att-card-meta"><c:out value="${att.fileSizeFormatted}" /></span>
                                        </div>
                                      </a>
                                      <a href="${pageContext.request.contextPath}${att.downloadUrl}?download=true" class="att-download-link" title="Download file" aria-label="Download file" download>
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                                          <polyline points="7 10 12 15 17 10"/>
                                          <line x1="12" y1="15" x2="12" y2="3"/>
                                        </svg>
                                      </a>
                                    </div>
                                  </c:when>
                                  <c:otherwise>
                                    <a href="${fn:escapeXml(att.url)}" target="_blank" rel="noopener noreferrer" class="post-attachment-card att-link">
                                      <div class="att-icon-badge att-icon-link" aria-hidden="true">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                          <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/>
                                          <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/>
                                        </svg>
                                      </div>
                                      <div class="att-card-info">
                                        <span class="att-card-title"><c:out value="${att.title}" /></span>
                                        <span class="att-card-meta"><c:out value="${att.url}" /></span>
                                      </div>
                                    </a>
                                  </c:otherwise>
                                </c:choose>
                              </c:forEach>
                            </div>
                          </c:if>
                        </div>

                        <!-- Card Bottom Link Only: "Add comment" or "N class comments" -->
                        <div class="post-comments-footer" data-comment-count="${post.commentCount}">
                          <button type="button" class="open-comments-modal-btn" data-post-id="${post.id}">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                            </svg>
                            <span class="comment-trigger-label">
                              <c:choose>
                                <c:when test="${post.commentCount == 0}">Add comment</c:when>
                                <c:when test="${post.commentCount == 1}">1 class comment</c:when>
                                <c:otherwise>${post.commentCount} class comments</c:otherwise>
                              </c:choose>
                            </span>
                          </button>

                          <!-- Hidden Comment Data Store for Modal -->
                          <template class="post-comments-data" id="post-comments-data-${post.id}">
                            <c:forEach var="cmt" items="${post.comments}">
                              <div class="comment-item-data"
                                   data-id="${cmt.id}"
                                   data-user-id="${cmt.userId}"
                                   data-edited="${cmt.edited}"
                                   data-initial="${fn:escapeXml(cmt.userInitial)}"
                                   data-author="${fn:escapeXml(cmt.userName)}"
                                   data-time="${fn:escapeXml(cmt.createdAtFormatted)}"><c:out value="${cmt.commentText}" /></div>
                            </c:forEach>
                          </template>
                        </div>
                      </article>
                    </c:when>
                    <c:otherwise>
                      <c:set var="activity" value="${feedItem.activity}" />
                      <c:set var="activityIcon" value="assignment" />
                      <c:set var="activityHref" value="${pageContext.request.contextPath}${activity.url}" />
                      <c:set var="externalMaterial" value="${feedItem.type eq 'MATERIAL' and (fn:startsWith(activity.url, 'https://') or fn:startsWith(activity.url, 'http://'))}" />
                      <c:if test="${externalMaterial}"><c:set var="activityHref" value="${activity.url}" /></c:if>
                      <c:choose><c:when test="${feedItem.type eq 'MATERIAL'}"><c:set var="activityIcon" value="material" /></c:when><c:when test="${feedItem.type eq 'REPORT_CARD'}"><c:set var="activityIcon" value="report" /></c:when></c:choose>
                      <a class="stream-activity-card" href="${fn:escapeXml(activityHref)}" target="${externalMaterial ? '_blank' : '_self'}" rel="${externalMaterial ? 'noopener noreferrer' : ''}">
                        <span class="stream-activity-icon ${activityIcon}" aria-hidden="true">
                          <c:choose>
                            <c:when test="${activityIcon eq 'assignment'}"><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M8 4h8l3 3v13H5V4h3z"/><path d="M14 4v4h5M8 12h8M8 16h8"/></svg></c:when>
                            <c:when test="${activityIcon eq 'material'}"><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M5 4h10l4 4v12H5z"/><path d="M14 4v5h5M8 13h8M8 16h6"/></svg></c:when>
                            <c:otherwise><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 19h16M6 16V9m6 7V5m6 11v-4"/><path d="M4 5h4v4H4zM10 2h4v3h-4zM16 9h4v3h-4z"/></svg></c:otherwise>
                          </c:choose>
                        </span>
                        <span class="stream-activity-copy"><strong><c:out value="${activity.authorName}" /> <c:choose><c:when test="${feedItem.type eq 'REPORT_CARD'}">published report cards for</c:when><c:otherwise>posted a new ${feedItem.type eq 'ASSIGNMENT' ? 'assignment' : 'material'}:</c:otherwise></c:choose> <c:out value="${activity.title}" /></strong><small><c:out value="${activity.postedAt}" /></small><c:if test="${feedItem.type eq 'REPORT_CARD'}"><span class="stream-report-card-link">View Report Card →</span></c:if></span>
                        <span class="stream-activity-arrow" aria-hidden="true">›</span>
                      </a>
                    </c:otherwise>
                  </c:choose>
                </c:forEach>
                <c:if test="${empty streamFeed}">
                  <div class="stream-empty-card" id="stream-empty-state">
                    <h3>This is where you can talk to your class</h3>
                    <p>Use the stream to share announcements, post updates, and respond to student questions.</p>
                  </div>
                </c:if>
              </div>
            </section>
          </div>

        </main>

        <!-- 3. Footer -->
        <jsp:include page="../layout/footer.jsp" />
      </div>
    </div>
  </div>

  <!-- ==================== CLASS COMMENTS MODAL ==================== -->
  <div id="class-comments-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="comments-modal-title">
    <div class="modal-box comments-modal-box">
      <div class="modal-header comments-modal-header">
        <h2 id="comments-modal-title" class="modal-title">Class comments</h2>
        <button type="button" class="icon-btn" id="close-comments-modal-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>

      <div class="comments-modal-body">
        <div id="modal-comments-list" class="modal-comments-list"></div>

        <c:choose>
          <c:when test="${classroom.mutedStudent}">
            <div class="alert-banner alert-error" style="margin:0;">
              <span>You are muted by your teacher and cannot post comments in this classroom.</span>
            </div>
          </c:when>
          <c:otherwise>
            <form id="modal-ajax-comment-form" class="comment-form">
              <div class="avatar-circle-sm">
                <c:out value="${fn:toUpperCase(fn:substring(sessionScope.loggedInUser.fullName, 0, 1))}" />
              </div>

              <div class="comment-box-shell">
                <div id="modal-comment-rich-input" class="comment-rich-input" contenteditable="true"
                     data-placeholder="Add class comment..."></div>
                <div class="comment-box-toolbar">
                  <button type="button" class="comment-fmt-btn" data-cmd="bold" title="Bold"><b>B</b></button>
                  <button type="button" class="comment-fmt-btn" data-cmd="italic" title="Italic"><i>I</i></button>
                  <button type="button" class="comment-fmt-btn" data-cmd="underline" title="Underline"><u>U</u></button>
                  <button type="button" class="comment-fmt-btn" data-cmd="insertUnorderedList" title="Bulleted list">•≡</button>
                  <button type="button" class="comment-fmt-btn" data-cmd="removeFormat" title="Clear formatting">Tx</button>
                </div>
              </div>

              <button type="submit" id="modal-comment-send-btn" class="comment-send-btn" title="Send comment" aria-label="Send comment">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z" />
                </svg>
              </button>
            </form>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>

  <!-- ==================== ROLE-AWARE ANNOUNCEMENT MODAL ==================== -->
  <div id="announcement-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="ann-modal-title">
    <div class="modal-box announcement-modal-box">
      <div class="modal-header">
        <h2 id="ann-modal-title" class="modal-title">Announcement</h2>
        <button type="button" class="icon-btn" id="close-ann-modal-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>

      <form id="ajax-announcement-form" class="modal-form" enctype="multipart/form-data">

        <!-- Teacher / Owner Targeting Controls ONLY -->
        <c:if test="${isTeacherOrOwner}">
          <div class="ann-for-row">
            <span class="ann-for-label">For</span>

            <!-- Multi-class selector dropdown -->
            <div class="ann-picker-wrapper">
              <button type="button" class="ann-target-pill ann-target-btn" id="ann-class-picker-btn" aria-expanded="false">
                <span id="ann-class-picker-label"><c:out value="${classroom.className}" /></span>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="6 9 12 15 18 9"/>
                </svg>
              </button>
              <div id="ann-class-dropdown" class="ann-picker-dropdown hidden">
                <c:forEach var="cls" items="${teachingClasses}">
                  <label class="ann-check-option">
                    <input type="checkbox" class="ann-class-checkbox" value="${cls.id}"
                           data-title="${fn:escapeXml(cls.title)}"
                           <c:if test="${cls.id == classroom.id}">checked</c:if>>
                    <span><c:out value="${cls.title}" /></span>
                  </label>
                </c:forEach>
              </div>
            </div>

            <!-- All students / Specific students button -->
            <button type="button" class="ann-target-pill ann-target-btn" id="ann-students-picker-btn">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                <circle cx="9" cy="7" r="4"/>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
              </svg>
              <span id="ann-students-picker-label">All students</span>
            </button>
          </div>
        </c:if>

        <!-- Rich Text Editor -->
        <div class="ann-editor-box">
          <label class="ann-editor-label">
            <c:out value="${isTeacherOrOwner ? 'Announce something to your class' : 'Share something with your class'}" />
          </label>
          <div id="ann-rich-editor" class="ann-rich-editor" contenteditable="true"
               data-placeholder="Share an update, schedule, or note with your class..."></div>

          <!-- Rich Text Toolbar (B, I, U, List, Clear) -->
          <div class="ann-editor-toolbar">
            <button type="button" class="fmt-btn" data-cmd="bold" title="Bold"><b>B</b></button>
            <button type="button" class="fmt-btn" data-cmd="italic" title="Italic"><i>I</i></button>
            <button type="button" class="fmt-btn" data-cmd="underline" title="Underline"><u>U</u></button>
            <button type="button" class="fmt-btn" data-cmd="insertUnorderedList" title="Bulleted list">•≡</button>
            <button type="button" class="fmt-btn" data-cmd="removeFormat" title="Clear formatting">Tx</button>
          </div>
        </div>

        <!-- Staged Attachments Preview -->
        <div id="ann-attachments-preview" class="ann-attachments-preview hidden"></div>

        <!-- Attachments Toolbar (YouTube, Upload file, Add link) -->
        <div class="ann-attach-bar">
          <span class="ann-attach-label">Attach</span>
          <div class="ann-attach-actions">
            <button type="button" class="ann-attach-btn" id="ann-attach-youtube-btn" title="Add YouTube video">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                <path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"/>
              </svg>
              <span>YouTube</span>
            </button>
            <button type="button" class="ann-attach-btn" id="ann-attach-file-btn" title="Upload file">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="17 8 12 3 7 8"/>
                <line x1="12" y1="3" x2="12" y2="15"/>
              </svg>
              <span>Upload file</span>
            </button>
            <button type="button" class="ann-attach-btn" id="ann-attach-link-btn" title="Add link">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/>
                <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/>
              </svg>
              <span>Add link</span>
            </button>
            <input type="file" id="ann-file-input" class="hidden" multiple>
          </div>
        </div>

        <div class="modal-footer">
          <button type="button" class="btn-secondary" id="cancel-ann-modal-btn">Cancel</button>

          <c:choose>
            <c:when test="${isTeacherOrOwner}">
              <div class="ann-post-split">
                <button type="submit" class="btn-primary ann-split-main" id="submit-ann-btn" data-status="Published">Post</button>
                <button type="button" class="btn-primary ann-split-toggle" id="ann-post-options-btn" aria-expanded="false" aria-label="Post options">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                    <polyline points="6 9 12 15 18 9"/>
                  </svg>
                </button>
                <div id="ann-post-options-menu" class="ann-post-options-menu hidden">
                  <button type="button" class="ann-post-opt-item" data-submit-status="Published">Post now</button>
                  <button type="button" class="ann-post-opt-item" data-submit-status="Draft">Save as draft</button>
                </div>
              </div>
            </c:when>
            <c:otherwise>
              <button type="submit" class="btn-primary" id="submit-ann-btn" data-status="Published">Post</button>
            </c:otherwise>
          </c:choose>
        </div>
      </form>
    </div>
  </div>

  <!-- ==================== TEACHER SUB-MODAL: ANNOUNCE TO (STUDENT PICKER) ==================== -->
  <c:if test="${isTeacherOrOwner}">
    <div id="ann-recipients-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="recipients-modal-title">
      <div class="modal-box sub-modal-box">
        <div class="modal-header">
          <h2 id="recipients-modal-title" class="modal-title">Announce to</h2>
          <button type="button" class="icon-btn" id="close-recipients-modal-btn" aria-label="Close">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="modal-form recipients-modal-body">
          <label class="ann-check-option ann-check-all">
            <input type="checkbox" id="ann-all-students-checkbox" checked>
            <span><strong>All students</strong></span>
          </label>
          <div class="recipients-list">
            <c:choose>
              <c:when test="${not empty classroomStudents}">
                <c:forEach var="st" items="${classroomStudents}">
                  <label class="ann-check-option">
                    <input type="checkbox" class="ann-student-checkbox" value="${st.id}" data-name="${fn:escapeXml(st.fullName)}" checked>
                    <span class="avatar-circle-sm"><c:out value="${st.initial}" /></span>
                    <span class="recipient-info">
                      <span class="recipient-name"><c:out value="${st.fullName}" /></span>
                      <span class="recipient-email"><c:out value="${st.email}" /></span>
                    </span>
                  </label>
                </c:forEach>
              </c:when>
              <c:otherwise>
                <p class="recipients-empty">No enrolled students in this class yet.</p>
              </c:otherwise>
            </c:choose>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn-primary" id="done-recipients-modal-btn">Done</button>
          </div>
        </div>
      </div>
    </div>
  </c:if>

  <!-- ==================== SUB-MODAL: YOUTUBE URL ==================== -->
  <div id="ann-youtube-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="yt-modal-title">
    <div class="modal-box sub-modal-box">
      <div class="modal-header">
        <h2 id="yt-modal-title" class="modal-title">Insert YouTube video</h2>
        <button type="button" class="icon-btn" id="close-yt-modal-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>
      <div class="modal-form">
        <div class="form-group">
          <label for="yt-url-input" class="form-label">YouTube URL</label>
          <input type="url" id="yt-url-input" class="form-input" placeholder="https://www.youtube.com/watch?v=...">
        </div>
        <div class="form-group">
          <label for="yt-title-input" class="form-label">Title (optional)</label>
          <input type="text" id="yt-title-input" class="form-input" maxlength="200" placeholder="e.g. Lecture 1 Overview">
        </div>
        <div id="yt-preview-box" class="yt-preview-box hidden">
          <img id="yt-preview-thumb" src="" alt="YouTube preview">
          <span id="yt-preview-id"></span>
        </div>
        <p id="yt-error-msg" class="modal-inline-error hidden"></p>
        <div class="modal-footer">
          <button type="button" class="btn-secondary" id="cancel-yt-modal-btn">Cancel</button>
          <button type="button" class="btn-primary" id="confirm-yt-btn">Add video</button>
        </div>
      </div>
    </div>
  </div>

  <!-- ==================== SUB-MODAL: ADD LINK ==================== -->
  <div id="ann-link-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="link-modal-title">
    <div class="modal-box sub-modal-box">
      <div class="modal-header">
        <h2 id="link-modal-title" class="modal-title">Add link</h2>
        <button type="button" class="icon-btn" id="close-link-modal-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>
      <div class="modal-form">
        <div class="form-group">
          <label for="link-url-input" class="form-label">Link URL</label>
          <input type="url" id="link-url-input" class="form-input" placeholder="https://example.com/resource">
        </div>
        <div class="form-group">
          <label for="link-title-input" class="form-label">Display title (optional)</label>
          <input type="text" id="link-title-input" class="form-input" maxlength="200" placeholder="e.g. Course Syllabus">
        </div>
        <p id="link-error-msg" class="modal-inline-error hidden"></p>
        <div class="modal-footer">
          <button type="button" class="btn-secondary" id="cancel-link-modal-btn">Cancel</button>
          <button type="button" class="btn-primary" id="confirm-link-btn">Add link</button>
        </div>
      </div>
    </div>
  </div>

  <!-- ==================== EDIT ANNOUNCEMENT MODAL ==================== -->
  <div id="edit-announcement-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="edit-ann-modal-title">
    <div class="modal-box announcement-modal-box">
      <div class="modal-header">
        <h2 id="edit-ann-modal-title" class="modal-title">Edit announcement</h2>
        <button type="button" class="icon-btn" id="close-edit-ann-modal-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>
      <form id="edit-announcement-form" class="modal-form">
        <div class="ann-editor-box">
          <label class="ann-editor-label" for="edit-ann-rich-editor">Update your announcement</label>
          <div id="edit-ann-rich-editor" class="ann-rich-editor" contenteditable="true"
               data-placeholder="Update announcement content..."></div>
          <div class="ann-editor-toolbar">
            <button type="button" class="edit-fmt-btn fmt-btn" data-cmd="bold" title="Bold"><b>B</b></button>
            <button type="button" class="edit-fmt-btn fmt-btn" data-cmd="italic" title="Italic"><i>I</i></button>
            <button type="button" class="edit-fmt-btn fmt-btn" data-cmd="underline" title="Underline"><u>U</u></button>
            <button type="button" class="edit-fmt-btn fmt-btn" data-cmd="insertUnorderedList" title="Bulleted list">•≡</button>
            <button type="button" class="edit-fmt-btn fmt-btn" data-cmd="removeFormat" title="Clear formatting">Tx</button>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn-secondary" id="cancel-edit-ann-modal-btn">Cancel</button>
          <button type="submit" class="btn-primary" id="save-edit-ann-btn">Save changes</button>
        </div>
      </form>
    </div>
  </div>

  <!-- ==================== REPORT ABUSE MODAL ==================== -->
  <div id="report-abuse-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="report-abuse-modal-title">
    <div class="modal-box sub-modal-box">
      <div class="modal-header">
        <h2 id="report-abuse-modal-title" class="modal-title">Report abuse</h2>
        <button type="button" class="icon-btn" id="close-report-abuse-modal-btn" aria-label="Close">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
      </div>
      <form id="report-abuse-form" class="modal-form">
        <p id="report-abuse-context" class="report-abuse-context">Report this post to the class owner for review.</p>
        <div class="report-reasons-list">
          <label class="report-reason-option">
            <input type="radio" name="reportReason" value="Spam or misleading" checked>
            <span>Spam or misleading</span>
          </label>
          <label class="report-reason-option">
            <input type="radio" name="reportReason" value="Harassment or bullying">
            <span>Harassment or bullying</span>
          </label>
          <label class="report-reason-option">
            <input type="radio" name="reportReason" value="Inappropriate or offensive content">
            <span>Inappropriate or offensive content</span>
          </label>
          <label class="report-reason-option">
            <input type="radio" name="reportReason" value="Academic dishonesty">
            <span>Academic dishonesty</span>
          </label>
          <label class="report-reason-option">
            <input type="radio" name="reportReason" value="Other">
            <span>Other</span>
          </label>
        </div>
        <div class="form-group">
          <label for="report-abuse-note" class="form-label">Additional details (optional)</label>
          <textarea id="report-abuse-note" class="form-input" rows="3" maxlength="300" placeholder="Provide extra context for the class owner..."></textarea>
        </div>
        <p id="report-abuse-error" class="modal-inline-error hidden"></p>
        <div class="modal-footer">
          <button type="button" class="btn-secondary" id="cancel-report-abuse-btn">Cancel</button>
          <button type="submit" class="btn-primary is-danger-btn" id="submit-report-abuse-btn">Submit report</button>
        </div>
      </form>
    </div>
  </div>

  <!-- ==================== ATTACHMENT LIGHTBOX PREVIEW MODAL ==================== -->
  <div id="attachment-preview-modal" class="lightbox-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="preview-modal-title">
    <div class="lightbox-topbar">
      <div class="lightbox-top-left">
        <button type="button" class="lightbox-icon-btn" id="close-preview-modal-btn" aria-label="Close preview" title="Close (Esc)">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>
        <div class="lightbox-title-wrap">
          <h2 id="preview-modal-title" class="lightbox-title">Attachment</h2>
          <span id="preview-modal-meta" class="lightbox-meta hidden"></span>
        </div>
      </div>

      <div class="lightbox-top-actions">
        <a href="#" id="preview-download-btn" class="lightbox-action-btn hidden" download>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          <span>Download</span>
        </a>
        <a href="#" id="preview-newtab-btn" target="_blank" rel="noopener noreferrer" class="lightbox-icon-btn" title="Open in new tab" aria-label="Open in new tab">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/>
            <polyline points="15 3 21 3 21 9"/>
            <line x1="10" y1="14" x2="21" y2="3"/>
          </svg>
        </a>
      </div>
    </div>

    <div id="preview-modal-stage" class="lightbox-stage"></div>
  </div>

  <!-- ==================== TEACHER/OWNER ONLY: CLASS CODE DISPLAY MODAL ==================== -->
  <c:if test="${isTeacherOrOwner}">
    <div id="class-code-display-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="class-code-modal-title">
      <div id="class-code-modal-box" class="modal-box class-code-modal-box">
        <div class="class-code-modal-header">
          <h2 id="class-code-modal-title" class="class-code-modal-heading">Class code</h2>
          <button type="button" class="icon-btn" id="close-class-code-modal-btn" aria-label="Close">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="class-code-modal-center">
          <div id="class-code-giant-text" class="class-code-giant-text"><c:out value="${classroom.classCode}" /></div>
        </div>

        <div class="class-code-modal-footer">
          <div class="class-code-modal-meta">
            <span class="class-code-modal-classname"><c:out value="${classroom.className}" /></span>
            <c:if test="${not empty classroom.section}">
              <span class="class-code-modal-section"><c:out value="${classroom.section}" /></span>
            </c:if>
          </div>
          <div class="class-code-modal-actions">
            <button type="button" id="modal-copy-class-code-btn" class="btn-copy-code">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <rect x="9" y="9" width="13" height="13" rx="2" ry="2" />
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" />
              </svg>
              <span id="modal-copy-code-label">Copy class code</span>
            </button>
            <button type="button" id="modal-fullscreen-class-code-btn" class="icon-btn"
                    title="Toggle fullscreen" aria-label="Toggle fullscreen">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <polyline points="15 3 21 3 21 9" />
                <polyline points="9 21 3 21 3 15" />
                <line x1="21" y1="3" x2="14" y2="10" />
                <line x1="3" y1="21" x2="10" y2="14" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== TEACHER/OWNER ONLY: CUSTOMIZE APPEARANCE MODAL ==================== -->
    <div id="customize-appearance-modal" class="modal-backdrop hidden" role="dialog" aria-modal="true" aria-labelledby="customize-modal-title">
      <div class="modal-box customize-modal-box">
        <div class="modal-header">
          <h2 id="customize-modal-title" class="modal-title">Customize appearance</h2>
          <button type="button" class="icon-btn" id="close-customize-modal-btn" aria-label="Close">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="modal-form customize-modal-body">
          <div id="customize-banner-preview"
               class="customize-banner-preview ${bannerTheme} ${not empty bannerImageUrl ? 'has-banner-image' : ''}"
               data-initial-theme="${fn:escapeXml(bannerTheme)}"
               data-initial-image="${fn:escapeXml(bannerImageUrl)}"
               <c:if test="${not empty bannerImageUrl}">style="background-image: url('${pageContext.request.contextPath}${fn:escapeXml(bannerImageUrl)}');"</c:if>>
            <div class="hero-rings" aria-hidden="true"></div>
            <div class="customize-preview-info">
              <span class="customize-preview-title"><c:out value="${classroom.className}" /></span>
              <c:if test="${not empty classroom.section}">
                <span class="customize-preview-meta"><c:out value="${classroom.section}" /></span>
              </c:if>
            </div>
          </div>

          <div class="customize-section">
            <div class="customize-header-row">
              <span class="customize-label">Select stream header image</span>
              <div class="customize-photo-actions">
                <button type="button" class="customize-photo-btn" id="open-select-photo-modal-btn">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                    <circle cx="8.5" cy="8.5" r="1.5"/>
                    <polyline points="21 15 16 10 5 21"/>
                  </svg>
                  <span>Select photo</span>
                </button>
                <button type="button" class="customize-photo-btn" id="open-upload-banner-btn">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                    <polyline points="17 8 12 3 7 8"/>
                    <line x1="12" y1="3" x2="12" y2="15"/>
                  </svg>
                  <span>Upload photo</span>
                </button>
                <button type="button" class="customize-photo-clear-btn ${empty bannerImageUrl ? 'hidden' : ''}" id="clear-banner-image-btn" title="Remove header image">
                  Clear
                </button>
                <input type="file" id="customize-banner-file-input" class="hidden" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp">
              </div>
            </div>
          </div>

          <div class="customize-section">
            <span class="customize-label">Select theme color</span>
            <div class="theme-swatches-row" role="radiogroup" aria-label="Banner theme colors">
              <button type="button" class="theme-swatch bg-banner-ocean ${bannerTheme eq 'bg-banner-ocean' or bannerTheme eq 'bg-banner-blue' ? 'is-selected' : ''}" data-theme="bg-banner-ocean" title="Ocean Blue" aria-label="Ocean Blue"></button>
              <button type="button" class="theme-swatch bg-banner-teal ${bannerTheme eq 'bg-banner-teal' ? 'is-selected' : ''}" data-theme="bg-banner-teal" title="Teal" aria-label="Teal"></button>
              <button type="button" class="theme-swatch bg-banner-indigo ${bannerTheme eq 'bg-banner-indigo' ? 'is-selected' : ''}" data-theme="bg-banner-indigo" title="Indigo" aria-label="Indigo"></button>
              <button type="button" class="theme-swatch bg-banner-amber ${bannerTheme eq 'bg-banner-amber' ? 'is-selected' : ''}" data-theme="bg-banner-amber" title="Amber" aria-label="Amber"></button>
              <button type="button" class="theme-swatch bg-banner-emerald ${bannerTheme eq 'bg-banner-emerald' ? 'is-selected' : ''}" data-theme="bg-banner-emerald" title="Emerald" aria-label="Emerald"></button>
              <button type="button" class="theme-swatch bg-banner-rose ${bannerTheme eq 'bg-banner-rose' ? 'is-selected' : ''}" data-theme="bg-banner-rose" title="Rose" aria-label="Rose"></button>
              <button type="button" class="theme-swatch bg-banner-plum ${bannerTheme eq 'bg-banner-plum' ? 'is-selected' : ''}" data-theme="bg-banner-plum" title="Plum" aria-label="Plum"></button>
              <button type="button" class="theme-swatch bg-banner-slate ${bannerTheme eq 'bg-banner-slate' ? 'is-selected' : ''}" data-theme="bg-banner-slate" title="Slate" aria-label="Slate"></button>
            </div>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn-secondary" id="cancel-customize-modal-btn">Cancel</button>
            <button type="button" class="btn-primary" id="save-customize-btn">Save</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== SUB-MODAL: SELECT PRESET BANNER PHOTO ==================== -->
    <div id="select-banner-photo-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="select-photo-modal-title">
      <div class="modal-box banner-gallery-modal-box">
        <div class="modal-header">
          <h2 id="select-photo-modal-title" class="modal-title">Select header image</h2>
          <button type="button" class="icon-btn" id="close-select-photo-modal-btn" aria-label="Close">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        <div class="modal-form banner-gallery-body">
          <div class="banner-gallery-grid">
            <button type="button" id="preset-clear-image-card" class="banner-preset-card banner-preset-none ${empty bannerImageUrl ? 'is-selected' : ''}">
              <div class="banner-preset-thumb banner-preset-none-thumb">
                <span>Theme color only</span>
              </div>
              <span class="banner-preset-label">No header image</span>
            </button>

            <c:forEach var="opt" items="${presetBanners}">
              <button type="button"
                      class="banner-preset-card ${bannerImageUrl eq opt.url ? 'is-selected' : ''}"
                      data-preset-url="${fn:escapeXml(opt.url)}">
                <div class="banner-preset-thumb">
                  <img src="${pageContext.request.contextPath}${fn:escapeXml(opt.url)}" alt="${fn:escapeXml(opt.label)}" loading="lazy">
                </div>
                <span class="banner-preset-label"><c:out value="${opt.label}" /></span>
              </button>
            </c:forEach>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn-secondary" id="cancel-select-photo-btn">Cancel</button>
            <button type="button" class="btn-primary" id="confirm-select-photo-btn">Select class theme</button>
          </div>
        </div>
      </div>
    </div>
  </c:if>

  <!-- CONTEXT_PATH ကို တစ်ကြိမ်သာ ကြေညာရန် -->
  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/classroom.js?v=14"></script>
</body>
</html>
