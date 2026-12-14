<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${detail.title}" /> — <c:out value="${classroom.className}" /> | Global Classroom</title>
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
        <main class="classroom-container classwork-container"
              data-assignment-id="${detail.assignmentId}"
              data-viewer-timezone="${fn:escapeXml(detail.viewerTimezone)}"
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

          <a href="${pageContext.request.contextPath}${backUrl}" class="cw-breadcrumb" style="margin-top: 6px;">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <line x1="19" y1="12" x2="5" y2="12"></line>
              <polyline points="12 19 5 12 12 5"></polyline>
            </svg>
            <span><c:out value="${backLabel}" /></span>
          </a>

          <!-- ==================== TEACHER VIEW (STUDENT WORK + INSTRUCTIONS TABS) ==================== -->
          <c:if test="${isTeacherOrOwner}">
            <div class="cw-subtabs" role="tablist" aria-label="Assignment views">
              <button type="button" class="cw-subtab-btn is-active" data-teacher-tab="student-work">Student work</button>
              <button type="button" class="cw-subtab-btn" data-teacher-tab="instructions">Instructions</button>
            </div>

            <!-- TAB 1: STUDENT WORK (DEFAULT FOR TEACHERS) -->
            <section id="teacher-tab-student-work">
              <div class="cw-kpi-strip" style="margin-top:0;">
                <div class="cw-kpi-box">
                  <div class="cw-kpi-val">${detail.turnedInCount}</div>
                  <div class="cw-kpi-lbl">Turned In</div>
                </div>
                <div class="cw-kpi-box">
                  <div class="cw-kpi-val">${detail.notSubmittedCount}</div>
                  <div class="cw-kpi-lbl">Not Submitted</div>
                </div>
                <div class="cw-kpi-box">
                  <div class="cw-kpi-val" style="color:#b91c1c;">${detail.missingCount}</div>
                  <div class="cw-kpi-lbl">Missing</div>
                </div>
                <div class="cw-kpi-box">
                  <div class="cw-kpi-val" style="color:#6d28d9;">${detail.excusedCount}</div>
                  <div class="cw-kpi-lbl">Excused</div>
                </div>
                <div class="cw-kpi-box">
                  <div class="cw-kpi-val" style="color:#2563eb;">${detail.gradedCount}</div>
                  <div class="cw-kpi-lbl">Graded</div>
                </div>
              </div>

              <c:choose>
                <c:when test="${empty detail.rosterRecords}">
                  <div class="cw-empty-state">
                    <h3>No students assigned</h3>
                    <p>No active students are assigned to this assignment yet.</p>
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="cw-grading-split">
                    <!-- Left Student List -->
                    <div>
                      <div style="margin-bottom:10px;">
                        <select id="teacher-roster-filter" class="cw-status-select" style="width:100%;" aria-label="Filter students by status">
                          <option value="ALL">All students (${fn:length(detail.rosterRecords)})</option>
                          <option value="TURNED_IN">Turned In</option>
                          <option value="NOT_SUBMITTED">Not Submitted</option>
                          <option value="MISSING">Missing</option>
                          <option value="GRADED">Graded</option>
                          <option value="EXCUSED">Excused</option>
                        </select>
                      </div>
                      <div id="teacher-roster-list"
                           class="cw-roster-list"
                           data-selected-record-id="${selectedRecordId}">
                        <c:forEach var="rec" items="${detail.rosterRecords}" varStatus="loop">
                          <button type="button"
                                  class="cw-roster-item ${loop.first ? 'is-selected' : ''}"
                                  data-record-id="${rec.recordId}"
                                  data-status="${rec.status}">
                            <div class="cw-student-cell" style="min-width:0;">
                              <span class="cw-avatar-sm"><c:out value="${rec.studentInitial}" /></span>
                              <div style="min-width:0;">
                                <div style="font-weight:600; color:#0f172a; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">
                                  <c:out value="${rec.studentName}" />
                                </div>
                                <div style="font-size:0.76rem; color:#64748b;">
                                  <c:out value="${rec.statusLabel}" />
                                  <c:if test="${not empty rec.pointsEarnedText}"> · <c:out value="${rec.pointsEarnedText}" /></c:if>
                                </div>
                              </div>
                            </div>
                            <c:if test="${rec.requestPending}">
                              <span class="cw-pill cw-pill-amber">Req</span>
                            </c:if>
                          </button>

                          <!-- Pre-rendered Review Pane Template for this student -->
                          <template id="review-tpl-${rec.recordId}">
                            <div style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:10px; padding-bottom:14px; border-bottom:1px solid #e2e8f0; margin-bottom:16px;">
                              <div class="cw-student-cell">
                                <span class="cw-avatar-sm"><c:out value="${rec.studentInitial}" /></span>
                                <div>
                                  <h3 style="margin:0; font-size:1.08rem; color:#0f172a;"><c:out value="${rec.studentName}" /></h3>
                                  <div style="font-size:0.8rem; color:#64748b;"><c:out value="${rec.studentEmail}" /></div>
                                </div>
                              </div>
                              <div style="display:flex; flex-wrap:wrap; gap:8px; align-items:center;">
                                <span class="cw-pill ${rec.status eq 'GRADED' ? 'cw-pill-blue' : (rec.status eq 'MISSING' ? 'cw-pill-red' : (rec.status eq 'EXCUSED' ? 'cw-pill-purple' : (rec.status eq 'TURNED_IN' or rec.status eq 'SUBMITTED' ? 'cw-pill-green' : (rec.status eq 'TURNED_IN_LATE' ? 'cw-pill-amber' : 'cw-pill-neutral'))))}">
                                  <c:out value="${rec.statusLabel}" />
                                </span>
                                <c:if test="${rec.locked}">
                                  <span class="cw-pill cw-pill-neutral">Locked</span>
                                </c:if>
                                <c:if test="${rec.attemptCount gt 0}">
                                  <button type="button"
                                          class="cw-btn-xs js-view-history-btn"
                                          data-template-id="history-tpl-${rec.recordId}"
                                          data-student-name="${fn:escapeXml(rec.studentName)}">
                                    History (${rec.attemptCount})
                                  </button>
                                </c:if>
                              </div>
                            </div>

                            <c:if test="${rec.requestPending}">
                              <div class="cw-banner-notice" style="flex-direction:column; align-items:stretch; gap:10px; background:#fffbeb; border:1.5px solid #f59e0b; color:#92400e;">
                                <div>
                                  <strong><c:out value="${rec.requestStatusLabel}" />:</strong>
                                  <c:out value="${rec.requestReason}" />
                                </div>
                                <c:if test="${detail.canManage}">
                                <div style="display:flex; flex-wrap:wrap; align-items:flex-end; justify-content:space-between; gap:10px;">
                                  <form method="post" action="${pageContext.request.contextPath}/assignment/request/review" style="display:flex; flex-wrap:wrap; align-items:flex-end; gap:8px; flex:1;">
                                    <input type="hidden" name="recordId" value="${rec.recordId}" />
                                    <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                    <input type="hidden" name="decision" value="APPROVE" />
                                    <c:if test="${rec.requestType eq 'LATE_SUBMISSION'}">
                                      <div style="display:flex; flex-direction:column; gap:4px; width:100%;">
                                        <div style="display:flex; align-items:center; justify-content:space-between; gap:8px;">
                                          <label style="font-size:0.74rem; font-weight:700; color:#78350f;">Allow submission until (min +1h)</label>
                                          <span class="js-ext-preview" style="font-size:0.74rem; font-weight:700; color:#92400e;"></span>
                                        </div>
                                        <div style="display:flex; flex-wrap:wrap; gap:6px; align-items:center;">
                                          <input type="date" name="extendedDueDateLocal" class="cw-input js-ext-date" style="padding:5px 8px; font-size:0.82rem; width:auto;" value="${fn:escapeXml(rec.extendedDueDateLocal)}" required />
                                          <input type="time" name="extendedDueTimeLocal" class="cw-input js-ext-time" style="padding:5px 8px; font-size:0.82rem; width:auto;" value="${fn:escapeXml(rec.extendedDueTimeLocal)}" required />
                                        </div>
                                        <div class="cw-ext-preset-row">
                                          <button type="button" class="cw-ext-preset-btn js-ext-preset-btn" data-preset-hours="1">+1h</button>
                                          <button type="button" class="cw-ext-preset-btn js-ext-preset-btn" data-preset-hours="2">+2h</button>
                                          <button type="button" class="cw-ext-preset-btn js-ext-preset-btn" data-preset-hours="24">+24h</button>
                                          <button type="button" class="cw-ext-preset-btn js-ext-preset-btn" data-preset="tomorrow-eod">Tomorrow 11:59 PM</button>
                                        </div>
                                      </div>
                                    </c:if>
                                    <button type="submit" class="cw-btn-primary" style="padding:6px 14px; font-size:0.82rem;">Approve</button>
                                  </form>
                                  <form method="post" action="${pageContext.request.contextPath}/assignment/request/review" style="display:inline;">
                                    <input type="hidden" name="recordId" value="${rec.recordId}" />
                                    <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                    <input type="hidden" name="decision" value="REJECT" />
                                    <button type="submit" class="cw-btn-danger-outline" style="padding:6px 12px; font-size:0.82rem;">Reject</button>
                                  </form>
                                </div>
                                </c:if>
                              </div>
                            </c:if>

                            <c:if test="${rec.requestStatus eq 'APPROVED' and rec.requestType eq 'LATE_SUBMISSION' and not empty rec.extendedDueFormatted and not rec.extensionExpired and rec.status ne 'GRADED' and not rec.locked}">
                              <div class="cw-banner-notice cw-banner-info" style="margin-bottom:14px;">
                                <span>Approved until <strong><c:out value="${rec.extendedDueFormatted}" /></strong></span>
                              </div>
                            </c:if>

                            <c:choose>
                              <c:when test="${rec.finalSubmission == null and (rec.status eq 'NOT_SUBMITTED' or rec.status eq 'MISSING')}">
                                <c:choose>
                                  <c:when test="${rec.requestStatus eq 'PENDING'}">
                                    <div class="cw-empty-state" style="padding:28px 20px; margin-top:6px;">
                                      <h3 style="margin:0 0 6px;">Waiting for student submission — please review the pending request above</h3>
                                      <p style="margin:0; font-size:0.88rem;">
                                        Approve or reject the student's request in the highlighted banner above before grading.
                                      </p>
                                    </div>
                                  </c:when>

                                  <c:when test="${rec.requestStatus eq 'APPROVED' and rec.requestType eq 'LATE_SUBMISSION' and not rec.extensionExpired and rec.status ne 'GRADED' and not rec.locked}">
                                    <div class="cw-empty-state" style="padding:28px 20px; margin-top:6px;">
                                      <h3 style="margin:0 0 6px;">Late submission approved — waiting for student to turn in</h3>
                                      <p style="margin:0 0 18px; font-size:0.88rem;">
                                        <c:choose>
                                          <c:when test="${not empty rec.extendedDueFormatted}">
                                            Approved until <strong><c:out value="${rec.extendedDueFormatted}" /></strong>.
                                          </c:when>
                                          <c:otherwise>
                                            The student has been granted an extension to submit their work.
                                          </c:otherwise>
                                        </c:choose>
                                      </p>
                                      <c:if test="${detail.canManage}">
                                      <div style="display:flex; flex-wrap:wrap; justify-content:center; gap:10px;">
                                        <form method="post" action="${pageContext.request.contextPath}/assignment/excuse" style="display:inline;">
                                          <input type="hidden" name="recordId" value="${rec.recordId}" />
                                          <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                          <button type="button"
                                                  class="cw-btn-secondary js-excuse-student-btn"
                                                  data-student-name="${fn:escapeXml(rec.studentName)}">
                                            Mark as Excused
                                          </button>
                                        </form>
                                      </div>
                                      </c:if>
                                    </div>
                                  </c:when>

                                  <c:otherwise>
                                    <div class="cw-empty-state" style="padding:28px 20px; margin-top:6px;">
                                      <h3 style="margin:0 0 6px;">No work submitted yet</h3>
                                      <p style="margin:0 0 18px; font-size:0.88rem;">
                                        This student has not turned in work for this assignment. You can excuse them or assign 0 points.
                                      </p>
                                      <c:if test="${detail.canManage}">
                                      <div style="display:flex; flex-wrap:wrap; justify-content:center; gap:10px;">
                                        <form method="post" action="${pageContext.request.contextPath}/assignment/excuse" style="display:inline;">
                                          <input type="hidden" name="recordId" value="${rec.recordId}" />
                                          <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                          <button type="button"
                                                  class="cw-btn-secondary js-excuse-student-btn"
                                                  data-student-name="${fn:escapeXml(rec.studentName)}">
                                            Mark as Excused
                                          </button>
                                        </form>
                                        <form method="post" action="${pageContext.request.contextPath}/assignment/grade" style="display:inline;">
                                          <input type="hidden" name="recordId" value="${rec.recordId}" />
                                          <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                          <input type="hidden" name="pointsEarned" value="0" />
                                          <button type="button"
                                                  class="cw-btn-danger-outline js-zero-grade-btn"
                                                  data-student-name="${fn:escapeXml(rec.studentName)}">
                                            Give 0 Points
                                          </button>
                                        </form>
                                      </div>
                                      </c:if>
                                    </div>
                                  </c:otherwise>
                                </c:choose>
                              </c:when>

                              <c:when test="${rec.status eq 'EXCUSED'}">
                                <div class="cw-banner-notice cw-banner-purple" style="margin-bottom:0; align-items:center; justify-content:space-between;">
                                  <span>Excused — This student is excluded from grade calculation for this assignment.</span>
                                  <c:if test="${detail.canManage}">
                                    <form method="post" action="${pageContext.request.contextPath}/assignment/unexcuse" style="margin:0; flex-shrink:0;">
                                      <input type="hidden" name="recordId" value="${rec.recordId}" />
                                      <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                      <button type="submit" class="cw-btn-secondary" style="padding:6px 12px; font-size:0.82rem;">Remove Excused</button>
                                    </form>
                                  </c:if>
                                </div>
                              </c:when>

                              <c:otherwise>
                                <div style="margin-bottom:18px;">
                                  <h4 style="margin:0 0 8px; font-size:0.9rem; color:#334155;">Latest Final Submission</h4>
                                  <c:choose>
                                    <c:when test="${rec.finalSubmission != null}">
                                      <div style="font-size:0.8rem; color:#64748b; margin-bottom:8px;">
                                        Attempt #${rec.finalSubmission.attemptNo} · Submitted <c:out value="${rec.finalSubmission.submittedAtFormatted}" />
                                      </div>
                                      <c:if test="${not empty rec.finalSubmission.submissionText}">
                                        <div style="background:#f8fafc; border:1px solid #e2e8f0; border-radius:10px; padding:12px; font-size:0.88rem; color:#1e293b; white-space:pre-wrap; margin-bottom:10px;"><c:out value="${rec.finalSubmission.submissionText}" /></div>
                                      </c:if>
                                      <c:if test="${not empty rec.finalSubmission.files}">
                                        <div class="cw-attachment-list">
                                          <c:forEach var="f" items="${rec.finalSubmission.files}">
                                            <div class="cw-attachment-row">
                                              <span class="cw-attachment-name"><c:out value="${f.fileName}" /></span>
                                              <div class="cw-attachment-actions">
                                                <a href="${pageContext.request.contextPath}${f.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-btn-xs">Open</a>
                                                <a href="${pageContext.request.contextPath}${f.downloadUrl}" class="cw-btn-xs">Download</a>
                                              </div>
                                            </div>
                                          </c:forEach>
                                        </div>
                                      </c:if>
                                      <c:if test="${empty rec.finalSubmission.submissionText and empty rec.finalSubmission.files}">
                                        <p style="font-size:0.85rem; color:#64748b; margin:0;">Graded without student attachments.</p>
                                      </c:if>
                                    </c:when>
                                  </c:choose>
                                </div>

                                <c:choose>
                                  <c:when test="${detail.canManage}">
                                    <form method="post" action="${pageContext.request.contextPath}/assignment/grade" style="border-top:1px solid #e2e8f0; padding-top:16px;">
                                      <input type="hidden" name="recordId" value="${rec.recordId}" />
                                      <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                                      <div class="cw-modal-two-col" style="grid-template-columns: 160px 1fr; gap:14px;">
                                        <div class="cw-form-group" style="margin-bottom:0;">
                                          <label class="cw-form-label" for="grade-pts-${rec.recordId}">Grade (out of ${detail.maxScore})</label>
                                          <input type="number"
                                                 id="grade-pts-${rec.recordId}"
                                                 name="pointsEarned"
                                                 class="cw-input"
                                                 min="0"
                                                 max="${detail.maxScore}"
                                                 step="0.5"
                                                 required
                                                 value="${fn:escapeXml(rec.pointsEarnedValue)}"
                                                 placeholder="0" />
                                        </div>
                                        <div class="cw-form-group" style="margin-bottom:0;">
                                          <label class="cw-form-label" for="grade-fb-${rec.recordId}">Private Feedback (optional)</label>
                                          <input type="text"
                                                 id="grade-fb-${rec.recordId}"
                                                 name="gradeFeedback"
                                                 class="cw-input"
                                                 value="${fn:escapeXml(rec.gradeFeedback)}"
                                                 placeholder="Add feedback for the student..." />
                                        </div>
                                      </div>
                                      <div style="display:flex; justify-content:flex-end; margin-top:14px;">
                                        <button type="submit" class="cw-btn-primary">Save &amp; Return Grade</button>
                                      </div>
                                    </form>
                                  </c:when>
                                  <c:otherwise>
                                    <div class="cw-banner-notice cw-banner-info" style="margin-top:12px; margin-bottom:0;">
                                      <span>Read-only: Only the assignment creator or class owner can grade or modify this assignment.</span>
                                    </div>
                                  </c:otherwise>
                                </c:choose>
                              </c:otherwise>
                            </c:choose>
                          </template>

                          <template id="history-tpl-${rec.recordId}">
                            <c:choose>
                              <c:when test="${empty rec.submissions}">
                                <p style="color:#64748b; text-align:center; padding:18px 0;">This student has not uploaded any attempts yet.</p>
                              </c:when>
                              <c:otherwise>
                                <c:forEach var="sub" items="${rec.submissions}">
                                  <div class="cw-attempt-item ${sub.finalSubmission ? 'is-final' : ''}">
                                    <div class="cw-attempt-head">
                                      <div style="display:flex; align-items:center; gap:8px;">
                                        <strong>Attempt #${sub.attemptNo}</strong>
                                        <c:if test="${sub.finalSubmission}">
                                          <span class="cw-pill cw-pill-blue">Final Submission</span>
                                        </c:if>
                                      </div>
                                      <span style="font-size:0.8rem; color:#64748b;"><c:out value="${sub.submittedAtFormatted}" /></span>
                                    </div>
                                    <c:if test="${not empty sub.submissionText}">
                                      <p style="margin:6px 0; font-size:0.88rem; color:#1e293b; white-space:pre-wrap;"><c:out value="${sub.submissionText}" /></p>
                                    </c:if>
                                    <c:if test="${not empty sub.files}">
                                      <div class="cw-attachment-list">
                                        <c:forEach var="f" items="${sub.files}">
                                          <div class="cw-attachment-row">
                                            <span class="cw-attachment-name"><c:out value="${f.fileName}" /></span>
                                            <div class="cw-attachment-actions">
                                              <a href="${pageContext.request.contextPath}${f.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-btn-xs">Open</a>
                                              <a href="${pageContext.request.contextPath}${f.downloadUrl}" class="cw-btn-xs">Download</a>
                                            </div>
                                          </div>
                                        </c:forEach>
                                      </div>
                                    </c:if>
                                  </div>
                                </c:forEach>
                              </c:otherwise>
                            </c:choose>
                          </template>
                        </c:forEach>
                      </div>
                    </div>

                    <!-- Right Review Pane -->
                    <div id="teacher-review-pane" class="cw-review-pane"></div>
                  </div>
                </c:otherwise>
              </c:choose>
            </section>

            <!-- TAB 2: INSTRUCTIONS (COMPACT LEFT-ALIGNED + EDIT BUTTON) -->
            <section id="teacher-tab-instructions" style="display:none;">
              <div class="cw-detail-card">
                <header class="cw-detail-header">
                  <div style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:10px; margin-bottom:8px;">
                    <div class="cw-detail-heading"><span class="cw-detail-assignment-icon" aria-hidden="true">☷</span><h2 class="cw-detail-title"><c:out value="${detail.title}" /></h2></div>
                    <div style="display:flex; align-items:center; gap:10px; flex-wrap:wrap;">
                      <c:if test="${detail.dueWithin24Hours}">
                        <span class="cw-pill cw-due-urgent">Due soon</span>
                      </c:if>
                      <c:if test="${detail.canManage}">
                      <button type="button"
                              id="open-detail-edit-assignment-btn"
                              class="cw-btn-secondary"
                              data-assignment-id="${detail.assignmentId}"
                              data-assigned-ids="${fn:escapeXml(detail.assignedStudentIdsCsv)}">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                          <path d="M12 20h9"></path>
                          <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path>
                        </svg>
                        <span>Edit Assignment</span>
                      </button>
                      </c:if>
                    </div>
                  </div>
                  <div class="cw-detail-meta">
                    <span>Assigned by <strong><c:out value="${detail.authorName}" /></strong></span>
                    <span>·</span>
                    <span>Posted <c:out value="${detail.postedAtFormatted}" /></span>
                    <span>·</span>
                    <span><strong>${detail.maxScore}</strong> points</span>
                    <span>·</span>
                    <span>
                      <c:choose>
                        <c:when test="${detail.hasDueDate}">Due <strong><c:out value="${detail.dueFormatted}" /></strong></c:when>
                        <c:otherwise>No due date</c:otherwise>
                      </c:choose>
                    </span>
                    <c:if test="${detail.maxAttempts != null}">
                      <span>·</span>
                      <span>Max <strong>${detail.maxAttempts}</strong> attempts</span>
                    </c:if>
                  </div>
                </header>
                <h3 class="cw-detail-section-title">Instructions</h3><div class="cw-detail-instructions"><c:choose><c:when test="${not empty detail.description}">${detail.description}</c:when><c:otherwise><span style="color:#64748b;">No additional instructions provided.</span></c:otherwise></c:choose></div>
                <c:if test="${not empty detail.attachments}"><div class="cw-classwork-attachments"><c:forEach var="att" items="${detail.attachments}"><div class="cw-classwork-attachment"><span class="cw-attachment-type cw-type-${att.type eq 'YOUTUBE' ? 'video' : fn:toLowerCase(att.type)}"><c:out value="${att.type eq 'YOUTUBE' ? 'VIDEO' : (att.type eq 'FILE' ? 'FILE' : 'LINK')}" /></span><span class="cw-attachment-info"><span class="cw-attachment-name" title="${fn:escapeXml(att.type eq 'FILE' ? att.fileName : att.title)}"><c:out value="${att.type eq 'FILE' ? att.fileName : att.title}" /></span><span class="cw-attachment-label"><c:out value="${att.type eq 'YOUTUBE' ? 'YouTube video' : (att.type eq 'FILE' ? 'File attachment' : 'External link')}" /></span></span><span class="cw-attachment-actions"><c:choose><c:when test="${att.type eq 'FILE'}"><a href="${pageContext.request.contextPath}${att.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a><a href="${pageContext.request.contextPath}${att.downloadUrl}" class="cw-attachment-action">Download</a></c:when><c:otherwise><a href="${fn:escapeXml(att.url)}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a></c:otherwise></c:choose></span></div></c:forEach></div></c:if>
              </div>
            </section>
          </c:if>

          <!-- ==================== STUDENT VIEW (COMPACT INSTRUCTIONS + CLEAN YOUR WORK) ==================== -->
          <c:if test="${isStudent}">
            <div class="cw-detail-grid">
              <section class="cw-detail-card">
                <header class="cw-detail-header">
                  <div style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:10px; margin-bottom:8px;">
                    <div class="cw-detail-heading"><span class="cw-detail-assignment-icon" aria-hidden="true">☷</span><h2 class="cw-detail-title"><c:out value="${detail.title}" /></h2></div>
                    <c:if test="${detail.dueWithin24Hours}">
                      <span id="js-due-countdown"
                            class="cw-pill cw-due-urgent"
                            data-seconds-left="${detail.remainingCountdownSeconds}">
                        Due soon
                      </span>
                    </c:if>
                  </div>
                  <div class="cw-detail-meta">
                    <span>Assigned by <strong><c:out value="${detail.authorName}" /></strong></span>
                    <span>·</span>
                    <span>Posted <c:out value="${detail.postedAtFormatted}" /></span>
                    <span>·</span>
                    <span><strong>${detail.maxScore}</strong> points</span>
                    <span>·</span>
                    <span>
                      <c:choose>
                        <c:when test="${detail.hasDueDate}">Due <strong><c:out value="${detail.dueFormatted}" /></strong></c:when>
                        <c:otherwise>No due date</c:otherwise>
                      </c:choose>
                    </span>
                    <c:if test="${detail.maxAttempts != null}">
                      <span>·</span>
                      <span>Max <strong>${detail.maxAttempts}</strong> attempts</span>
                    </c:if>
                  </div>
                </header>
                <h3 class="cw-detail-section-title">Instructions</h3><div class="cw-detail-instructions"><c:choose><c:when test="${not empty detail.description}">${detail.description}</c:when><c:otherwise><span style="color:#64748b;">No additional instructions provided.</span></c:otherwise></c:choose></div>
                <c:if test="${not empty detail.attachments}"><div class="cw-classwork-attachments"><c:forEach var="att" items="${detail.attachments}"><div class="cw-classwork-attachment"><span class="cw-attachment-type cw-type-${att.type eq 'YOUTUBE' ? 'video' : fn:toLowerCase(att.type)}"><c:out value="${att.type eq 'YOUTUBE' ? 'VIDEO' : (att.type eq 'FILE' ? 'FILE' : 'LINK')}" /></span><span class="cw-attachment-info"><span class="cw-attachment-name" title="${fn:escapeXml(att.type eq 'FILE' ? att.fileName : att.title)}"><c:out value="${att.type eq 'FILE' ? att.fileName : att.title}" /></span><span class="cw-attachment-label"><c:out value="${att.type eq 'YOUTUBE' ? 'YouTube video' : (att.type eq 'FILE' ? 'File attachment' : 'External link')}" /></span></span><span class="cw-attachment-actions"><c:choose><c:when test="${att.type eq 'FILE'}"><a href="${pageContext.request.contextPath}${att.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a><a href="${pageContext.request.contextPath}${att.downloadUrl}" class="cw-attachment-action">Download</a></c:when><c:otherwise><a href="${fn:escapeXml(att.url)}" target="_blank" rel="noopener noreferrer" class="cw-attachment-action">Open</a></c:otherwise></c:choose></span></div></c:forEach></div></c:if>
              </section>

              <!-- CLEAN STUDENT "YOUR WORK" CARD (LATEST SUBMISSION ONLY) -->
              <aside class="cw-detail-card">
                <div style="display:flex; align-items:center; justify-content:space-between; gap:10px; margin-bottom:10px;">
                  <h3 style="margin:0; font-size:1.08rem; color:#0f172a;">Your work</h3>
                  <c:choose>
                    <c:when test="${detail.studentStatus eq 'TURNED_IN' or detail.studentStatus eq 'SUBMITTED'}">
                      <span class="cw-pill cw-pill-green"><c:out value="${detail.studentStatusLabel}" /></span>
                    </c:when>
                    <c:when test="${detail.studentStatus eq 'TURNED_IN_LATE'}">
                      <span class="cw-pill cw-pill-amber"><c:out value="${detail.studentStatusLabel}" /></span>
                    </c:when>
                    <c:when test="${detail.studentStatus eq 'MISSING'}">
                      <span class="cw-pill cw-pill-red"><c:out value="${detail.studentStatusLabel}" /></span>
                    </c:when>
                    <c:when test="${detail.studentStatus eq 'GRADED'}">
                      <span class="cw-pill cw-pill-blue"><c:out value="${detail.studentStatusLabel}" /></span>
                    </c:when>
                    <c:when test="${detail.studentStatus eq 'EXCUSED'}">
                      <span class="cw-pill cw-pill-purple"><c:out value="${detail.studentStatusLabel}" /></span>
                    </c:when>
                    <c:otherwise>
                      <span class="cw-pill cw-pill-neutral"><c:out value="${detail.studentStatusLabel}" /></span>
                    </c:otherwise>
                  </c:choose>
                </div>

                <div style="font-size:0.82rem; color:#64748b; margin-bottom:12px;">
                  Attempts used: <strong>${detail.attemptCount}</strong><c:if test="${detail.maxAttempts != null}"> / ${detail.maxAttempts}</c:if>
                </div>

                <c:if test="${not empty detail.eligibilityMessage}">
                  <div class="cw-banner-notice ${detail.studentStatus eq 'EXCUSED' ? 'cw-banner-purple' : (detail.locked or !detail.canSubmit and !detail.canUnsubmit ? 'cw-banner-danger' : 'cw-banner-info')}">
                    <span><c:out value="${detail.eligibilityMessage}" /></span>
                  </div>
                </c:if>

                <c:if test="${detail.requestStatus ne 'NONE' and not (detail.requestStatus eq 'APPROVED' and detail.extensionExpired) and detail.studentStatus ne 'GRADED' and not detail.locked}">
                  <div class="cw-attempt-item" style="margin-bottom:12px;">
                    <span class="cw-pill ${detail.requestStatus eq 'APPROVED' ? 'cw-pill-green' : (detail.requestStatus eq 'REJECTED' ? 'cw-pill-red' : 'cw-pill-amber')}">
                      <c:out value="${detail.requestStatusLabel}" />
                    </span>
                    <c:if test="${detail.requestStatus eq 'APPROVED' and detail.requestType eq 'LATE_SUBMISSION' and not empty detail.extendedDueFormatted}">
                      <div style="margin-top:6px; font-size:0.82rem; font-weight:600; color:#15803d;">
                        Approved until <c:out value="${detail.extendedDueFormatted}" />
                      </div>
                    </c:if>
                    <p style="margin:6px 0 0; font-size:0.84rem; color:#475569;"><c:out value="${detail.requestReason}" /></p>
                  </div>
                </c:if>

                <!-- Latest Active Submission Only -->
                <c:if test="${detail.latestStudentSubmission != null}">
                  <div style="margin-bottom:14px;">
                    <c:if test="${not empty detail.latestStudentSubmission.pointsEarnedText}">
                      <div style="margin-bottom:8px;">
                        <span class="cw-pill cw-pill-green">Score: <c:out value="${detail.latestStudentSubmission.pointsEarnedText}" /></span>
                      </div>
                    </c:if>
                    <c:if test="${not empty detail.latestStudentSubmission.gradeFeedback}">
                      <p style="margin:0 0 8px; font-size:0.84rem; color:#334155;"><strong>Teacher feedback:</strong> <c:out value="${detail.latestStudentSubmission.gradeFeedback}" /></p>
                    </c:if>
                    <c:if test="${not empty detail.latestStudentSubmission.submissionText}">
                      <div style="background:#f8fafc; border:1px solid #e2e8f0; border-radius:10px; padding:10px 12px; font-size:0.86rem; color:#1e293b; white-space:pre-wrap; margin-bottom:8px;"><c:out value="${detail.latestStudentSubmission.submissionText}" /></div>
                    </c:if>
                    <c:if test="${not empty detail.latestStudentSubmission.files}">
                      <div class="cw-attachment-list">
                        <c:forEach var="f" items="${detail.latestStudentSubmission.files}">
                          <div class="cw-attachment-row">
                            <span class="cw-attachment-name"><c:out value="${f.fileName}" /></span>
                            <div class="cw-attachment-actions">
                              <a href="${pageContext.request.contextPath}${f.viewUrl}" target="_blank" rel="noopener noreferrer" class="cw-btn-xs">Open</a>
                              <a href="${pageContext.request.contextPath}${f.downloadUrl}" class="cw-btn-xs">Download</a>
                            </div>
                          </div>
                        </c:forEach>
                      </div>
                    </c:if>
                  </div>
                </c:if>

                <c:if test="${detail.canSubmit}">
                  <form method="post" action="${pageContext.request.contextPath}/assignment/submit" enctype="multipart/form-data">
                    <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                    <div class="cw-form-group">
                      <label class="cw-form-label" for="sub-files">Attachments</label>
                      <div class="cw-dropzone" id="sub-dropzone">
                        <input type="file" id="sub-files" name="files" multiple class="cw-hidden-file-input" />
                        <button type="button" id="sub-add-files" class="cw-btn-secondary">＋ Add files</button>
                        <p>or drag and drop files here</p>
                        <div id="sub-file-chips" class="cw-upload-queue"></div>
                      </div>
                    </div>
                    <div class="cw-form-group">
                      <label class="cw-form-label" for="sub-text">Written response / Notes</label>
                      <textarea id="sub-text" name="submissionText" class="cw-textarea cw-student-note" rows="4" placeholder="Write your response or notes for your teacher..."></textarea>
                    </div>
                    <button id="sub-turn-in" type="submit" class="cw-btn-primary" style="width:100%; justify-content:center; margin-top:4px;">
                      Turn in
                    </button>
                  </form>
                </c:if>

                <div id="mark-done-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="mark-done-title">
                  <div class="cw-modal-dialog cw-modal-box is-compact">
                    <header class="cw-modal-header"><h2 id="mark-done-title" class="cw-modal-title">Mark as done?</h2><button type="button" class="cw-modal-close js-close-modal" data-modal-id="mark-done-modal" aria-label="Close">&times;</button></header>
                    <div class="cw-modal-body"><p>You didn't attach work, so your teacher will just see it's done.</p></div>
                    <footer class="cw-modal-footer"><button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="mark-done-modal">Go back</button><button type="button" id="confirm-mark-done" class="cw-btn-primary">Mark as done</button></footer>
                  </div>
                </div>

                <c:if test="${detail.canUnsubmit}">
                  <form id="unsubmit-form" method="post" action="${pageContext.request.contextPath}/assignment/unsubmit">
                    <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
                    <button type="button" id="unsubmit-btn" class="cw-btn-danger-outline" style="width:100%; justify-content:center;">
                      Unsubmit
                    </button>
                  </form>
                </c:if>

                <c:if test="${detail.canRequestExtension}">
                  <button type="button" id="open-student-request-btn" class="cw-btn-secondary" style="width:100%; justify-content:center; margin-top:10px;">
                    Request Extension / Excuse
                  </button>
                </c:if>
              </aside>
            </div>
          </c:if>
        </main>
      </div>
    </div>
  </div>

  <!-- ==================== STUDENT REQUEST MODAL ==================== -->
  <c:if test="${isStudent}">
    <div id="student-request-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="req-modal-title">
      <div class="cw-modal-dialog cw-modal-box is-compact">
        <header class="cw-modal-header">
          <h2 id="req-modal-title" class="cw-modal-title">Request Extension or Excuse</h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="student-request-modal" aria-label="Close">&times;</button>
        </header>
        <form class="cw-modal-form" method="post" action="${pageContext.request.contextPath}/assignment/request">
          <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
          <div class="cw-modal-body">
            <div class="cw-form-group">
              <label class="cw-form-label" for="req-type">Request Type</label>
              <select id="req-type" name="requestType" class="cw-select" required>
                <option value="LATE_SUBMISSION">Late Submission Extension</option>
                <option value="EXCUSE">Excuse (Exclude from Grade)</option>
              </select>
            </div>
            <div class="cw-form-group">
              <label class="cw-form-label" for="req-reason">Reason *</label>
              <textarea id="req-reason" name="reason" class="cw-textarea" rows="4" maxlength="1000" required placeholder="Explain briefly why you need a late submission extension or excuse..."></textarea>
            </div>
          </div>
          <footer class="cw-modal-footer">
            <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="student-request-modal">Cancel</button>
            <button type="submit" class="cw-btn-primary">Submit Request</button>
          </footer>
        </form>
      </div>
    </div>
  </c:if>

  <!-- ==================== TEACHER REVIEW REQUEST, HISTORY & EDIT MODALS ==================== -->
  <c:if test="${isTeacherOrOwner}">
    <div id="assignment-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="assignment-modal-title">
      <div class="cw-modal-dialog cw-modal-box">
        <header class="cw-modal-header">
          <h2 id="assignment-modal-title" class="cw-modal-title">Edit Assignment</h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="assignment-modal" aria-label="Close">&times;</button>
        </header>
        <form id="assignment-form" class="cw-modal-form" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/assignment/${detail.assignmentId}/edit">
          <input type="hidden" id="assign-id" name="assignmentId" value="${detail.assignmentId}" />
          <input type="hidden" name="classroomId" value="${classroom.id}" />
          <input type="hidden" name="returnTo" value="detail" />
          <div class="cw-modal-body">
            <div class="cw-modal-two-col">
              <div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-title">Title *</label>
                  <input type="text" id="assign-title" name="title" class="cw-input" maxlength="150" required value="${fn:escapeXml(detail.title)}" />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-desc-editor">Instructions (optional)</label>
                  <input type="hidden" id="assign-desc" name="description" value="${fn:escapeXml(detail.description)}" />
                  <div class="cw-rich-box">
                    <div class="cw-rich-toolbar" role="toolbar" aria-label="Formatting options">
                      <button type="button" class="cw-rich-btn js-rich-cmd" data-cmd="bold" title="Bold"><strong>B</strong></button>
                      <button type="button" class="cw-rich-btn js-rich-cmd" data-cmd="italic" title="Italic"><em>I</em></button>
                      <button type="button" class="cw-rich-btn js-rich-cmd" data-cmd="underline" title="Underline"><u>U</u></button>
                      <button type="button" class="cw-rich-btn js-rich-cmd" data-cmd="insertUnorderedList" title="Bulleted list">&bull; List</button>
                      <button type="button" class="cw-rich-btn js-rich-cmd" data-cmd="insertOrderedList" title="Numbered list">1. List</button>
                    </div>
                    <div id="assign-desc-editor"
                         class="cw-rich-editor"
                         contenteditable="true"
                         data-placeholder="Describe expectations, deliverables, and grading rubric...">${detail.description}</div>
                  </div>
                </div>
                <div class="cw-form-group">
                  <input type="file" id="assign-files" name="files" multiple class="cw-hidden-file-input" aria-label="Upload assignment attachments" />
                  <div id="assign-attachments-preview" class="ann-attachments-preview hidden"></div>
                  <div class="ann-attach-bar">
                    <span class="ann-attach-label">Attach</span>
                    <div class="ann-attach-actions">
                      <button type="button" class="ann-attach-btn js-cw-attach-youtube" title="Add YouTube video"><svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"/></svg><span>YouTube</span></button>
                      <button type="button" class="ann-attach-btn js-cw-attach-file" title="Upload file"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg><span>Upload file</span></button>
                      <button type="button" class="ann-attach-btn js-cw-attach-link" title="Add link"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg><span>Add link</span></button>
                    </div>
                  </div>
                  <div id="assign-attachment-metadata"></div>
                  <div id="assign-existing-attachments" class="ann-attachments-preview">
                    <c:forEach var="att" items="${detail.attachments}">
                      <div class="staged-att-item existing-assignment-attachment" data-attachment-id="${att.id}">
                        <div class="staged-att-meta"><span class="staged-att-badge type-${fn:toLowerCase(att.type eq 'YOUTUBE' ? 'youtube' : (att.type eq 'FILE' ? 'file' : 'link'))}"><c:out value="${att.type eq 'YOUTUBE' ? 'YOUTUBE' : (att.type eq 'FILE' ? 'FILE' : 'LINK')}" /></span><div class="staged-att-text"><span class="staged-att-title" title="${fn:escapeXml(att.type eq 'FILE' ? att.fileName : att.title)}"><c:out value="${att.type eq 'FILE' ? att.fileName : att.title}" /></span><span class="staged-att-sub"><c:out value="${att.type eq 'FILE' ? 'Existing file' : (att.type eq 'YOUTUBE' ? 'YouTube video' : att.url)}" /></span></div></div>
                        <button type="button" class="staged-att-remove js-remove-existing-attachment" aria-label="Remove attachment">×</button>
                      </div>
                    </c:forEach>
                  </div>
                </div>
              </div>
              <div class="cw-modal-sidebar-box">
                <div class="cw-form-group">
                  <span class="cw-form-label">For</span>
                  <div class="cw-readonly-chip"><c:out value="${classroom.className}" /></div>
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
                      <c:if test="${not empty detail.classroomStudents}">
                        <hr class="cw-assign-divider" />
                        <c:forEach var="stu" items="${detail.classroomStudents}">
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
                  <input type="number" id="assign-max-score" name="maxScore" class="cw-input" value="${detail.maxScore}" step="0.5" min="0" max="100" required />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-max-attempts">Max Attempts (1–20, optional)</label>
                  <input type="number" id="assign-max-attempts" name="maxAttempts" class="cw-input" min="1" step="1" max="20" value="${detail.maxAttempts}" placeholder="Unlimited" />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-due-date">Due Date (optional · <c:out value="${detail.viewerTimezone}" />)</label>
                  <input type="date" id="assign-due-date" name="dueDateLocal" class="cw-input" value="${fn:escapeXml(detail.dueDateLocal)}" />
                </div>
                <div class="cw-form-group">
                  <label class="cw-form-label" for="assign-due-hour">Due Time (optional)</label>
                  <input type="hidden" id="assign-due-time" name="dueTimeLocal" value="${fn:escapeXml(detail.dueTimeLocal)}" />
                  <div id="assign-due-time-picker" class="cw-time-picker-row">
                    <select id="assign-due-hour" class="cw-select" aria-label="Due hour"></select>
                    <select id="assign-due-minute" class="cw-select" aria-label="Due minute"></select>
                    <select id="assign-due-period" class="cw-select" aria-label="AM or PM"></select>
                  </div>
                </div>
                <div class="cw-toggle-row">
                  <label class="cw-form-label" for="assign-allow-late" style="margin:0;">Allow late submissions</label>
                  <input type="checkbox" id="assign-allow-late" name="allowLateSubmission" value="true" <c:if test="${detail.allowLateSubmission}">checked</c:if> />
                </div>
              </div>
            </div>
          </div>
          <footer class="cw-modal-footer">
            <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="assignment-modal">Cancel</button>
            <button type="submit" id="assign-submit-btn" class="cw-btn-primary">Save Changes</button>
          </footer>
        </form>
      </div>
    </div>

    <div id="cw-youtube-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="cw-youtube-title">
      <div class="modal-box sub-modal-box"><div class="modal-header"><h2 id="cw-youtube-title" class="modal-title">Insert YouTube video</h2><button type="button" class="icon-btn js-cw-close-submodal" aria-label="Close">&times;</button></div><div class="modal-form"><div class="form-group"><label for="cw-youtube-url" class="form-label">YouTube URL</label><input type="url" id="cw-youtube-url" class="form-input" placeholder="https://www.youtube.com/watch?v=..."></div><div class="form-group"><label for="cw-youtube-name" class="form-label">Title (optional)</label><input type="text" id="cw-youtube-name" class="form-input" maxlength="200" placeholder="e.g. Lesson overview"></div><p id="cw-youtube-error" class="modal-inline-error hidden"></p><div class="modal-footer"><button type="button" class="btn-secondary js-cw-close-submodal">Cancel</button><button type="button" id="cw-youtube-add" class="btn-primary">Add video</button></div></div></div>
    </div>
    <div id="cw-link-modal" class="modal-backdrop hidden sub-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="cw-link-title">
      <div class="modal-box sub-modal-box"><div class="modal-header"><h2 id="cw-link-title" class="modal-title">Add link</h2><button type="button" class="icon-btn js-cw-close-submodal" aria-label="Close">&times;</button></div><div class="modal-form"><div class="form-group"><label for="cw-link-url" class="form-label">Link URL</label><input type="url" id="cw-link-url" class="form-input" placeholder="https://example.com/resource"></div><div class="form-group"><label for="cw-link-name" class="form-label">Display title (optional)</label><input type="text" id="cw-link-name" class="form-input" maxlength="200" placeholder="e.g. Course syllabus"></div><p id="cw-link-error" class="modal-inline-error hidden"></p><div class="modal-footer"><button type="button" class="btn-secondary js-cw-close-submodal">Cancel</button><button type="button" id="cw-link-add" class="btn-primary">Add link</button></div></div></div>
    </div>

    <div id="review-request-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="rev-modal-title">
      <div class="cw-modal-dialog cw-modal-box is-compact">
        <header class="cw-modal-header">
          <h2 id="rev-modal-title" class="cw-modal-title">Review Student Request</h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="review-request-modal" aria-label="Close">&times;</button>
        </header>
        <form class="cw-modal-form" method="post" action="${pageContext.request.contextPath}/assignment/request/review">
          <input type="hidden" id="rev-record-id" name="recordId" value="" />
          <input type="hidden" name="assignmentId" value="${detail.assignmentId}" />
          <input type="hidden" id="rev-decision" name="decision" value="APPROVE" />
          <div class="cw-modal-body">
            <p style="margin:0 0 8px; font-weight:600; color:#0f172a;" id="rev-student-name"></p>
            <p style="margin:0 0 12px;"><span class="cw-pill cw-pill-amber" id="rev-request-label"></span></p>
            <div style="background:#f8fafc; border:1px solid #e2e8f0; border-radius:12px; padding:12px; font-size:0.9rem; color:#1e293b; white-space:pre-wrap;" id="rev-request-reason"></div>
          </div>
          <footer class="cw-modal-footer">
            <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="review-request-modal">Cancel</button>
            <button type="submit" class="cw-btn-danger-outline js-review-decision-btn" data-decision="REJECT">Reject</button>
            <button type="submit" class="cw-btn-primary js-review-decision-btn" data-decision="APPROVE">Approve</button>
          </footer>
        </form>
      </div>
    </div>

    <div id="submission-history-modal" class="cw-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="hist-modal-title">
      <div class="cw-modal-dialog cw-modal-box is-compact">
        <header class="cw-modal-header">
          <h2 id="hist-modal-title" class="cw-modal-title">Submission History</h2>
          <button type="button" class="cw-modal-close js-close-modal" data-modal-id="submission-history-modal" aria-label="Close">&times;</button>
        </header>
        <div id="submission-history-body" class="cw-modal-body"></div>
        <footer class="cw-modal-footer">
          <button type="button" class="cw-btn-secondary js-close-modal" data-modal-id="submission-history-modal">Close</button>
        </footer>
      </div>
    </div>
  </c:if>

  <script>
    var CONTEXT_PATH = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/resources/js/layout.js"></script>
  <script src="${pageContext.request.contextPath}/resources/js/assignment-detail.js?v=3"></script>
</body>
</html>
