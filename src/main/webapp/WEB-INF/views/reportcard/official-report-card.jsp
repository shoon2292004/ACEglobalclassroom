<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${card.studentName}"/> — Official Monthly Report Card</title>
  <link rel="icon" href="data:,">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/certificate.css?v=4">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/official-report-card.css?v=1">
</head>
<body class="official-report-body">
  <main class="official-report-page"
        data-school-key="ace-school-identity:${card.classroomId}"
        data-signature-key="ace-certificate-signature:${card.classroomId}:${fn:escapeXml(card.classOwnerName)}"
        data-default-school="${fn:escapeXml(card.className)} — Academic Division"
        data-branding-present="${not empty branding}"
        data-branding-school="${fn:escapeXml(branding.schoolName)}"
        data-branding-logo="${fn:escapeXml(branding.schoolLogoData)}"
        data-branding-role="${fn:escapeXml(branding.educatorTitle)}"
        data-branding-signature="${fn:escapeXml(branding.signatureData)}"
        data-branding-template="${fn:escapeXml(branding.certTemplate)}"
        data-branding-orientation="${fn:escapeXml(branding.certOrientation)}"
        data-branding-primary="${fn:escapeXml(branding.certPrimaryColor)}"
        data-branding-accent="${fn:escapeXml(branding.certAccentColor)}"
        data-owner-name="${fn:escapeXml(card.classOwnerName)}"
        data-branding-url="${pageContext.request.contextPath}/classroom/reportcard/${card.classroomId}/branding">
    <nav class="report-toolbar"><a href="${pageContext.request.contextPath}/classroom/reportcard?id=${card.classroomId}&amp;periodId=${card.periodId}">← Back to Report Cards</a><div class="report-toolbar-actions"><c:if test="${isOwner}"><button type="button" data-open-report-modal="school">School Setup</button><button type="button" data-open-report-modal="signature">Sign / Draw</button></c:if><button type="button" onclick="window.print()">Print / Save PDF</button></div></nav>
    <article class="official-report-sheet" aria-label="Official Monthly Academic Report Card">
      <div class="transcript-watermark" aria-hidden="true"><img class="transcript-watermark-image" alt=""><span>ACE</span></div>
      <header class="official-report-header">
        <div class="report-school-crest"><svg class="report-fallback-crest" viewBox="0 0 100 100" aria-hidden="true"><path d="M50 6 82 18v25c0 23-14 39-32 51C32 82 18 66 18 43V18z"/><path d="m32 48 12 12 25-27"/></svg><img class="report-school-logo" alt="School crest or logo"></div>
        <div class="report-school-name"><div class="report-school-kicker">OFFICIAL ACADEMIC TRANSCRIPT</div><h1 class="institution-name"><c:out value="${card.className}"/> — Academic Division</h1><p class="report-school-subtitle">Monthly Academic Report Card</p></div>
        <div class="report-id"><span>TRANSCRIPT ID</span><strong>TR-${card.classroomId}-${card.id}</strong><c:choose><c:when test="${card.published}"><em>OFFICIAL</em></c:when><c:otherwise><em class="draft-mark">DRAFT PREVIEW</em></c:otherwise></c:choose></div>
      </header>
      <section class="report-metadata">
        <div><label>Student</label><strong><c:out value="${card.studentName}"/></strong><small><c:out value="${card.studentEmail}"/></small></div>
        <div><label>School / Institution</label><strong class="transcript-school-name"><c:out value="${card.className}"/> — Academic Division</strong><small>Official Learning Record</small></div>
        <div><label>Course / Class · Academic Period</label><strong><c:out value="${card.className}"/><c:if test="${not empty card.classSection}"> · <c:out value="${card.classSection}"/></c:if></strong><small><c:out value="${card.periodName}"/> · <c:out value="${card.periodDateRange}"/></small></div>
      </section>
      <section class="report-grade-summary" aria-label="Overall results">
        <div><span>POINTS EARNED</span><strong><c:out value="${card.totalPointsEarnedDisplay}"/></strong></div>
        <div><span>POSSIBLE POINTS</span><strong><c:out value="${card.totalPointsPossibleDisplay}"/></strong></div>
        <div><span>OVERALL PERCENTAGE</span><strong><c:out value="${card.overallPercentageDisplay}"/></strong></div>
        <div class="report-final-grade"><span>FINAL GRADE</span><strong><c:out value="${card.overallLetterGrade}"/></strong></div>
      </section>
      <c:set var="completedAssessments" value="0"/><c:forEach var="item" items="${card.items}"><c:if test="${item.status ne 'NOT_SUBMITTED' and item.status ne 'EXCUSED'}"><c:set var="completedAssessments" value="${completedAssessments + 1}"/></c:if></c:forEach>
      <section class="report-performance"><h2>Course Performance Summary</h2><div class="performance-grid">
        <div><span>Total Assessments</span><strong><c:out value="${fn:length(card.items)}"/></strong></div>
        <div><span>Completed</span><strong><c:out value="${completedAssessments}"/> / <c:out value="${fn:length(card.items)}"/></strong></div>
        <div><span>Overall Percentage</span><strong><c:out value="${card.overallPercentageDisplay}"/></strong></div>
        <div><span>Standing</span><strong><c:out value="${card.overallLetterGrade}"/></strong></div>
      </div><p class="performance-points">Points earned: <strong><c:out value="${card.totalPointsEarnedDisplay}"/></strong> of <strong><c:out value="${card.totalPointsPossibleDisplay}"/></strong> possible</p></section>
      <section class="report-remarks"><h2>Teacher’s Remarks</h2><p><c:choose><c:when test="${not empty card.teacherComment}"><c:out value="${card.teacherComment}"/></c:when><c:otherwise>No additional remarks.</c:otherwise></c:choose></p></section>
      <section class="report-grading-scale"><strong>Grading Scale</strong><span>A: 90–100% · B: 80–89% · C: 70–79% · D: 60–69% · F: &lt;60%</span></section>
      <footer class="report-signatures">
        <div class="report-signature-block"><div class="report-signature-mark"><span class="report-signature-auto"><c:out value="${card.classOwnerName}"/></span><img class="report-signature-image" alt="Class Owner signature"></div><strong><c:out value="${card.classOwnerName}"/></strong><small class="report-educator-role">Class Teacher / Educator</small></div>
        <div class="report-seal"><span>ACE</span><small>OFFICIAL SEAL</small></div>
        <div class="report-issued"><span>Date Issued</span><strong><c:choose><c:when test="${not empty card.publishedAtFormatted}"><c:out value="${card.publishedAtFormatted}"/></c:when><c:otherwise>Draft Preview</c:otherwise></c:choose></strong><small>Transcript ID · TR-${card.classroomId}-${card.id}</small></div>
      </footer>
      <div class="report-page-footer"><span>ACE Global Classroom · Official Monthly Report Card</span><span>Classroom <c:out value="${card.classroomId}"/></span></div>
    </article>
    <c:if test="${isOwner}">
      <div class="or-modal-backdrop" id="report-school-modal" hidden>
        <section class="or-modal" role="dialog" aria-modal="true" aria-labelledby="report-school-title">
          <header><h2 id="report-school-title">School Setup</h2><button type="button" class="or-modal-close" aria-label="Close">×</button></header>
          <label>School name<input type="text" data-school-field="name" maxlength="255"></label>
          <label>Subtitle<input type="text" data-school-field="subtitle" maxlength="150" placeholder="Monthly Academic Report Card"></label>
          <label>Educator title<input type="text" data-school-field="role" maxlength="150" placeholder="Class Teacher / Educator"></label>
          <label>School crest / logo<input type="file" data-school-logo accept="image/*"></label>
          <div class="or-modal-actions"><button type="button" class="or-secondary" data-remove-logo>Remove logo</button><button type="button" class="or-primary" data-save-school>Save School Setup</button></div>
          <p class="or-status" aria-live="polite"></p>
        </section>
      </div>
      <div class="or-modal-backdrop" id="report-signature-modal" hidden>
        <section class="or-modal" role="dialog" aria-modal="true" aria-labelledby="report-signature-title">
          <header><h2 id="report-signature-title">Instructor Signature</h2><button type="button" class="or-modal-close" aria-label="Close">×</button></header>
          <label>Signatory name<input type="text" data-signature-name maxlength="120"></label>
          <label>Title<input type="text" data-signature-role maxlength="150"></label>
          <div class="or-signature-tabs"><button type="button" data-signature-mode="draw" class="active">Draw</button><label class="or-upload-signature">Upload image<input type="file" data-signature-file accept="image/*"></label></div>
          <canvas class="or-signature-canvas" width="900" height="240" aria-label="Draw signature"></canvas>
          <div class="or-modal-actions"><button type="button" class="or-secondary" data-clear-signature>Clear drawing</button><button type="button" class="or-primary" data-save-signature>Save Signature</button></div>
          <p class="or-status" aria-live="polite"></p>
        </section>
      </div>
    </c:if>
  </main>
  <script src="${pageContext.request.contextPath}/resources/js/official-report-card.js?v=3"></script>
</body></html>
