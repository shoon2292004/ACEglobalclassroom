(function () {
  "use strict";
  var page = document.querySelector(".official-report-page");
  if (!page) return;
  var defaults = { name: page.dataset.defaultSchool || "Academic Division", subtitle: "Monthly Academic Report Card", logo: "", role: "Class Teacher / Educator" };
  var school = Object.assign({}, defaults);
  try {
    var saved = localStorage.getItem(page.dataset.schoolKey || "");
    if (saved) school = Object.assign(school, JSON.parse(saved));
  } catch (ignore) { /* Local storage may be unavailable. */ }
  if (page.dataset.brandingPresent === "true") {
    school.name = page.dataset.brandingSchool || school.name;
    school.logo = page.dataset.brandingLogo || "";
    school.role = page.dataset.brandingRole || school.role;
    school.signature = page.dataset.brandingSignature || "";
  }
  var schoolName = page.querySelector(".institution-name");
  var transcriptSchool = page.querySelector(".transcript-school-name");
  var subtitle = page.querySelector(".report-school-subtitle");
  var logo = page.querySelector(".report-school-logo");
  var fallbackCrest = page.querySelector(".report-fallback-crest");
  var watermarkImage = page.querySelector(".transcript-watermark-image");
  var signature = school.signature || "";
  try { signature = signature || localStorage.getItem(page.dataset.signatureKey || "") || ""; } catch (ignore) { /* Use signature from the server. */ }

  function applySchool() {
    if (schoolName) schoolName.textContent = school.name || defaults.name;
    if (transcriptSchool) transcriptSchool.textContent = school.name || defaults.name;
    if (subtitle) subtitle.textContent = school.subtitle || defaults.subtitle;
    if (logo && fallbackCrest) {
      if (school.logo) { logo.src = school.logo; logo.style.display = "block"; fallbackCrest.style.display = "none"; }
      else { logo.removeAttribute("src"); logo.style.display = "none"; fallbackCrest.style.display = "block"; }
    }
    if (watermarkImage) {
      if (school.logo) { watermarkImage.src = school.logo; watermarkImage.style.display = "block"; }
      else { watermarkImage.removeAttribute("src"); watermarkImage.style.display = "none"; }
    }
    page.querySelectorAll(".report-educator-role").forEach(function (node) { node.textContent = school.role || defaults.role; });
  }
  function applySignature() {
    page.querySelectorAll(".report-signature-image").forEach(function (img) {
      if (signature) { img.src = signature; img.style.display = "block"; }
      else { img.removeAttribute("src"); img.style.display = "none"; }
    });
    page.querySelectorAll(".report-signature-auto").forEach(function (node) { node.style.display = signature ? "none" : "inline"; });
    page.querySelectorAll(".report-signature-block > strong").forEach(function (node) { node.textContent = school.signatoryName || page.dataset.ownerName || node.dataset.defaultName || node.textContent; });
  }
  applySchool(); applySignature();

  var schoolModal = document.getElementById("report-school-modal");
  var signatureModal = document.getElementById("report-signature-modal");
  if (!schoolModal || !signatureModal) return;
  var schoolFields = { name: schoolModal.querySelector('[data-school-field="name"]'), subtitle: schoolModal.querySelector('[data-school-field="subtitle"]'), role: schoolModal.querySelector('[data-school-field="role"]') };
  var schoolStatus = schoolModal.querySelector(".or-status");
  var signatureStatus = signatureModal.querySelector(".or-status");
  var nameField = signatureModal.querySelector("[data-signature-name]");
  var roleField = signatureModal.querySelector("[data-signature-role]");
  var canvas = signatureModal.querySelector("canvas");
  var ctx = canvas.getContext("2d");
  var drawing = false, hasDrawing = false, uploadedSignature = "";
  var lastFocus = null;

  function saveLocal() {
    try { localStorage.setItem(page.dataset.schoolKey || "", JSON.stringify(school)); } catch (ignore) { /* Continue with current page state. */ }
    try { localStorage.setItem(page.dataset.signatureKey || "", signature || ""); } catch (ignore) { /* Continue with current page state. */ }
  }
  function persist() {
    saveLocal();
    var body = {
      schoolName: school.name || "", schoolLogoData: school.logo || "", educatorTitle: school.role || "",
      signatureData: signature || "", certTemplate: page.dataset.brandingTemplate || "", certOrientation: page.dataset.brandingOrientation || "",
      certPrimaryColor: page.dataset.brandingPrimary || "", certAccentColor: page.dataset.brandingAccent || ""
    };
    fetch(page.dataset.brandingUrl, { method: "POST", credentials: "same-origin", headers: { "Content-Type": "application/json", "Accept": "application/json", "X-Requested-With": "XMLHttpRequest" }, body: JSON.stringify(body) }).catch(function () { /* Local copy remains available; do not interrupt the owner. */ });
  }
  function openModal(modal) {
    lastFocus = document.activeElement;
    modal.hidden = false;
    document.body.classList.add("or-modal-open");
    var first = modal.querySelector("input,button,canvas");
    if (first && first.focus) first.focus();
  }
  function closeModal(modal) {
    modal.hidden = true;
    if (schoolModal.hidden && signatureModal.hidden) document.body.classList.remove("or-modal-open");
    if (lastFocus && lastFocus.focus) lastFocus.focus();
  }
  page.querySelectorAll("[data-open-report-modal]").forEach(function (button) {
    button.addEventListener("click", function () {
      if (button.dataset.openReportModal === "school") {
        schoolFields.name.value = school.name || ""; schoolFields.subtitle.value = school.subtitle || ""; schoolFields.role.value = school.role || ""; schoolStatus.textContent = "";
        openModal(schoolModal);
      } else {
        nameField.value = school.signatoryName || page.querySelector(".report-signature-block > strong").textContent;
        roleField.value = school.role || defaults.role; signatureStatus.textContent = ""; uploadedSignature = ""; clearCanvas();
        openModal(signatureModal);
      }
    });
  });
  nameField.addEventListener("input", function () { school.signatoryName = nameField.value; applySignature(); });
  roleField.addEventListener("input", function () { school.role = roleField.value || defaults.role; applySchool(); });
  [schoolModal, signatureModal].forEach(function (modal) {
    modal.addEventListener("click", function (event) { if (event.target === modal) closeModal(modal); });
    modal.querySelector(".or-modal-close").addEventListener("click", function () { closeModal(modal); });
  });
  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") { if (!schoolModal.hidden) closeModal(schoolModal); else if (!signatureModal.hidden) closeModal(signatureModal); }
  });
  schoolModal.querySelector("[data-school-logo]").addEventListener("change", function (event) {
    var file = event.target.files && event.target.files[0]; if (!file) return;
    if (!file.type || file.type.indexOf("image/") !== 0) { schoolStatus.textContent = "Choose an image file for the school logo."; event.target.value = ""; return; }
    var reader = new FileReader(); reader.onload = function () { school.logo = String(reader.result || ""); applySchool(); }; reader.readAsDataURL(file);
  });
  schoolModal.querySelector("[data-remove-logo]").addEventListener("click", function () { school.logo = ""; applySchool(); schoolModal.querySelector("[data-school-logo]").value = ""; });
  Object.keys(schoolFields).forEach(function (key) {
    schoolFields[key].addEventListener("input", function () { school[key] = schoolFields[key].value; applySchool(); });
  });
  schoolModal.querySelector("[data-save-school]").addEventListener("click", function () {
    school.name = schoolFields.name.value.trim() || defaults.name; school.subtitle = schoolFields.subtitle.value.trim() || defaults.subtitle; school.role = schoolFields.role.value.trim() || defaults.role;
    applySchool(); persist(); schoolStatus.textContent = "School details saved."; closeModal(schoolModal);
  });

  function clearCanvas() { ctx.clearRect(0, 0, canvas.width, canvas.height); hasDrawing = false; }
  function point(event) { var rect = canvas.getBoundingClientRect(); return { x: (event.clientX - rect.left) * canvas.width / rect.width, y: (event.clientY - rect.top) * canvas.height / rect.height }; }
  canvas.addEventListener("pointerdown", function (event) { drawing = true; hasDrawing = true; canvas.setPointerCapture(event.pointerId); var p = point(event); ctx.beginPath(); ctx.moveTo(p.x, p.y); });
  canvas.addEventListener("pointermove", function (event) { if (!drawing) return; var p = point(event); ctx.lineWidth = 4; ctx.lineCap = "round"; ctx.lineJoin = "round"; ctx.strokeStyle = "#172554"; ctx.lineTo(p.x, p.y); ctx.stroke(); });
  ["pointerup", "pointercancel", "pointerleave"].forEach(function (name) { canvas.addEventListener(name, function () { drawing = false; }); });
  signatureModal.querySelector("[data-clear-signature]").addEventListener("click", function () { uploadedSignature = ""; signatureModal.querySelector("[data-signature-file]").value = ""; clearCanvas(); });
  signatureModal.querySelector("[data-signature-file]").addEventListener("change", function (event) {
    var file = event.target.files && event.target.files[0]; if (!file) return;
    if (!file.type || file.type.indexOf("image/") !== 0) { signatureStatus.textContent = "Choose an image file for the signature."; event.target.value = ""; return; }
    var reader = new FileReader(); reader.onload = function () { uploadedSignature = String(reader.result || ""); clearCanvas(); }; reader.readAsDataURL(file);
  });
  signatureModal.querySelector("[data-save-signature]").addEventListener("click", function () {
    school.signatoryName = nameField.value.trim(); school.role = roleField.value.trim() || defaults.role;
    if (uploadedSignature) signature = uploadedSignature;
    else if (hasDrawing) signature = canvas.toDataURL("image/png");
    applySchool(); applySignature(); persist(); signatureStatus.textContent = "Signature saved."; closeModal(signatureModal);
  });
})();
