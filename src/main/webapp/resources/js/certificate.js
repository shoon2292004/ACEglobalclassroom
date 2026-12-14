(function () {
  "use strict";

  var page = document.querySelector(".certificate-page");
  if (!page) return;

  var schoolKey = page.dataset.schoolKey || "ace-school-identity";
  var defaultSchoolName = page.dataset.defaultSchool || "Academic Division";
  var schoolModal = document.getElementById("school-setup-modal");
  var schoolNameInput = document.getElementById("school-name-input");
  var schoolLogoInput = document.getElementById("school-logo-input");
  var educatorRoleInput = document.getElementById("educator-role-input");
  var hasServerBranding = page.dataset.brandingPresent === "true";
  var savedServerSignature = page.dataset.brandingSignature || "";
  var signatureData = "";
  var schoolIdentity = { name: defaultSchoolName, logo: "", role: "Class Teacher / Educator" };

  function renderSchoolIdentity() {
    document.querySelectorAll(".institution-name").forEach(function (node) { node.textContent = schoolIdentity.name; });
    document.querySelectorAll(".educator-role").forEach(function (node) { node.textContent = schoolIdentity.role; });
    document.querySelectorAll(".institution-header").forEach(function (header) {
      var crest = header.querySelector(".universal-academic-crest");
      var logo = header.querySelector(".institution-logo");
      if (!logo || !crest) return;
      if (schoolIdentity.logo) { logo.src = schoolIdentity.logo; logo.style.display = "block"; crest.style.display = "none"; }
      else { logo.removeAttribute("src"); logo.style.display = "none"; crest.style.display = "block"; }
    });
    document.querySelectorAll(".institution-watermark").forEach(function (watermark) {
      var crest = watermark.querySelector(".institution-watermark-crest");
      var logo = watermark.querySelector(".institution-watermark-image");
      if (!logo || !crest) return;
      if (schoolIdentity.logo) { logo.src = schoolIdentity.logo; logo.style.display = "block"; crest.style.display = "none"; }
      else { logo.removeAttribute("src"); logo.style.display = "none"; crest.style.display = "block"; }
    });
    if (schoolNameInput) schoolNameInput.value = schoolIdentity.name;
    if (educatorRoleInput) educatorRoleInput.value = schoolIdentity.role;
  }
  try {
    var savedSchool = localStorage.getItem(schoolKey);
    if (savedSchool) {
      var parsedSchool = JSON.parse(savedSchool);
      if (parsedSchool && typeof parsedSchool === "object") {
        schoolIdentity.name = typeof parsedSchool.name === "string" && parsedSchool.name.trim() ? parsedSchool.name.trim() : defaultSchoolName;
        schoolIdentity.logo = typeof parsedSchool.logo === "string" ? parsedSchool.logo : "";
        schoolIdentity.role = typeof parsedSchool.role === "string" && parsedSchool.role.trim() ? parsedSchool.role.trim() : "Class Teacher / Educator";
      }
    }
  } catch (ignore) { /* Use class-based school defaults if storage is unavailable. */ }
  if (hasServerBranding) {
    schoolIdentity.name = page.dataset.brandingSchool || defaultSchoolName;
    schoolIdentity.logo = page.dataset.brandingLogo || "";
    schoolIdentity.role = page.dataset.brandingEducatorTitle || "Class Teacher / Educator";
  }
  renderSchoolIdentity();

  var openSchoolSetup = document.getElementById("open-school-setup");
  var closeSchoolSetup = document.getElementById("close-school-setup");
  if (openSchoolSetup && schoolModal) openSchoolSetup.addEventListener("click", function () { schoolModal.classList.add("is-open"); });
  if (closeSchoolSetup && schoolModal) closeSchoolSetup.addEventListener("click", function () { schoolModal.classList.remove("is-open"); });
  if (schoolModal) schoolModal.addEventListener("click", function (event) { if (event.target === schoolModal) schoolModal.classList.remove("is-open"); });
  var saveSchoolSetup = document.getElementById("save-school-setup");
  if (saveSchoolSetup) saveSchoolSetup.addEventListener("click", function () {
    schoolIdentity.name = schoolNameInput && schoolNameInput.value.trim() ? schoolNameInput.value.trim() : defaultSchoolName;
    schoolIdentity.role = educatorRoleInput && educatorRoleInput.value.trim() ? educatorRoleInput.value.trim() : "Class Teacher / Educator";
    try { localStorage.setItem(schoolKey, JSON.stringify(schoolIdentity)); }
    catch (ignore) { window.alert("Your browser could not save these school settings."); }
    renderSchoolIdentity();
    if (schoolModal) schoolModal.classList.remove("is-open");
    persistBranding();
  });
  if (schoolLogoInput) schoolLogoInput.addEventListener("change", function () {
    var file = schoolLogoInput.files && schoolLogoInput.files[0];
    if (!file) return;
    if (!file.type || file.type.indexOf("image/") !== 0) { window.alert("Choose an image file for the school crest or logo."); schoolLogoInput.value = ""; return; }
    var reader = new FileReader();
    reader.onload = function () { schoolIdentity.logo = reader.result; renderSchoolIdentity(); };
    reader.readAsDataURL(file);
  });
  var resetSchoolLogo = document.getElementById("reset-school-logo");
  if (resetSchoolLogo) resetSchoolLogo.addEventListener("click", function () { schoolIdentity.logo = ""; if (schoolLogoInput) schoolLogoInput.value = ""; renderSchoolIdentity(); persistBranding(); });
  var resetSchoolSetup = document.getElementById("reset-school-setup");
  if (resetSchoolSetup) resetSchoolSetup.addEventListener("click", function () {
    schoolIdentity = { name: defaultSchoolName, logo: "", role: "Class Teacher / Educator" };
    if (schoolLogoInput) schoolLogoInput.value = "";
    try { localStorage.removeItem(schoolKey); } catch (ignore) { /* local storage unavailable */ }
    renderSchoolIdentity();
    persistBranding();
  });

  var certificate = document.getElementById("achievement-certificate");
  var certificateId = document.getElementById("certificate-id");
  if (certificateId) {
    certificateId.textContent = "ACE-" + new Date().getFullYear() + "-CLS" + certificateId.dataset.classroomId + "-RC" + certificateId.dataset.reportCardId;
  }
  var templateSelect = document.getElementById("certificate-template-select");
  var primaryPicker = document.getElementById("certificate-primary-color");
  var accentPicker = document.getElementById("certificate-accent-color");
  var resetColors = document.getElementById("reset-certificate-colors");
  var templateClasses = ["tpl-classic-ornate", "tpl-royal-geometric", "tpl-academic-guilloche", "tpl-royal-medallion", "tpl-imperial-tinted"];
  var templateAliases = {
    "tpl-royal-wave": "tpl-royal-geometric",
    "tpl-executive-frame": "tpl-royal-geometric",
    "tpl-classic-crest": "tpl-academic-guilloche",
    "tpl-academic-sash": "tpl-royal-medallion",
    "tpl-geometric-accent": "tpl-royal-geometric",
    "tpl-modern-architectural": "tpl-royal-geometric",
    "tpl-academic-crest": "tpl-academic-guilloche"
  };
  var palettes = {
    "gold-navy": { primary: "#1e3a8a", accent: "#d4af37" },
    "crimson-slate": { primary: "#b91c1c", accent: "#475569" },
    "emerald-gold": { primary: "#065f46", accent: "#d4af37" },
    "royal-gold": { primary: "#1e3a8a", accent: "#d4af37" }
  };
  var designKey = page.dataset.designKey || ("ace-certificate-design:" + (certificateId ? certificateId.dataset.classroomId : "default"));
  var design = { template: "tpl-classic-ornate", palette: "royal-gold", primary: "#1e3a8a", accent: "#d4af37" };
  try {
    var savedDesign = localStorage.getItem(designKey);
    if (savedDesign) {
      var parsedDesign = JSON.parse(savedDesign);
      if (parsedDesign && typeof parsedDesign === "object") {
        if (templateClasses.indexOf(parsedDesign.template) !== -1) design.template = parsedDesign.template;
        else if (templateAliases[parsedDesign.template]) design.template = templateAliases[parsedDesign.template];
        if (palettes[parsedDesign.palette]) design.palette = parsedDesign.palette;
        if (/^#[0-9a-f]{6}$/i.test(parsedDesign.primary || "")) design.primary = parsedDesign.primary;
        if (/^#[0-9a-f]{6}$/i.test(parsedDesign.accent || "")) design.accent = parsedDesign.accent;
      }
    }
  } catch (ignore) { /* Keep the default certificate design. */ }
  if (hasServerBranding) {
    if (templateClasses.indexOf(page.dataset.brandingTemplate) !== -1) design.template = page.dataset.brandingTemplate;
    else if (templateAliases[page.dataset.brandingTemplate]) design.template = templateAliases[page.dataset.brandingTemplate];
    if (/^#[0-9a-f]{6}$/i.test(page.dataset.brandingPrimary || "")) design.primary = page.dataset.brandingPrimary;
    if (/^#[0-9a-f]{6}$/i.test(page.dataset.brandingAccent || "")) design.accent = page.dataset.brandingAccent;
  }
  var brandingSaveTimer = null;
  var brandingSaveQueue = Promise.resolve();
  function persistBranding() {
    if (page.dataset.brandingCanEdit !== "true" || !page.dataset.brandingUrl) return;
    var payload = { schoolName: schoolIdentity.name, schoolLogoData: schoolIdentity.logo,
      educatorTitle: schoolIdentity.role, signatureData: signatureData,
      certTemplate: design.template, certOrientation: "landscape",
      certPrimaryColor: design.primary, certAccentColor: design.accent };
    brandingSaveQueue = brandingSaveQueue.then(function () {
      return fetch(page.dataset.brandingUrl, { method: "POST", credentials: "same-origin",
        headers: { "Content-Type": "application/json", "Accept": "text/plain" }, body: JSON.stringify(payload) })
        .then(function (response) { if (!response.ok) throw new Error("Could not save certificate settings."); });
    }).catch(function () { /* Keep local settings active when classroom sync is unavailable. */ });
  }
  function persistBrandingSoon() { window.clearTimeout(brandingSaveTimer); brandingSaveTimer = window.setTimeout(persistBranding, 300); }
  function updateDesign(persist) {
    if (certificate) templateClasses.forEach(function (name) { certificate.classList.toggle(name, name === design.template); });
    if (certificate) {
      certificate.style.setProperty("--cert-primary", design.primary);
      certificate.style.setProperty("--cert-accent", design.accent);
    }
    if (templateSelect) templateSelect.value = design.template;
    if (primaryPicker) primaryPicker.value = design.primary;
    if (accentPicker) accentPicker.value = design.accent;
    document.querySelectorAll(".palette-swatch").forEach(function (button) {
      button.classList.toggle("is-selected", button.dataset.palette === design.palette);
    });
    if (persist) {
      try { localStorage.setItem(designKey, JSON.stringify(design)); } catch (ignore) { /* Current page remains customized. */ }
      persistBrandingSoon();
    }
  }
  updateDesign(false);
  if (templateSelect) templateSelect.addEventListener("change", function () {
    if (templateClasses.indexOf(templateSelect.value) < 0) return;
    design.template = templateSelect.value;
    updateDesign(true);
  });
  document.querySelectorAll(".palette-swatch").forEach(function (button) {
    button.addEventListener("click", function () {
      var palette = palettes[button.dataset.palette];
      if (!palette) return;
      design.palette = button.dataset.palette;
      design.primary = palette.primary;
      design.accent = palette.accent;
      updateDesign(true);
    });
  });
  if (primaryPicker) primaryPicker.addEventListener("input", function () { design.primary = primaryPicker.value; design.palette = "custom"; updateDesign(true); });
  if (accentPicker) accentPicker.addEventListener("input", function () { design.accent = accentPicker.value; design.palette = "custom"; updateDesign(true); });
  if (resetColors) resetColors.addEventListener("click", function () {
    design = { template: "tpl-classic-ornate", palette: "royal-gold", primary: "#1e3a8a", accent: "#d4af37" };
    updateDesign(true);
  });

  var signatureKey = page.dataset.signatureKey || "ace-certificate-signature";
  function applySavedSignature(dataUrl) {
    document.querySelectorAll(".certificate-signature-image").forEach(function (image) {
      if (dataUrl) { image.src = dataUrl; image.style.display = "block"; }
      else { image.removeAttribute("src"); image.style.display = "none"; }
    });
    document.querySelectorAll(".certificate-signature-auto").forEach(function (name) { name.style.display = dataUrl ? "none" : "inline"; });
  }
  try { signatureData = hasServerBranding ? savedServerSignature : (localStorage.getItem(signatureKey) || ""); }
  catch (ignore) { signatureData = savedServerSignature; }
  applySavedSignature(signatureData);

  var modal = document.getElementById("signature-modal");
  var canvas = document.getElementById("signature-canvas");
  var ctx = canvas ? canvas.getContext("2d") : null;
  var drawing = false;
  var inkSelect = document.getElementById("signature-ink-color");
  var uploadedSignature = null;

  function resizeCanvas() {
    if (!canvas || !ctx) return;
    var rect = canvas.getBoundingClientRect();
    if (!rect.width || !rect.height) return;
    var ratio = Math.max(window.devicePixelRatio || 1, 1);
    var oldImage = canvas.width && canvas.height ? canvas.toDataURL("image/png") : null;
    canvas.width = Math.round(rect.width * ratio);
    canvas.height = Math.round(rect.height * ratio);
    ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
    ctx.lineCap = "round";
    ctx.lineJoin = "round";
    ctx.lineWidth = 2.4;
    ctx.strokeStyle = inkSelect ? inkSelect.value : "#f3e5ab";
    if (oldImage) {
      var image = new Image();
      image.onload = function () { ctx.drawImage(image, 0, 0, rect.width, rect.height); };
      image.src = oldImage;
    }
  }
  function pointerPosition(event) {
    var rect = canvas.getBoundingClientRect();
    return { x: event.clientX - rect.left, y: event.clientY - rect.top };
  }
  if (canvas && ctx) {
    resizeCanvas();
    window.addEventListener("resize", resizeCanvas);
    canvas.addEventListener("pointerdown", function (event) {
      event.preventDefault();
      canvas.setPointerCapture(event.pointerId);
      var point = pointerPosition(event);
      ctx.beginPath(); ctx.moveTo(point.x, point.y); drawing = true;
    });
    canvas.addEventListener("pointermove", function (event) {
      if (!drawing) return;
      event.preventDefault();
      var point = pointerPosition(event);
      ctx.lineTo(point.x, point.y); ctx.stroke();
    });
    ["pointerup", "pointercancel", "lostpointercapture"].forEach(function (name) {
      canvas.addEventListener(name, function () { drawing = false; ctx.closePath(); });
    });
  }

  var openButton = document.getElementById("openSignatureModalBtn");
  var closeButton = document.getElementById("close-signature-modal");
  if (openButton && modal) openButton.addEventListener("click", function () { modal.classList.add("is-open"); resizeCanvas(); });
  if (closeButton && modal) closeButton.addEventListener("click", function () { modal.classList.remove("is-open"); });
  if (modal) {
    modal.addEventListener("click", function (event) { if (event.target === modal) modal.classList.remove("is-open"); });
  }
  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") {
      if (modal) modal.classList.remove("is-open");
      if (schoolModal) schoolModal.classList.remove("is-open");
    }
  });

  document.querySelectorAll(".signature-tab").forEach(function (tab) {
    tab.addEventListener("click", function () {
      document.querySelectorAll(".signature-tab").forEach(function (item) { item.classList.toggle("is-active", item === tab); });
      document.querySelectorAll(".signature-panel").forEach(function (panel) { panel.classList.toggle("is-active", panel.id === tab.dataset.panel); });
    });
  });

  var clearButton = document.getElementById("clear-signature-canvas");
  if (clearButton && canvas && ctx) clearButton.addEventListener("click", function () { ctx.clearRect(0, 0, canvas.width, canvas.height); });
  if (inkSelect && canvas && ctx) inkSelect.addEventListener("change", function () { ctx.strokeStyle = inkSelect.value; });

  var uploadInput = document.getElementById("signature-upload");
  if (uploadInput) uploadInput.addEventListener("change", function () {
    var file = uploadInput.files && uploadInput.files[0];
    if (!file) return;
    if (!file.type || file.type.indexOf("image/") !== 0) { window.alert("Choose a signature image file."); uploadInput.value = ""; return; }
    var reader = new FileReader();
    reader.onload = function () { uploadedSignature = reader.result; };
    reader.readAsDataURL(file);
  });

  var applyButton = document.getElementById("apply-signature");
  if (applyButton) applyButton.addEventListener("click", function () {
    var activePanel = document.querySelector(".signature-panel.is-active");
    var dataUrl = activePanel && activePanel.id === "signature-upload-panel"
      ? uploadedSignature
      : (canvas ? canvas.toDataURL("image/png") : null);
    if (!dataUrl || (activePanel && activePanel.id === "signature-draw-panel" && !canvasHasInk())) {
      window.alert("Draw or upload a signature before applying it.");
      return;
    }
    signatureData = dataUrl;
    try { localStorage.setItem(signatureKey, dataUrl); }
    catch (ignore) { window.alert("Your browser could not save the signature. It will be used for this page only."); }
    applySavedSignature(dataUrl);
    if (modal) modal.classList.remove("is-open");
    persistBranding();
  });

  function canvasHasInk() {
    if (!canvas || !ctx) return false;
    var pixels = ctx.getImageData(0, 0, canvas.width, canvas.height).data;
    for (var i = 3; i < pixels.length; i += 4) if (pixels[i] !== 0) return true;
    return false;
  }

  document.querySelectorAll(".reset-signature").forEach(function (button) {
    button.addEventListener("click", function () {
      try { localStorage.removeItem(signatureKey); } catch (ignore) { /* local storage unavailable */ }
      signatureData = "";
      applySavedSignature(null);
      if (modal) modal.classList.remove("is-open");
      persistBranding();
    });
  });
})();
