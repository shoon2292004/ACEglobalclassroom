(function () {
  "use strict";

  var mainEl = document.querySelector(".classwork-container");
  if (!mainEl) return;

  var flashSuccess = mainEl.dataset.flashSuccess;
  var flashError = mainEl.dataset.flashError;
  if (flashSuccess && typeof window.aceToast === "function") {
    window.aceToast(flashSuccess, "success");
  }
  if (flashError && typeof window.aceToast === "function") {
    window.aceToast(flashError, "error");
  }

  function clearStaleAlertBanners() {
    document.querySelectorAll(".alert-banner").forEach(function (el) {
      el.remove();
    });
  }

  var resetMaterialUploads = null;

  function openModal(id) {
    clearStaleAlertBanners();
    var el = document.getElementById(id);
    if (el) el.classList.add("is-open");
  }

  function closeModal(id) {
    clearStaleAlertBanners();
    var el = document.getElementById(id);
    if (el) el.classList.remove("is-open");
    if ((id === "material-modal" || id === "assignment-modal") && typeof resetMaterialUploads === "function") {
      resetMaterialUploads();
    }
  }

  document.querySelectorAll(".js-close-modal").forEach(function (btn) {
    btn.addEventListener("click", function () {
      closeModal(btn.dataset.modalId);
    });
  });

  document.querySelectorAll(".cw-modal-backdrop").forEach(function (backdrop) {
    backdrop.addEventListener("click", function (e) {
      if (e.target === backdrop && backdrop.id === "student-work-modal") {
        backdrop.classList.remove("is-open");
      }
    });
  });

  // + Create dropdown
  var createToggle = document.getElementById("cw-create-toggle");
  var createMenu = document.getElementById("cw-create-menu");
  if (createToggle && createMenu) {
    createToggle.addEventListener("click", function (e) {
      e.stopPropagation();
      closeAllKebabs();
      var open = createMenu.classList.toggle("is-open");
      createToggle.setAttribute("aria-expanded", open ? "true" : "false");
    });
  }

  // 3-dot Kebab Menus
  function closeAllKebabs() {
    document.querySelectorAll(".cw-kebab-menu.is-open").forEach(function (m) {
      m.classList.remove("is-open");
    });
    document.querySelectorAll(".js-kebab-toggle").forEach(function (b) {
      b.setAttribute("aria-expanded", "false");
    });
  }

  document.querySelectorAll(".js-kebab-toggle").forEach(function (btn) {
    btn.addEventListener("click", function (e) {
      e.stopPropagation();
      if (createMenu) {
        createMenu.classList.remove("is-open");
        if (createToggle) createToggle.setAttribute("aria-expanded", "false");
      }
      var menu = btn.parentElement.querySelector(".cw-kebab-menu");
      var wasOpen = menu && menu.classList.contains("is-open");
      closeAllKebabs();
      if (menu && !wasOpen) {
        menu.classList.add("is-open");
        btn.setAttribute("aria-expanded", "true");
      }
    });
  });

  // Multi-class "For" picker
  var forTrigger = document.getElementById("assign-for-trigger");
  var forDropdown = document.getElementById("assign-for-dropdown");
  var forSummary = document.getElementById("assign-for-summary");
  var classCbs = Array.prototype.slice.call(document.querySelectorAll(".js-assign-class-cb"));

  function updateForSummary() {
    if (!forSummary) return;
    var checked = classCbs.filter(function (cb) { return cb.checked; });
    if (checked.length === 0) {
      forSummary.textContent = "Select classes...";
    } else if (checked.length === 1) {
      forSummary.textContent = checked[0].dataset.className || "1 class";
    } else {
      forSummary.textContent = checked.length + " classes selected";
    }
    var multiClass = checked.length > 1;
    if (assignTrigger) {
      assignTrigger.disabled = multiClass;
      assignTrigger.title = multiClass ? "Specific student targeting is only available when assigning to one class" : "";
    }
    if (multiClass && assignAllCb) {
      assignAllCb.checked = true;
      studentCbs.forEach(function (cb) { cb.checked = true; });
      if (assignDropdown && assignTrigger) {
        assignDropdown.classList.remove("is-open");
        assignTrigger.setAttribute("aria-expanded", "false");
      }
      updateAssignSummary();
    }
  }

  function resetForClasses(editMode) {
    classCbs.forEach(function (cb) {
      var isCurrent = cb.dataset.isCurrent === "true";
      cb.checked = isCurrent;
      cb.disabled = !!editMode && !isCurrent;
    });
    updateForSummary();
  }

  if (forTrigger && forDropdown) {
    forTrigger.addEventListener("click", function (e) {
      e.stopPropagation();
      var open = forDropdown.classList.toggle("is-open");
      forTrigger.setAttribute("aria-expanded", open ? "true" : "false");
    });
    forDropdown.addEventListener("click", function (e) {
      e.stopPropagation();
    });
  }

  classCbs.forEach(function (cb) {
    cb.addEventListener("change", updateForSummary);
  });

  // Assign-to interactive student picker
  var assignTrigger = document.getElementById("assign-to-trigger");
  var assignDropdown = document.getElementById("assign-to-dropdown");
  var assignSummary = document.getElementById("assign-to-summary");
  var assignAllCb = document.getElementById("assign-to-all-cb");
  var studentCbs = Array.prototype.slice.call(document.querySelectorAll(".js-assign-student-cb"));

  function updateAssignSummary() {
    if (!assignSummary || !assignAllCb) return;
    if (assignAllCb.checked) {
      assignSummary.textContent = "All students";
      return;
    }
    var checkedCount = studentCbs.filter(function (cb) { return cb.checked; }).length;
    assignSummary.textContent = checkedCount === 0
      ? "Select students..."
      : (checkedCount === 1 ? "1 student selected" : checkedCount + " students selected");
  }

  function setAssignedSelection(assignedIdsCsv) {
    if (!assignAllCb) return;
    if (!assignedIdsCsv) {
      assignAllCb.checked = true;
      studentCbs.forEach(function (cb) { cb.checked = true; });
      updateAssignSummary();
      return;
    }
    var idSet = new Set(assignedIdsCsv.split(",").filter(Boolean));
    var allChecked = studentCbs.length > 0 && studentCbs.every(function (cb) { return idSet.has(cb.value); });
    assignAllCb.checked = allChecked;
    studentCbs.forEach(function (cb) {
      cb.checked = allChecked || idSet.has(cb.value);
    });
    updateAssignSummary();
  }

  if (assignTrigger && assignDropdown) {
    assignTrigger.addEventListener("click", function (e) {
      e.stopPropagation();
      if (assignTrigger && !assignTrigger.disabled) {
        var open = assignDropdown.classList.toggle("is-open");
        assignTrigger.setAttribute("aria-expanded", open ? "true" : "false");
      }
    });
    assignDropdown.addEventListener("click", function (e) {
      e.stopPropagation();
    });
  }

  if (assignAllCb) {
    assignAllCb.addEventListener("change", function () {
      studentCbs.forEach(function (cb) {
        cb.checked = assignAllCb.checked;
      });
      updateAssignSummary();
    });
  }

  studentCbs.forEach(function (cb) {
    cb.addEventListener("change", function () {
      if (!cb.checked && assignAllCb) {
        assignAllCb.checked = false;
      } else if (assignAllCb && studentCbs.length > 0 && studentCbs.every(function (x) { return x.checked; })) {
        assignAllCb.checked = true;
      }
      updateAssignSummary();
    });
  });

  document.addEventListener("click", function () {
    closeAllKebabs();
    if (createMenu) {
      createMenu.classList.remove("is-open");
      if (createToggle) createToggle.setAttribute("aria-expanded", "false");
    }
    if (assignDropdown && assignTrigger) {
      assignDropdown.classList.remove("is-open");
      assignTrigger.setAttribute("aria-expanded", "false");
    }
    if (forDropdown && forTrigger) {
      forDropdown.classList.remove("is-open");
      forTrigger.setAttribute("aria-expanded", "false");
    }
  });

  // Numeric guards (Points 0..100, Max Attempts 1..20)
  var assignMaxScoreInput = document.getElementById("assign-max-score");
  var assignMaxAttemptsInput = document.getElementById("assign-max-attempts");

  function attachNumericGuard(input, minVal, maxVal, allowDecimal) {
    if (!input) return;
    input.addEventListener("keydown", function (e) {
      if (e.key === "-" || e.key === "e" || e.key === "E" || (!allowDecimal && e.key === ".")) {
        e.preventDefault();
      }
    });
    function clampValue() {
      if (input.value === "") return;
      var raw = String(input.value);
      var intPart = raw.split(".")[0];
      if (maxVal != null && maxVal <= 100 && intPart.length > 3) {
        input.value = String(maxVal);
        return;
      }
      var num = Number(raw);
      if (Number.isNaN(num) || num < minVal) {
        input.value = String(minVal);
      } else if (maxVal != null && num > maxVal) {
        input.value = String(maxVal);
      }
    }
    input.addEventListener("input", clampValue);
    input.addEventListener("change", clampValue);
    input.addEventListener("blur", clampValue);
  }

  attachNumericGuard(assignMaxScoreInput, 0, 100, true);
  attachNumericGuard(assignMaxAttemptsInput, 1, 20, false);

  // Due Date min=today & 12h Due Time picker with past-time option disabling
  var assignDueDateInput = document.getElementById("assign-due-date");
  var assignDueTimeInput = document.getElementById("assign-due-time");
  var assignDueHourSelect = document.getElementById("assign-due-hour");
  var assignDueMinuteSelect = document.getElementById("assign-due-minute");
  var assignDuePeriodSelect = document.getElementById("assign-due-period");

  function pad2(n) {
    return n < 10 ? "0" + n : "" + n;
  }

  function initTimePickerOptions() {
    if (!assignDueHourSelect || !assignDueMinuteSelect || !assignDuePeriodSelect) return;
    if (assignDueHourSelect.options.length === 0) {
      for (var h = 1; h <= 12; h++) {
        var ho = document.createElement("option");
        ho.value = pad2(h);
        ho.textContent = pad2(h);
        assignDueHourSelect.appendChild(ho);
      }
    }
    if (assignDueMinuteSelect.options.length === 0) {
      for (var m = 0; m < 60; m++) {
        var mo = document.createElement("option");
        mo.value = pad2(m);
        mo.textContent = pad2(m);
        assignDueMinuteSelect.appendChild(mo);
      }
    }
    if (assignDuePeriodSelect.options.length === 0) {
      ["AM", "PM"].forEach(function (p) {
        var po = document.createElement("option");
        po.value = p;
        po.textContent = p;
        assignDuePeriodSelect.appendChild(po);
      });
    }
  }

  function to24Hour(hour12Str, minStr, period) {
    var h = parseInt(hour12Str, 10);
    if (period === "AM") {
      if (h === 12) h = 0;
    } else {
      if (h !== 12) h += 12;
    }
    return pad2(h) + ":" + minStr;
  }

  function hour12For24(hour24) {
    var h = hour24 % 12;
    return pad2(h === 0 ? 12 : h);
  }

  function setTimePickerFrom24(hhmm) {
    initTimePickerOptions();
    if (!assignDueHourSelect || !assignDueMinuteSelect || !assignDuePeriodSelect) return;
    var parts = (hhmm || "23:59").split(":");
    var h24 = parseInt(parts[0] || "23", 10);
    var m = parseInt(parts[1] || "59", 10);
    if (Number.isNaN(h24) || h24 < 0 || h24 > 23) h24 = 23;
    if (Number.isNaN(m) || m < 0 || m > 59) m = 59;
    assignDuePeriodSelect.value = h24 >= 12 ? "PM" : "AM";
    assignDueHourSelect.value = hour12For24(h24);
    assignDueMinuteSelect.value = pad2(m);
  }

  function getTodayInViewerZone() {
    var tz = mainEl.dataset.viewerTimezone || "Asia/Yangon";
    try {
      return new Intl.DateTimeFormat("en-CA", {
        timeZone: tz,
        year: "numeric",
        month: "2-digit",
        day: "2-digit"
      }).format(new Date());
    } catch (e) {
      var d = new Date();
      return d.getFullYear() + "-" + pad2(d.getMonth() + 1) + "-" + pad2(d.getDate());
    }
  }

  function getTomorrowInViewerZone() {
    var today = getTodayInViewerZone();
    var parts = today.split("-");
    var d = new Date(Date.UTC(parseInt(parts[0], 10), parseInt(parts[1], 10) - 1, parseInt(parts[2], 10) + 1));
    return d.getUTCFullYear() + "-" + pad2(d.getUTCMonth() + 1) + "-" + pad2(d.getUTCDate());
  }

  function syncDueTimeMinAndClamp() {
    if (!assignDueDateInput || !assignDueTimeInput || !assignDueHourSelect || !assignDueMinuteSelect || !assignDuePeriodSelect) return;
    initTimePickerOptions();

    var hasDate = !!assignDueDateInput.value;
    assignDueHourSelect.disabled = !hasDate;
    assignDueMinuteSelect.disabled = !hasDate;
    assignDuePeriodSelect.disabled = !hasDate;

    if (!hasDate) {
      assignDueTimeInput.value = "";
      return;
    }

    Array.prototype.forEach.call(assignDuePeriodSelect.options, function (o) { o.disabled = false; });
    Array.prototype.forEach.call(assignDueHourSelect.options, function (o) { o.disabled = false; });
    Array.prototype.forEach.call(assignDueMinuteSelect.options, function (o) { o.disabled = false; });
    assignDueTimeInput.value = to24Hour(assignDueHourSelect.value, assignDueMinuteSelect.value, assignDuePeriodSelect.value);
  }

  function applyDueDateMin() {
    if (assignDueDateInput) {
      assignDueDateInput.min = getTomorrowInViewerZone();
    }
    syncDueTimeMinAndClamp();
  }

  setTimePickerFrom24("23:59");
  applyDueDateMin();

  if (assignDueDateInput && assignDueTimeInput) {
    assignDueDateInput.addEventListener("change", function () {
      if (assignDueDateInput.value) {
        if (!assignDueTimeInput.value) {
          setTimePickerFrom24("23:59");
        }
      } else {
        setTimePickerFrom24("23:59");
      }
      syncDueTimeMinAndClamp();
    });
    [assignDueHourSelect, assignDueMinuteSelect, assignDuePeriodSelect].forEach(function (sel) {
      if (sel) {
        sel.addEventListener("change", syncDueTimeMinAndClamp);
      }
    });
  }

  // Assignment Create / Edit modal
  var assignForm = document.getElementById("assignment-form");
  var openAssignBtn = document.getElementById("open-create-assignment-btn");
  var assignTitleHeading = document.getElementById("assignment-modal-title");
  var assignSubmitBtn = document.getElementById("assign-submit-btn");
  var assignIdInput = document.getElementById("assign-id");
  var assignClassroomIdInput = document.getElementById("assign-classroom-id");
  var assignReturnToInput = document.getElementById("assign-return-to");
  var assignTitleInput = document.getElementById("assign-title");
  var assignDescInput = document.getElementById("assign-desc");
  var assignDescEditor = document.getElementById("assign-desc-editor");
  var matDescInput = document.getElementById("mat-desc");
  var matDescEditor = document.getElementById("mat-desc-editor");
  var assignAllowLateInput = document.getElementById("assign-allow-late");

  function syncRichDescription() {
    if (assignDescEditor && assignDescInput) {
      var html = assignDescEditor.innerHTML.trim();
      var text = (assignDescEditor.textContent || "").trim();
      assignDescInput.value = text ? html : "";
    }
  }

  function syncMaterialDescription() {
    if (!matDescEditor || !matDescInput) return;
    var html = matDescEditor.innerHTML.trim();
    matDescInput.value = (matDescEditor.textContent || "").trim() ? html : "";
  }

  document.querySelectorAll(".js-rich-cmd").forEach(function (btn) {
    btn.addEventListener("mousedown", function (e) {
      e.preventDefault();
    });
    btn.addEventListener("click", function () {
      var targetEditor = document.getElementById(btn.dataset.target || "assign-desc-editor");
      if (targetEditor) {
        targetEditor.focus();
        if (btn.dataset.cmd === "removeFormat") {
          try {
            if (document.queryCommandState("insertUnorderedList")) document.execCommand("insertUnorderedList", false, null);
            if (document.queryCommandState("insertOrderedList")) document.execCommand("insertOrderedList", false, null);
          } catch (_) {}
          document.execCommand("removeFormat", false, null);
        } else {
          document.execCommand(btn.dataset.cmd, false, null);
        }
        if (targetEditor === matDescEditor) syncMaterialDescription();
        else syncRichDescription();
      }
    });
  });

  if (assignDescEditor) {
    assignDescEditor.addEventListener("input", syncRichDescription);
  }
  if (matDescEditor) matDescEditor.addEventListener("input", syncMaterialDescription);

  if (assignForm) {
    assignForm.addEventListener("submit", function (e) {
      syncDueTimeMinAndClamp();
      syncRichDescription();
      syncAttachmentMetadata("assign");
      if (assignAllCb && !assignAllCb.checked) {
        var anyChecked = studentCbs.some(function (cb) { return cb.checked; });
        if (!anyChecked) {
          e.preventDefault();
          if (typeof window.aceToast === "function") {
            window.aceToast("Please select at least one student or choose All students.", "error");
          }
        }
      }
    });
  }

  if (openAssignBtn) {
    openAssignBtn.addEventListener("click", function () {
      if (createMenu) createMenu.classList.remove("is-open");
      resetAttachWidget("assign");
      assignTitleHeading.textContent = "Create Assignment";
      assignSubmitBtn.textContent = "Create Assignment";
      if (assignForm) {
        assignForm.action = CONTEXT_PATH + "/classroom/classwork/assignment/save";
      }
      assignIdInput.value = "";
      if (assignClassroomIdInput && mainEl.dataset.classroomId) {
        assignClassroomIdInput.value = mainEl.dataset.classroomId;
      }
      if (assignReturnToInput) assignReturnToInput.value = "classwork";
      assignTitleInput.value = "";
      assignDescInput.value = "";
      if (assignDescEditor) assignDescEditor.innerHTML = "";
      assignMaxScoreInput.value = "100.00";
      assignMaxAttemptsInput.value = "";
      assignDueDateInput.value = "";
      setTimePickerFrom24("23:59");
      assignAllowLateInput.checked = false;
      applyDueDateMin();
      resetForClasses(false);
      setAssignedSelection("");
      openModal("assignment-modal");
    });
  }

  document.querySelectorAll(".js-edit-assignment").forEach(function (btn) {
    btn.addEventListener("click", function () {
      closeAllKebabs();
      resetAttachWidget("assign");
      var id = btn.dataset.assignmentId || "";
      assignTitleHeading.textContent = "Edit Assignment";
      assignSubmitBtn.textContent = "Save Changes";
      if (assignForm && id) {
        assignForm.action = CONTEXT_PATH + "/assignment/" + id + "/edit";
      }
      assignIdInput.value = id;
      if (assignClassroomIdInput && mainEl.dataset.classroomId) {
        assignClassroomIdInput.value = mainEl.dataset.classroomId;
      }
      if (assignReturnToInput) assignReturnToInput.value = "classwork";
      assignTitleInput.value = btn.dataset.title || "";
      assignDescInput.value = btn.dataset.description || "";
      if (assignDescEditor) assignDescEditor.innerHTML = btn.dataset.description || "";
      assignMaxScoreInput.value = btn.dataset.maxScore || "100.00";
      assignMaxAttemptsInput.value = btn.dataset.maxAttempts || "";
      assignDueDateInput.value = btn.dataset.dueDate || "";
      setTimePickerFrom24(btn.dataset.dueTime || "23:59");
      assignAllowLateInput.checked = btn.dataset.allowLate === "true";
      applyDueDateMin();
      resetForClasses(true);
      setAssignedSelection(btn.dataset.assignedIds || "");
      openModal("assignment-modal");
    });
  });

  // Classwork attachment dialogs and staged attachments (shared by assignments and materials)
  var openMatBtn = document.getElementById("open-create-material-btn");
  var matHeading = document.getElementById("material-modal-title");
  var matSubmitBtn = document.getElementById("mat-submit-btn");
  var matIdInput = document.getElementById("mat-id");
  var matTitleInput = document.getElementById("mat-title");
  var matFilesInput = document.getElementById("mat-files");
  var matUrlInput = document.getElementById("mat-url");
  var matExistingNote = document.getElementById("mat-existing-file-note");
  var attachWidgets = {
    assign: { input: document.getElementById("assign-files"), preview: document.getElementById("assign-attachments-preview"), metadata: document.getElementById("assign-attachment-metadata"), form: document.getElementById("assignment-form"), items: [], transfer: typeof DataTransfer !== "undefined" ? new DataTransfer() : null },
    mat: { input: document.getElementById("mat-files"), preview: document.getElementById("mat-attachments-preview"), metadata: document.getElementById("mat-attachment-metadata"), form: document.getElementById("material-form"), items: [], transfer: typeof DataTransfer !== "undefined" ? new DataTransfer() : null }
  };
  var activeAttachWidget = "mat";
  var youtubeModal = document.getElementById("cw-youtube-modal");
  var linkModal = document.getElementById("cw-link-modal");
  var youtubeUrl = document.getElementById("cw-youtube-url");
  var youtubeTitle = document.getElementById("cw-youtube-name");
  var youtubeError = document.getElementById("cw-youtube-error");
  var linkUrl = document.getElementById("cw-link-url");
  var linkTitle = document.getElementById("cw-link-name");
  var linkError = document.getElementById("cw-link-error");

  function formatFileSize(bytes) {
    if (bytes < 1024 * 1024) return Math.max(1, Math.round(bytes / 1024)) + " KB";
    return (bytes / (1024 * 1024)).toFixed(1) + " MB";
  }

  function getUploadFileType(fileName) {
    var extension = (fileName.split(".").pop() || "").toLowerCase();
    if (["jpg", "jpeg", "png", "gif", "webp", "svg", "bmp"].indexOf(extension) !== -1) return { badge: "IMG", className: "is-image" };
    if (extension === "pdf") return { badge: "PDF", className: "is-pdf" };
    if (["mp4", "mov", "webm", "avi", "m4v"].indexOf(extension) !== -1) return { badge: "VID", className: "is-video" };
    return { badge: "FILE", className: "" };
  }

  function renderAttachWidget(prefix) {
    var widget = attachWidgets[prefix];
    if (!widget || !widget.preview) return;
    widget.preview.textContent = "";
    if (!widget.items.length) { widget.preview.classList.add("hidden"); return; }
    widget.preview.classList.remove("hidden");
    widget.items.forEach(function (item, index) {
      var row = document.createElement("div");
      row.className = "staged-att-item";
      var meta = document.createElement("div");
      meta.className = "staged-att-meta";
      var badge = document.createElement("span");
      badge.className = "staged-att-badge type-" + item.kind.toLowerCase();
      badge.textContent = item.kind === "YOUTUBE" ? "YOUTUBE" : (item.kind === "FILE" ? getUploadFileType(item.file.name).badge : "LINK");
      var text = document.createElement("div"); text.className = "staged-att-text";
      var title = document.createElement("span"); title.className = "staged-att-title";
      title.textContent = item.kind === "FILE" ? item.file.name : item.title;
      title.title = title.textContent;
      var sub = document.createElement("span"); sub.className = "staged-att-sub";
      sub.textContent = item.kind === "FILE" ? formatFileSize(item.file.size) : item.url;
      text.appendChild(title); text.appendChild(sub); meta.appendChild(badge); meta.appendChild(text);
      var remove = document.createElement("button"); remove.type = "button"; remove.className = "staged-att-remove"; remove.textContent = "×"; remove.setAttribute("aria-label", "Remove attachment");
      remove.addEventListener("click", function () {
        if (item.kind === "FILE") {
          var next = new DataTransfer();
          Array.prototype.forEach.call(widget.transfer.files, function (file) {
            if (!(file.name === item.file.name && file.size === item.file.size && file.lastModified === item.file.lastModified)) next.items.add(file);
          });
          widget.transfer = next;
          widget.input.files = next.files;
        }
        widget.items.splice(index, 1); renderAttachWidget(prefix);
      });
      row.appendChild(meta); row.appendChild(remove); widget.preview.appendChild(row);
    });
  }

  function resetAttachWidget(prefix) {
    var widget = attachWidgets[prefix]; if (!widget) return;
    widget.items = []; widget.transfer = typeof DataTransfer !== "undefined" ? new DataTransfer() : null;
    if (widget.input) widget.input.value = "";
    if (widget.preview) { widget.preview.textContent = ""; widget.preview.classList.add("hidden"); }
    if (widget.metadata) widget.metadata.textContent = "";
  }

  function addStagedFiles(prefix, files) {
    var widget = attachWidgets[prefix]; if (!widget || !widget.input || !widget.transfer) return;
    var rejected = false;
    Array.prototype.forEach.call(files, function (file) {
      if (file.size > 25 * 1024 * 1024) { rejected = true; return; }
      var duplicate = Array.prototype.some.call(widget.transfer.files, function (existing) { return existing.name === file.name && existing.size === file.size && existing.lastModified === file.lastModified; });
      if (duplicate) return;
      if (widget.transfer.files.length >= 10) { rejected = true; return; }
      widget.transfer.items.add(file); widget.items.push({ kind: "FILE", file: file });
    });
    widget.input.files = widget.transfer.files; renderAttachWidget(prefix);
    if (rejected && typeof window.aceToast === "function") window.aceToast("Files must be 25 MB or smaller, with up to 10 files per post.", "error");
  }

  function syncAttachmentMetadata(prefix) {
    var widget = attachWidgets[prefix]; if (!widget || !widget.metadata) return;
    widget.metadata.textContent = "";
    widget.items.filter(function (item) { return item.kind !== "FILE"; }).forEach(function (item) {
      [["attachmentTypes", item.kind], ["attachmentUrls", item.url], ["attachmentTitles", item.title]].forEach(function (pair) {
        var input = document.createElement("input"); input.type = "hidden"; input.name = pair[0]; input.value = pair[1]; widget.metadata.appendChild(input);
      });
    });
  }

  function openAttachDialog(kind, prefix) {
    activeAttachWidget = prefix;
    var modal = kind === "YOUTUBE" ? youtubeModal : linkModal;
    var url = kind === "YOUTUBE" ? youtubeUrl : linkUrl;
    var title = kind === "YOUTUBE" ? youtubeTitle : linkTitle;
    var error = kind === "YOUTUBE" ? youtubeError : linkError;
    if (url) url.value = ""; if (title) title.value = ""; if (error) error.classList.add("hidden");
    modal && modal.classList.remove("hidden"); setTimeout(function () { url && url.focus(); }, 40);
  }

  document.querySelectorAll(".js-cw-attach-youtube").forEach(function (btn) { btn.addEventListener("click", function () { openAttachDialog("YOUTUBE", btn.dataset.prefix); }); });
  document.querySelectorAll(".js-cw-attach-link").forEach(function (btn) { btn.addEventListener("click", function () { openAttachDialog("LINK", btn.dataset.prefix); }); });
  document.querySelectorAll(".js-cw-attach-file").forEach(function (btn) { btn.addEventListener("click", function () { var prefix = btn.dataset.prefix; if (attachWidgets[prefix].input) attachWidgets[prefix].input.click(); }); });
  document.querySelectorAll(".js-cw-close-submodal").forEach(function (btn) { btn.addEventListener("click", function () { youtubeModal && youtubeModal.classList.add("hidden"); linkModal && linkModal.classList.add("hidden"); }); });
  [youtubeModal, linkModal].forEach(function (modal) { modal && modal.addEventListener("click", function (event) { if (event.target === modal) modal.classList.add("hidden"); }); });
  document.querySelectorAll(".cw-hidden-file-input").forEach(function (input) {
    input.addEventListener("change", function () { var prefix = input.id === "assign-files" ? "assign" : "mat"; addStagedFiles(prefix, input.files); });
  });
  document.querySelectorAll(".js-cw-attach-file").forEach(function (button) {
    var widget = attachWidgets[button.dataset.prefix];
    var bar = button.closest(".cw-modal-form");
    var input = widget && widget.input;
    if (input && bar) {
      ["dragenter", "dragover"].forEach(function (name) { bar.addEventListener(name, function (e) { if (e.target.closest(".ann-attach-bar")) { e.preventDefault(); } }); });
      bar.addEventListener("drop", function (e) { if (e.target.closest(".ann-attach-bar") && e.dataTransfer && e.dataTransfer.files.length) { e.preventDefault(); addStagedFiles(button.dataset.prefix, e.dataTransfer.files); } });
    }
  });
  document.getElementById("cw-youtube-add")?.addEventListener("click", function () {
    var raw = youtubeUrl.value.trim(); var match = raw.match(/(?:youtube(?:-nocookie)?\.com\/(?:.*[?&]v=|embed\/|shorts\/|live\/)|youtu\.be\/)([A-Za-z0-9_-]{11})/i);
    if (!match) { youtubeError.textContent = "Enter a valid YouTube watch or youtu.be URL."; youtubeError.classList.remove("hidden"); return; }
    var url = "https://www.youtube.com/watch?v=" + match[1];
    attachWidgets[activeAttachWidget].items.push({ kind: "YOUTUBE", url: url, title: youtubeTitle.value.trim() || "YouTube video" });
    renderAttachWidget(activeAttachWidget); youtubeModal.classList.add("hidden");
  });
  document.getElementById("cw-link-add")?.addEventListener("click", function () {
    var raw = linkUrl.value.trim(); var parsed;
    try { parsed = new URL(raw); } catch (_) { parsed = null; }
    if (!parsed || !["http:", "https:"].includes(parsed.protocol) || !parsed.hostname) { linkError.textContent = "Enter a valid link starting with http:// or https://."; linkError.classList.remove("hidden"); return; }
    attachWidgets[activeAttachWidget].items.push({ kind: "LINK", url: raw, title: linkTitle.value.trim() || parsed.hostname });
    renderAttachWidget(activeAttachWidget); linkModal.classList.add("hidden");
  });

  resetMaterialUploads = function () { resetAttachWidget("assign"); resetAttachWidget("mat"); };

  if (openMatBtn) {
    openMatBtn.addEventListener("click", function () {
      if (createMenu) createMenu.classList.remove("is-open");
      matHeading.textContent = "Share Material";
      matSubmitBtn.textContent = "Post Material";
      matIdInput.value = "";
      matTitleInput.value = "";
      matDescInput.value = "";
      if (matDescEditor) matDescEditor.innerHTML = "";
      resetMaterialUploads();
      if (matUrlInput) matUrlInput.value = "";
      if (matExistingNote) matExistingNote.style.display = "none";
      openModal("material-modal");
    });
  }

  document.querySelectorAll(".js-edit-material").forEach(function (btn) {
    btn.addEventListener("click", function () {
      closeAllKebabs();
      matHeading.textContent = "Edit Material";
      matSubmitBtn.textContent = "Save Material";
      matIdInput.value = btn.dataset.materialId || "";
      matTitleInput.value = btn.dataset.title || "";
      matDescInput.value = btn.dataset.description || "";
      if (matDescEditor) matDescEditor.innerHTML = btn.dataset.description || "";
      resetMaterialUploads();
      if (matUrlInput) matUrlInput.value = btn.dataset.externalUrl || "";
      if (matExistingNote) {
        if (btn.dataset.fileName && btn.dataset.sourceType !== "LINK") {
          matExistingNote.textContent = "Current files: " + btn.dataset.fileName + " (leave blank to keep existing)";
          matExistingNote.style.display = "block";
        } else {
          matExistingNote.style.display = "none";
        }
      }
      openModal("material-modal");
    });
  });

  var materialForm = document.getElementById("material-form");
  if (materialForm) {
    materialForm.addEventListener("submit", function () { syncMaterialDescription(); syncAttachmentMetadata("mat"); });
  }

  // Student View Your Work modal
  var openStudentWorkBtn = document.getElementById("open-student-work-btn");
  if (openStudentWorkBtn) {
    openStudentWorkBtn.addEventListener("click", function () {
      openModal("student-work-modal");
    });
  }

  // Delete confirmations via aceConfirm
  document.querySelectorAll(".js-delete-btn").forEach(function (btn) {
    btn.addEventListener("click", async function (e) {
      e.preventDefault();
      e.stopPropagation();
      closeAllKebabs();
      var form = btn.closest("form");
      var kind = btn.dataset.deleteLabel || "item";
      var itemName = btn.dataset.itemName || "";
      if (typeof window.aceConfirm !== "function") {
        return;
      }
      var confirmed = await window.aceConfirm({
        title: "Delete " + kind + "?",
        message: "Are you sure you want to delete \"" + itemName + "\"? This action cannot be undone.",
        confirmText: "Delete",
        variant: "danger"
      });
      if (confirmed === true && form) {
        form.submit();
      }
    });
  });

  // Client-side Type & Status filters
  var activeType = "ALL";
  var statusFilter = document.getElementById("cw-student-status-filter");
  var cards = Array.prototype.slice.call(document.querySelectorAll("#cw-feed .cw-card"));
  var emptyState = document.getElementById("cw-empty-state");

  function applyFilters() {
    var selectedStatus = statusFilter ? statusFilter.value : "ALL";
    var visibleCount = 0;

    cards.forEach(function (card) {
      var cardType = card.dataset.itemType;
      var cardStatus = card.dataset.studentStatus;
      var typeMatches = activeType === "ALL" || cardType === activeType;
      var statusMatches = true;

      if (selectedStatus !== "ALL") {
        if (cardType !== "ASSIGNMENT") {
          statusMatches = false;
        } else if (selectedStatus === "TURNED_IN") {
          statusMatches = cardStatus === "TURNED_IN" || cardStatus === "TURNED_IN_LATE" || cardStatus === "SUBMITTED";
        } else {
          statusMatches = cardStatus === selectedStatus;
        }
      }

      var show = typeMatches && statusMatches;
      card.style.display = show ? "block" : "none";
      if (show) visibleCount++;
    });

    if (emptyState) {
      emptyState.style.display = visibleCount === 0 ? "block" : "none";
    }
  }

  // Google Classroom-style expandable card rows
  document.querySelectorAll("#cw-feed .cw-card-head").forEach(function (head) {
    head.addEventListener("click", function (e) {
      if (e.target.closest("a, button, form, .cw-kebab-wrapper")) {
        return;
      }
      var card = head.closest(".cw-card");
      if (card) {
        card.classList.toggle("is-expanded");
      }
    });
  });

  document.querySelectorAll(".cw-filter-pill").forEach(function (pill) {
    pill.addEventListener("click", function () {
      clearStaleAlertBanners();
      activeType = pill.dataset.typeFilter || "ALL";
      document.querySelectorAll(".cw-filter-pill").forEach(function (p) {
        p.classList.toggle("is-active", p === pill);
      });
      applyFilters();
    });
  });

  if (statusFilter) {
    statusFilter.addEventListener("change", applyFilters);
  }
})();
