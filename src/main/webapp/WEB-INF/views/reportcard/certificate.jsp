<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:out value="${card.studentName}" /> — <c:out value="${card.periodName}" /> Certificate of Achievement</title>
  <link rel="icon" href="data:,">
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Great+Vibes&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/theme.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/classwork.css?v=1">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/grading.css?v=1">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/certificate.css?v=11">
</head>
<body>
  <c:set var="certificatePassed" value="${not empty card and not empty card.overallLetterGrade and not fn:startsWith(card.overallLetterGrade, 'F') and (card.overallPercentageValue + 0.0) ge 50.0}" />
  <main class="certificate-page landscape-page ${certificatePassed ? 'has-certificate' : ''}"
        data-signature-key="ace-certificate-signature:${card.classroomId}:${fn:escapeXml(card.classOwnerName)}"
        data-school-key="ace-school-identity:${card.classroomId}"
        data-default-school="${fn:escapeXml(card.className)} — Academic Division"
        data-branding-url="${pageContext.request.contextPath}/classroom/reportcard/${card.classroomId}/branding"
        data-branding-can-edit="${isOwner}"
        data-branding-present="${not empty branding}"
        data-branding-school="${fn:escapeXml(branding.schoolName)}"
        data-branding-logo="${fn:escapeXml(branding.schoolLogoData)}"
        data-branding-educator-title="${fn:escapeXml(branding.educatorTitle)}"
        data-branding-signature="${fn:escapeXml(branding.signatureData)}"
        data-branding-template="${fn:escapeXml(branding.certTemplate)}"
        data-branding-orientation="landscape"
        data-branding-primary="${fn:escapeXml(branding.certPrimaryColor)}"
        data-branding-accent="${fn:escapeXml(branding.certAccentColor)}">
    <div class="certificate-actions">
      <a href="${pageContext.request.contextPath}/classroom/reportcard?id=${card.classroomId}&amp;periodId=${card.periodId}" class="cw-btn-secondary">&larr; Back to Report Cards</a>
      <div class="certificate-actions-group">
        <c:if test="${isOwner}">
          <button type="button" id="open-school-setup" class="cw-btn-secondary">School Setup</button>
          <button type="button" id="openSignatureModalBtn" class="cw-btn-secondary">Sign / Draw</button>
        </c:if>
        <c:if test="${isOwner and certificatePassed}">
          <label class="certificate-theme-label" for="certificate-template-select">Certificate Template</label>
          <select id="certificate-template-select" class="certificate-theme-select" aria-label="Certificate template">
            <option value="tpl-classic-ornate">Classic Ornate Filigree</option>
            <option value="tpl-royal-geometric">Royal Geometric Corner</option>
            <option value="tpl-academic-guilloche">Academic Guilloche Crest</option>
            <option value="tpl-royal-medallion">Royal Medallion Frame</option>
            <option value="tpl-imperial-tinted">Imperial Tinted Frame</option>
          </select>
          <div class="certificate-color-controls" aria-label="Certificate colors">
            <span class="certificate-theme-label">Colors</span>
            <button type="button" class="palette-swatch" data-palette="gold-navy" title="Gold & Navy" aria-label="Gold and Navy colors"><span style="--swatch-a:#1e3a8a;--swatch-b:#d4af37;"></span></button>
            <button type="button" class="palette-swatch" data-palette="crimson-slate" title="Crimson & Slate" aria-label="Crimson and Slate colors"><span style="--swatch-a:#dc2626;--swatch-b:#1e293b;"></span></button>
            <button type="button" class="palette-swatch" data-palette="emerald-gold" title="Emerald & Gold" aria-label="Emerald and Gold colors"><span style="--swatch-a:#065f46;--swatch-b:#d4af37;"></span></button>
            <button type="button" class="palette-swatch is-selected" data-palette="royal-gold" title="Royal Blue & Gold" aria-label="Royal Blue and Gold colors"><span style="--swatch-a:#1e3a8a;--swatch-b:#d4af37;"></span></button>
            <label class="custom-color-control" title="Custom primary color">Primary <input id="certificate-primary-color" type="color" value="#1e3a8a" aria-label="Primary color"></label>
            <label class="custom-color-control" title="Custom accent color">Accent <input id="certificate-accent-color" type="color" value="#d4af37" aria-label="Accent color"></label>
          </div>
          <button type="button" id="reset-certificate-colors" class="cw-btn-secondary">Reset Colors</button>
        </c:if>
        <button type="button" onclick="window.print()" class="cw-btn-primary">Print / Save PDF</button>
        <span class="certificate-print-hint">Enable “Background graphics” in the print dialog for accurate borders, seals, and colors.</span>
      </div>
    </div>

    <div class="certificate-document">
      <c:if test="${certificatePassed}">
        <section id="achievement-certificate" class="certificate-card achievement-card tpl-classic-ornate" aria-label="Certificate of Achievement"
                 style="--cert-primary:#1e3a8a;--cert-accent:#d4af37;">
          <div class="certificate-template-ornaments" aria-hidden="true">
            <svg class="guilloche-art" viewBox="0 0 1200 844" preserveAspectRatio="none"><defs><pattern id="cert-guilloche-pattern" width="12" height="12" patternUnits="userSpaceOnUse"><path d="M-6 6C-3 0 3 0 6 6s9 6 12 0M-6 6C-3 12 3 12 6 6s9-6 12 0M0 0l12 12M12 0 0 12" fill="none" stroke="currentColor" stroke-width=".55" opacity=".68"/></pattern></defs><path d="M0 0H1200V844H0Z M70 70H1130V774H70Z" fill="url(#cert-guilloche-pattern)" fill-rule="evenodd"/><rect x="1" y="1" width="1198" height="842" fill="none" stroke="currentColor" stroke-width="2"/><rect x="70" y="70" width="1060" height="704" fill="none" stroke="currentColor" stroke-width="2"/></svg>
            <svg class="medallion-motif medallion-top" viewBox="0 0 180 44"><path d="M82 34C61 31 51 21 42 8c17 4 29 12 40 26ZM98 34c21-3 31-13 40-26-17 4-29 12-40 26ZM86 33c-6-11-14-17-25-21M94 33c6-11 14-17 25-21"/><circle cx="90" cy="14" r="5"/></svg>
            <svg class="medallion-motif medallion-bottom" viewBox="0 0 180 44"><path d="M82 10C61 13 51 23 42 36c17-4 29-12 40-26ZM98 10c21 3 31 13 40 26-17-4-29-12-40-26ZM86 11c-6 11-14 17-25 21M94 11c6 11 14 17 25 21"/><circle cx="90" cy="30" r="5"/></svg>
          </div>
          <div class="institution-watermark" aria-hidden="true">
            <img class="institution-watermark-image" alt="">
            <svg class="institution-watermark-crest" viewBox="0 0 120 120"><path d="M31 91C10 69 16 35 44 18M89 91c21-22 15-56-13-73M29 78l18 3M23 63l18 5M23 48l17 7M29 34l15 9M41 23l10 10M91 78l-18 3M97 63l-18 5M97 48l-17 7M91 34l-15 9M79 23 69 33"/><path d="M37 76c11-4 18-2 23 4 5-6 12-8 23-4v21c-11-4-18-2-23 4-5-6-12-8-23-4zM60 80v21"/></svg>
          </div>
          <header class="institution-header">
            <svg class="universal-academic-crest" viewBox="0 0 120 120" role="img" aria-label="Academic crest"><path d="M31 91C10 69 16 35 44 18M89 91c21-22 15-56-13-73M29 78l18 3M23 63l18 5M23 48l17 7M29 34l15 9M41 23l10 10M91 78l-18 3M97 63l-18 5M97 48l-17 7M91 34l-15 9M79 23 69 33"/><path d="M37 76c11-4 18-2 23 4 5-6 12-8 23-4v21c-11-4-18-2-23 4-5-6-12-8-23-4zM60 80v21"/></svg>
            <img class="institution-logo" alt="School crest or logo">
            <div class="institution-heading"><strong class="institution-name"><c:out value="${card.className}" /> — Academic Division</strong><span>Academic Institution</span></div>
          </header>
          <c:if test="${card.published}"><span class="certificate-status">OFFICIAL CERTIFICATE</span></c:if>

          <div class="certificate-main">
            <p class="certificate-eyebrow">Achievement &amp; Recognition</p>
            <h1 class="certificate-title">Certificate of Achievement</h1>
            <p class="certificate-presented">This is proudly presented to</p>
            <h2 class="certificate-student-name"><c:out value="${card.studentName}" /></h2>
            <p class="certificate-copy">
              for successfully completing <strong><c:out value="${card.className}" /></strong>
              during <strong><c:out value="${card.periodName}" /></strong>
              with a Final Grade of <strong><c:out value="${card.overallLetterGrade}" /></strong>
              (<strong><c:out value="${card.overallPercentageDisplay}" /></strong>).
              <c:if test="${not empty card.classSection}">Class section: <c:out value="${card.classSection}" />.</c:if>
            </p>
          </div>

          <footer class="certificate-footer">
            <div class="certificate-signature-block certificate-signature-primary">
              <div class="certificate-signature-display">
                <span class="certificate-signature-auto"><c:out value="${card.classOwnerName}" /></span>
                <img class="certificate-signature-image" alt="Instructor signature">
              </div>
              <div class="certificate-signature-caption"><strong><c:out value="${card.classOwnerName}" /></strong><br><span class="educator-role">Class Teacher / Educator</span></div>
            </div>
            <div class="certificate-seal" aria-label="ACE Global Classroom Official Verified">
              <svg viewBox="0 0 100 100" role="img" aria-hidden="true">
                <defs><path id="certificate-seal-circle" d="M 50,50 m -37,0 a 37,37 0 1,1 74,0 a 37,37 0 1,1 -74,0" /></defs>
                <circle class="seal-center" cx="50" cy="50" r="31" />
                <circle class="seal-center" cx="50" cy="50" r="25" />
                <text><textPath href="#certificate-seal-circle" startOffset="0%">ACE GLOBAL CLASSROOM · OFFICIAL VERIFIED · </textPath></text>
                <path d="m42 50 6 6 12-14" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" />
              </svg>
            </div>
            <div class="certificate-meta">
              <div><strong>Date Issued</strong><br><c:choose><c:when test="${not empty card.publishedAtFormatted}"><c:out value="${card.publishedAtFormatted}" /></c:when><c:otherwise>Draft Preview</c:otherwise></c:choose></div>
              <div style="margin-top:8px;"><strong>Certificate ID</strong><br><span id="certificate-id" data-classroom-id="${card.classroomId}" data-report-card-id="${card.id}"></span></div>
            </div>
          </footer>
          <div class="official-verification-tag"><span>Official Academic Record · ACE Global Classroom</span><span class="certificate-brand-mark">ACE</span></div>
        </section>
      </c:if>


    </div>
  </main>

  <c:if test="${isOwner}">
    <div id="signature-modal" class="signature-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="signature-modal-title">
      <section class="signature-modal">
        <header class="signature-modal-head"><h2 id="signature-modal-title" class="signature-modal-title">Instructor Signature</h2><button type="button" id="close-signature-modal" class="signature-close" aria-label="Close signature dialog">&times;</button></header>
        <div class="signature-tabs" role="tablist"><button type="button" class="signature-tab is-active" data-panel="signature-draw-panel" role="tab">Draw with Pen</button><button type="button" class="signature-tab" data-panel="signature-upload-panel" role="tab">Upload Signature Image</button></div>
        <div id="signature-draw-panel" class="signature-panel is-active" role="tabpanel">
          <div class="signature-canvas-wrap"><canvas id="signature-canvas" class="signature-canvas" aria-label="Draw your instructor signature"></canvas></div>
          <div class="signature-tools"><label for="signature-ink-color">Ink color</label><select id="signature-ink-color" class="signature-ink-select"><option value="#f3e5ab">Gold</option><option value="#0f172a">Ink Black</option></select><button type="button" id="clear-signature-canvas" class="cw-btn-secondary">Clear</button></div>
        </div>
        <div id="signature-upload-panel" class="signature-panel" role="tabpanel"><label for="signature-upload">Choose a transparent or scanned signature image</label><input type="file" id="signature-upload" class="signature-upload-input" accept="image/*"></div>
        <footer class="signature-modal-actions"><button type="button" class="cw-btn-secondary reset-signature">Reset to Auto</button><button type="button" id="apply-signature" class="cw-btn-primary">Apply Signature</button></footer>
      </section>
    </div>
  </c:if>

  <c:if test="${isOwner}">
  <div id="school-setup-modal" class="signature-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="school-setup-title">
    <section class="signature-modal school-setup-modal">
      <header class="signature-modal-head"><h2 id="school-setup-title" class="signature-modal-title">School Setup</h2><button type="button" id="close-school-setup" class="signature-close" aria-label="Close school setup">&times;</button></header>
      <div class="school-setup-fields">
        <label for="school-name-input">School / Institution Name</label>
        <input id="school-name-input" class="school-setup-input" type="text" maxlength="120">
        <label for="school-logo-input">School Crest / Logo</label>
        <div class="school-logo-controls"><input id="school-logo-input" class="signature-upload-input" type="file" accept="image/*"><button type="button" id="reset-school-logo" class="cw-btn-secondary">Reset Logo</button></div>
        <label for="educator-role-input">Educator Role Title</label>
        <input id="educator-role-input" class="school-setup-input" type="text" maxlength="80" value="Class Teacher / Educator">
      </div>
      <footer class="signature-modal-actions"><button type="button" id="reset-school-setup" class="cw-btn-secondary">Reset to Class Name</button><button type="button" id="save-school-setup" class="cw-btn-primary">Save School Identity</button></footer>
    </section>
  </div>
  </c:if>
  <script src="${pageContext.request.contextPath}/resources/js/certificate.js?v=7"></script>
</body>
</html>
