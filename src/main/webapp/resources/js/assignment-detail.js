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

  function openModal(id) {
    clearStaleAlertBanners();
    var el = document.getElementById(id);
    if (el) el.classList.add("is-open");
  }

  function closeModal(id) {
    clearStaleAlertBanners();
    var el = document.getElementById(id);
    if (el) el.classList.remove("is-open");
  }

  document.querySelectorAll(".js-close-modal").forEach(function (btn) {
    btn.addEventListener("click", function () {
      closeModal(btn.dataset.modalId);
    });
  });

  document.querySelectorAll(".cw-modal-backdrop").forEach(function (backdrop) {
    backdrop.addEventListener("click", function (e) {
      if (e.target === backdrop && backdrop.id === "submission-history-modal") {
        backdrop.classList.remove("is-open");
      }
    });
  });

  // Live 24h countdown badge
  var countdownEl = document.getElementById("js-due-countdown");
  if (countdownEl) {
    var remaining = parseInt(countdownEl.dataset.secondsLeft || "0", 10);
    function renderCountdown() {
      if (remaining <= 0) {
        countdownEl.textContent = "Deadline reached";
        return;
      }
      var h = Math.floor(remaining / 3600);
      var m = Math.floor((remaining % 3600) / 60);
      var s = remaining % 60;
      var pad = function (n) { return n < 10 ? "0" + n : "" + n; };
      countdownEl.textContent = "Due in " + pad(h) + ":" + pad(m) + ":" + pad(s);
    }
    renderCountdown();
    setInterval(function () {
      if (remaining > 0) {
        remaining--;
        renderCountdown();
      }
    }, 1000);
  }

  // Queue files across picker selections and drag-and-drop before one submission.
  var subFilesInput = document.getElementById("sub-files");
  var subFileChips = document.getElementById("sub-file-chips");
  var queuedFiles = [];
  var subForm = subFilesInput && subFilesInput.form;
  var addFilesBtn = document.getElementById("sub-add-files");
  var dropzone = document.getElementById("sub-dropzone");
  var noteInput = document.getElementById("sub-text");
  var turnInBtn = document.getElementById("sub-turn-in");
  var markDoneModal = document.getElementById("mark-done-modal");
  function formatFileSize(bytes) {
    if (bytes < 1024) return bytes + " B";
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + " KB";
    return (bytes / (1024 * 1024)).toFixed(1) + " MB";
  }
  function renderQueue() {
    if (!subFileChips) return;
    subFileChips.innerHTML = "";
    queuedFiles.forEach(function (file, index) {
      var row = document.createElement("div"); row.className = "cw-upload-item";
      var name = document.createElement("span"); name.className = "cw-upload-file"; name.textContent = file.name; name.title = file.name;
      var size = document.createElement("span"); size.className = "cw-upload-size"; size.textContent = formatFileSize(file.size);
      var remove = document.createElement("button"); remove.type = "button"; remove.className = "cw-upload-remove"; remove.textContent = "×"; remove.setAttribute("aria-label", "Remove " + file.name);
      remove.addEventListener("click", function () { queuedFiles.splice(index, 1); renderQueue(); });
      row.appendChild(name); row.appendChild(size); row.appendChild(remove); subFileChips.appendChild(row);
    });
    if (turnInBtn) turnInBtn.textContent = queuedFiles.length || (noteInput && noteInput.value.trim()) ? "Turn in" : "Mark as done";
  }
  function addQueuedFiles(files) {
    Array.prototype.forEach.call(files || [], function (file) {
      if (!queuedFiles.some(function (existing) { return existing.name === file.name && existing.size === file.size && existing.lastModified === file.lastModified; })) queuedFiles.push(file);
    });
    if (queuedFiles.length > 10) {
      queuedFiles = queuedFiles.slice(0, 10);
      if (typeof window.aceToast === "function") window.aceToast("You can attach at most 10 files per submission.", "error");
    }
    renderQueue();
  }
  if (subFilesInput && subFileChips) {
    if (addFilesBtn) addFilesBtn.addEventListener("click", function () { subFilesInput.click(); });
    subFilesInput.addEventListener("change", function () { addQueuedFiles(subFilesInput.files); subFilesInput.value = ""; });
    if (dropzone) {
      ["dragenter", "dragover"].forEach(function (eventName) { dropzone.addEventListener(eventName, function (event) { event.preventDefault(); dropzone.classList.add("is-dragging"); }); });
      ["dragleave", "drop"].forEach(function (eventName) { dropzone.addEventListener(eventName, function (event) { event.preventDefault(); dropzone.classList.remove("is-dragging"); }); });
      dropzone.addEventListener("drop", function (event) { addQueuedFiles(event.dataTransfer.files); });
    }
    if (noteInput) noteInput.addEventListener("input", renderQueue);
    if (subForm) subForm.addEventListener("submit", function (event) {
      if (!queuedFiles.length && !(noteInput && noteInput.value.trim())) {
        event.preventDefault(); openModal("mark-done-modal"); return;
      }
      var transfer = new DataTransfer(); queuedFiles.forEach(function (file) { transfer.items.add(file); }); subFilesInput.files = transfer.files;
    });
    var confirmDone = document.getElementById("confirm-mark-done");
    if (confirmDone && subForm) confirmDone.addEventListener("click", function () {
      if (markDoneModal) markDoneModal.classList.remove("is-open");
      subForm.submit();
    });
    renderQueue();
  }

  // Student Unsubmit confirmation
  var unsubmitBtn = document.getElementById("unsubmit-btn");
  var unsubmitForm = document.getElementById("unsubmit-form");
  if (unsubmitBtn && unsubmitForm) {
    unsubmitBtn.addEventListener("click", async function () {
      var ok = true;
      if (typeof window.aceConfirm === "function") {
        ok = await window.aceConfirm({
          title: "Unsubmit work?",
          message: "Your current attempt will be unmarked as final, while your previous submission history stays saved.",
          confirmText: "Unsubmit",
          variant: "danger"
        });
      }
      if (ok) unsubmitForm.submit();
    });
  }

  // Student Request modal
  var openReqBtn = document.getElementById("open-student-request-btn");
  if (openReqBtn) {
    openReqBtn.addEventListener("click", function () {
      openModal("student-request-modal");
    });
  }

  // Teacher sub-tabs (Student work vs Instructions)
  var teacherTabBtns = document.querySelectorAll(".cw-subtab-btn");
  var studentWorkSection = document.getElementById("teacher-tab-student-work");
  var instructionsSection = document.getElementById("teacher-tab-instructions");
  teacherTabBtns.forEach(function (btn) {
    btn.addEventListener("click", function () {
      clearStaleAlertBanners();
      var tab = btn.dataset.teacherTab;
      teacherTabBtns.forEach(function (b) { b.classList.toggle("is-active", b === btn); });
      if (studentWorkSection && instructionsSection) {
        studentWorkSection.style.display = tab === "student-work" ? "block" : "none";
        instructionsSection.style.display = tab === "instructions" ? "block" : "none";
      }
    });
  });

  // Teacher Student work split-view selection & status filter
  var reviewPane = document.getElementById("teacher-review-pane");
  var rosterItems = Array.prototype.slice.call(document.querySelectorAll(".cw-roster-item"));
  var rosterFilter = document.getElementById("teacher-roster-filter");

  function selectRosterItem(item) {
    if (!item || !reviewPane) return;
    rosterItems.forEach(function (el) {
      el.classList.toggle("is-selected", el === item);
    });
    var tpl = document.getElementById("review-tpl-" + item.dataset.recordId);
    if (tpl) {
      reviewPane.innerHTML = "";
      reviewPane.appendChild(tpl.content.cloneNode(true));
      bindReviewPaneDynamicButtons();
    }
  }

  function formatDateTimeInViewerZone(dateObj) {
    var tz = mainEl.dataset.viewerTimezone || "Asia/Yangon";
    try {
      var ymd = new Intl.DateTimeFormat("en-CA", {
        timeZone: tz, year: "numeric", month: "2-digit", day: "2-digit"
      }).format(dateObj);
      var hm = new Intl.DateTimeFormat("en-GB", {
        timeZone: tz, hour: "2-digit", minute: "2-digit", hour12: false
      }).format(dateObj);
      if (hm === "24:00") hm = "00:00";
      return { date: ymd, time: hm };
    } catch (e) {
      return {
        date: dateObj.getFullYear() + "-" + pad2(dateObj.getMonth() + 1) + "-" + pad2(dateObj.getDate()),
        time: pad2(dateObj.getHours()) + ":" + pad2(dateObj.getMinutes())
      };
    }
  }

  function bindReviewPaneDynamicButtons() {
    if (!reviewPane) return;
    var dateInp = reviewPane.querySelector(".js-ext-date");
    var timeInp = reviewPane.querySelector(".js-ext-time");
    var previewEl = reviewPane.querySelector(".js-ext-preview");

    function updateExtPreviewAndClamp() {
      if (!dateInp || !timeInp) return;
      var minTarget = formatDateTimeInViewerZone(new Date(Date.now() + 60 * 60 * 1000));
      dateInp.min = minTarget.date;
      var curD = dateInp.value || minTarget.date;
      var curT = timeInp.value || "23:59";
      if ((curD + " " + curT) < (minTarget.date + " " + minTarget.time)) {
        dateInp.value = minTarget.date;
        timeInp.value = minTarget.time;
        curD = minTarget.date;
        curT = minTarget.time;
      }
      if (previewEl) {
        var nowInfo = formatDateTimeInViewerZone(new Date());
        if (curD === nowInfo.date) {
          previewEl.textContent = "Today " + curT;
        } else {
          previewEl.textContent = curD + " " + curT;
        }
      }
    }

    if (dateInp && timeInp) {
      updateExtPreviewAndClamp();
      ["input", "change", "blur"].forEach(function (ev) {
        dateInp.addEventListener(ev, updateExtPreviewAndClamp);
        timeInp.addEventListener(ev, updateExtPreviewAndClamp);
      });
    }

    reviewPane.querySelectorAll(".js-ext-preset-btn").forEach(function (btn) {
      btn.addEventListener("click", function () {
        if (!dateInp || !timeInp) return;
        if (btn.dataset.preset === "tomorrow-eod") {
          dateInp.value = getTomorrowInViewerZone();
          timeInp.value = "23:59";
        } else {
          var hrs = parseInt(btn.dataset.presetHours || "2", 10);
          var target = formatDateTimeInViewerZone(new Date(Date.now() + hrs * 3600 * 1000));
          dateInp.value = target.date;
          timeInp.value = target.time;
        }
        updateExtPreviewAndClamp();
      });
    });

    reviewPane.querySelectorAll(".js-review-request-btn").forEach(function (btn) {
      btn.addEventListener("click", function () {
        if (revRecordId) revRecordId.value = btn.dataset.recordId || "";
        if (revStudentName) revStudentName.textContent = btn.dataset.studentName || "Student";
        if (revRequestLabel) revRequestLabel.textContent = btn.dataset.requestLabel || "Pending Request";
        if (revRequestReason) revRequestReason.textContent = btn.dataset.requestReason || "";
        openModal("review-request-modal");
      });
    });
    reviewPane.querySelectorAll(".js-view-history-btn").forEach(function (btn) {
      btn.addEventListener("click", function () {
        var tpl = document.getElementById(btn.dataset.templateId);
        if (histTitle) histTitle.textContent = "Submissions — " + (btn.dataset.studentName || "Student");
        if (histBody && tpl) {
          histBody.innerHTML = "";
          histBody.appendChild(tpl.content.cloneNode(true));
        }
        openModal("submission-history-modal");
      });
    });
    reviewPane.querySelectorAll(".js-excuse-student-btn").forEach(function (btn) {
      btn.addEventListener("click", async function () {
        var form = btn.closest("form");
        var studentName = btn.dataset.studentName || "this student";
        var ok = true;
        if (typeof window.aceConfirm === "function") {
          ok = await window.aceConfirm({
            title: "Mark as Excused?",
            message: "Exclude this assignment from " + studentName + "'s grade calculation?",
            confirmText: "Mark as Excused",
            variant: "primary"
          });
        }
        if (ok && form) form.submit();
      });
    });
    reviewPane.querySelectorAll(".js-zero-grade-btn").forEach(function (btn) {
      btn.addEventListener("click", async function () {
        var form = btn.closest("form");
        var studentName = btn.dataset.studentName || "this student";
        var ok = true;
        if (typeof window.aceConfirm === "function") {
          ok = await window.aceConfirm({
            title: "Give 0 Points?",
            message: "Assign 0 points to " + studentName + " and lock this assignment?",
            confirmText: "Give 0 Points",
            variant: "danger"
          });
        }
        if (ok && form) form.submit();
      });
    });
  }

  rosterItems.forEach(function (item) {
    item.addEventListener("click", function () {
      selectRosterItem(item);
    });
  });

  var rosterListEl = document.getElementById("teacher-roster-list");
  var targetRecId = rosterListEl ? rosterListEl.dataset.selectedRecordId : "";
  if (rosterItems.length > 0 && reviewPane) {
    var matchedItem = targetRecId
      ? rosterItems.find(function (el) { return el.dataset.recordId === String(targetRecId); })
      : null;
    var initialItem = matchedItem || rosterItems[0];
    selectRosterItem(initialItem);
    if (matchedItem && typeof matchedItem.scrollIntoView === "function") {
      matchedItem.scrollIntoView({ block: "nearest" });
    }
  }

  if (rosterFilter) {
    rosterFilter.addEventListener("change", function () {
      var val = rosterFilter.value;
      var firstVisible = null;
      rosterItems.forEach(function (item) {
        var st = item.dataset.status;
        var match = val === "ALL"
          || (val === "TURNED_IN" && (st === "TURNED_IN" || st === "TURNED_IN_LATE" || st === "SUBMITTED"))
          || st === val;
        item.style.display = match ? "flex" : "none";
        if (match && !firstVisible) firstVisible = item;
      });
      if (firstVisible) {
        selectRosterItem(firstVisible);
      } else if (reviewPane) {
        reviewPane.innerHTML = "<p style='color:#64748b; text-align:center; padding:24px 0;'>No students match this filter.</p>";
      }
    });
  }

  // Teacher Review Request modal refs
  var revRecordId = document.getElementById("rev-record-id");
  var revDecision = document.getElementById("rev-decision");
  var revStudentName = document.getElementById("rev-student-name");
  var revRequestLabel = document.getElementById("rev-request-label");
  var revRequestReason = document.getElementById("rev-request-reason");

  document.querySelectorAll(".js-review-decision-btn").forEach(function (btn) {
    btn.addEventListener("click", function () {
      if (revDecision) revDecision.value = btn.dataset.decision || "APPROVE";
    });
  });

  // Teacher Submission History modal refs
  var histTitle = document.getElementById("hist-modal-title");
  var histBody = document.getElementById("submission-history-body");

  // Teacher Edit Assignment Modal on Detail Page
  var editDetailBtn = document.getElementById("open-detail-edit-assignment-btn");
  var assignForm = document.getElementById("assignment-form");
  var assignMaxScoreInput = document.getElementById("assign-max-score");
  var assignMaxAttemptsInput = document.getElementById("assign-max-attempts");
  var assignTrigger = document.getElementById("assign-to-trigger");
  var assignDropdown = document.getElementById("assign-to-dropdown");
  var assignSummary = document.getElementById("assign-to-summary");
  var assignAllCb = document.getElementById("assign-to-all-cb");
  var studentCbs = Array.prototype.slice.call(document.querySelectorAll(".js-assign-student-cb"));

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

  setTimePickerFrom24(assignDueTimeInput ? assignDueTimeInput.value : "23:59");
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
      var open = assignDropdown.classList.toggle("is-open");
      assignTrigger.setAttribute("aria-expanded", open ? "true" : "false");
    });
    assignDropdown.addEventListener("click", function (e) {
      e.stopPropagation();
    });
    document.addEventListener("click", function () {
      assignDropdown.classList.remove("is-open");
      assignTrigger.setAttribute("aria-expanded", "false");
    });
  }

  if (assignAllCb) {
    assignAllCb.addEventListener("change", function () {
      studentCbs.forEach(function (cb) { cb.checked = assignAllCb.checked; });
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

  var assignDescInput = document.getElementById("assign-desc");
  var assignDescEditor = document.getElementById("assign-desc-editor");

  function syncRichDescription() {
    if (assignDescEditor && assignDescInput) {
      var html = assignDescEditor.innerHTML.trim();
      var text = (assignDescEditor.textContent || "").trim();
      assignDescInput.value = text ? html : "";
    }
  }

  document.querySelectorAll(".js-rich-cmd").forEach(function (btn) {
    btn.addEventListener("mousedown", function (e) {
      e.preventDefault();
    });
    btn.addEventListener("click", function () {
      if (assignDescEditor) {
        assignDescEditor.focus();
        document.execCommand(btn.dataset.cmd, false, null);
        syncRichDescription();
      }
    });
  });

  if (assignDescEditor) {
    assignDescEditor.addEventListener("input", syncRichDescription);
  }

  // Assignment attachments use the same Attach bar and staged rows as Classwork.
  var detailFileInput = document.getElementById("assign-files");
  var detailAttachmentPreview = document.getElementById("assign-attachments-preview");
  var detailAttachmentMetadata = document.getElementById("assign-attachment-metadata");
  var detailExistingAttachments = document.getElementById("assign-existing-attachments");
  var stagedDetailAttachments = [];
  var stagedDetailFiles = typeof DataTransfer !== "undefined" ? new DataTransfer() : null;
  var activeDetailAttachKind = "";
  var ytModal = document.getElementById("cw-youtube-modal");
  var addLinkModal = document.getElementById("cw-link-modal");
  var ytUrlInput = document.getElementById("cw-youtube-url");
  var ytNameInput = document.getElementById("cw-youtube-name");
  var ytError = document.getElementById("cw-youtube-error");
  var linkUrlInput = document.getElementById("cw-link-url");
  var linkNameInput = document.getElementById("cw-link-name");
  var linkError = document.getElementById("cw-link-error");

  function detailFileBadge(fileName) {
    var ext = (fileName.split(".").pop() || "").toLowerCase();
    if (["jpg", "jpeg", "png", "gif", "webp", "svg", "bmp"].indexOf(ext) >= 0) return "IMG";
    if (ext === "pdf") return "PDF";
    if (["mp4", "mov", "webm", "avi", "m4v"].indexOf(ext) >= 0) return "VID";
    return "FILE";
  }
  function detailFileSize(bytes) {
    return bytes < 1024 * 1024 ? Math.max(1, Math.round(bytes / 1024)) + " KB" : (bytes / (1024 * 1024)).toFixed(1) + " MB";
  }
  function renderDetailAttachments() {
    if (!detailAttachmentPreview) return;
    detailAttachmentPreview.textContent = "";
    detailAttachmentPreview.classList.toggle("hidden", stagedDetailAttachments.length === 0);
    stagedDetailAttachments.forEach(function (item, index) {
      var row = document.createElement("div"); row.className = "staged-att-item";
      var meta = document.createElement("div"); meta.className = "staged-att-meta";
      var badge = document.createElement("span"); badge.className = "staged-att-badge type-" + (item.kind === "FILE" ? "file" : item.kind === "YOUTUBE" ? "youtube" : "link");
      badge.textContent = item.kind === "FILE" ? detailFileBadge(item.file.name) : item.kind;
      var text = document.createElement("div"); text.className = "staged-att-text";
      var title = document.createElement("span"); title.className = "staged-att-title"; title.textContent = item.kind === "FILE" ? item.file.name : item.title; title.title = title.textContent;
      var sub = document.createElement("span"); sub.className = "staged-att-sub"; sub.textContent = item.kind === "FILE" ? detailFileSize(item.file.size) : item.url;
      text.append(title, sub); meta.append(badge, text);
      var remove = document.createElement("button"); remove.type = "button"; remove.className = "staged-att-remove"; remove.textContent = "×"; remove.setAttribute("aria-label", "Remove attachment");
      remove.addEventListener("click", function () {
        if (item.kind === "FILE" && stagedDetailFiles) {
          var next = new DataTransfer();
          Array.prototype.forEach.call(stagedDetailFiles.files, function (file) {
            if (!(file.name === item.file.name && file.size === item.file.size && file.lastModified === item.file.lastModified)) next.items.add(file);
          });
          stagedDetailFiles = next; if (detailFileInput) detailFileInput.files = next.files;
        }
        stagedDetailAttachments.splice(index, 1); renderDetailAttachments(); syncDetailAttachmentMetadata();
      });
      row.append(meta, remove); detailAttachmentPreview.appendChild(row);
    });
  }
  function syncDetailAttachmentMetadata() {
    if (!detailAttachmentMetadata) return;
    detailAttachmentMetadata.textContent = "";
    stagedDetailAttachments.filter(function (item) { return item.kind !== "FILE"; }).forEach(function (item) {
      [["attachmentTypes", item.kind], ["attachmentUrls", item.url], ["attachmentTitles", item.title]].forEach(function (pair) {
        var input = document.createElement("input"); input.type = "hidden"; input.name = pair[0]; input.value = pair[1]; detailAttachmentMetadata.appendChild(input);
      });
    });
    if (detailExistingAttachments) {
      detailExistingAttachments.querySelectorAll(".existing-assignment-attachment.is-removed").forEach(function (row) {
        var input = document.createElement("input"); input.type = "hidden"; input.name = "attachmentIdsToRemove"; input.value = row.dataset.attachmentId; detailAttachmentMetadata.appendChild(input);
      });
    }
  }
  function resetDetailAttachments() {
    stagedDetailAttachments = []; stagedDetailFiles = typeof DataTransfer !== "undefined" ? new DataTransfer() : null;
    if (detailFileInput) detailFileInput.value = "";
    if (detailExistingAttachments) detailExistingAttachments.querySelectorAll(".existing-assignment-attachment").forEach(function (row) { row.classList.remove("is-removed"); row.hidden = false; });
    syncDetailAttachmentMetadata(); renderDetailAttachments();
  }
  function openDetailAttachmentModal(kind) {
    activeDetailAttachKind = kind;
    var modal = kind === "YOUTUBE" ? ytModal : addLinkModal;
    var url = kind === "YOUTUBE" ? ytUrlInput : linkUrlInput;
    var title = kind === "YOUTUBE" ? ytNameInput : linkNameInput;
    var error = kind === "YOUTUBE" ? ytError : linkError;
    if (url) url.value = ""; if (title) title.value = ""; if (error) error.classList.add("hidden");
    if (modal) modal.classList.remove("hidden"); window.setTimeout(function () { if (url) url.focus(); }, 40);
  }
  document.querySelectorAll(".js-cw-attach-youtube").forEach(function (button) { button.addEventListener("click", function () { openDetailAttachmentModal("YOUTUBE"); }); });
  document.querySelectorAll(".js-cw-attach-link").forEach(function (button) { button.addEventListener("click", function () { openDetailAttachmentModal("LINK"); }); });
  document.querySelectorAll(".js-cw-attach-file").forEach(function (button) { button.addEventListener("click", function () { if (detailFileInput) detailFileInput.click(); }); });
  document.querySelectorAll(".js-cw-close-submodal").forEach(function (button) { button.addEventListener("click", function () { ytModal && ytModal.classList.add("hidden"); addLinkModal && addLinkModal.classList.add("hidden"); }); });
  [ytModal, addLinkModal].forEach(function (modal) { modal && modal.addEventListener("click", function (event) { if (event.target === modal) modal.classList.add("hidden"); }); });
  if (detailFileInput) detailFileInput.addEventListener("change", function () {
    if (!stagedDetailFiles) { if (typeof window.aceToast === "function") window.aceToast("File upload is unavailable in this browser.", "error"); return; }
    var rejected = false;
    Array.prototype.forEach.call(detailFileInput.files, function (file) {
      if (file.size > 25 * 1024 * 1024 || stagedDetailFiles.files.length >= 10) { rejected = true; return; }
      var duplicate = Array.prototype.some.call(stagedDetailFiles.files, function (oldFile) { return oldFile.name === file.name && oldFile.size === file.size && oldFile.lastModified === file.lastModified; });
      if (!duplicate) { stagedDetailFiles.items.add(file); stagedDetailAttachments.push({ kind: "FILE", file: file }); }
    });
    detailFileInput.files = stagedDetailFiles.files; renderDetailAttachments();
    if (rejected && typeof window.aceToast === "function") window.aceToast("Files must be 25 MB or smaller, with up to 10 files.", "error");
  });
  var detailAttachBar = document.querySelector("#assignment-form .ann-attach-bar");
  if (detailAttachBar) {
    ["dragenter", "dragover"].forEach(function (name) {
      detailAttachBar.addEventListener(name, function (event) { event.preventDefault(); });
    });
    detailAttachBar.addEventListener("drop", function (event) {
      event.preventDefault();
      if (!event.dataTransfer || !event.dataTransfer.files.length || !detailFileInput || !stagedDetailFiles) return;
      var rejected = false;
      Array.prototype.forEach.call(event.dataTransfer.files, function (file) {
        var duplicate = Array.prototype.some.call(stagedDetailFiles.files, function (oldFile) {
          return oldFile.name === file.name && oldFile.size === file.size && oldFile.lastModified === file.lastModified;
        });
        if (duplicate) return;
        if (file.size > 25 * 1024 * 1024 || stagedDetailFiles.files.length >= 10) { rejected = true; return; }
        stagedDetailFiles.items.add(file); stagedDetailAttachments.push({ kind: "FILE", file: file });
      });
      detailFileInput.files = stagedDetailFiles.files; renderDetailAttachments();
      if (rejected && typeof window.aceToast === "function") window.aceToast("Files must be 25 MB or smaller, with up to 10 files.", "error");
    });
  }
  document.getElementById("cw-youtube-add")?.addEventListener("click", function () {
    var raw = ytUrlInput.value.trim(); var match = raw.match(/(?:youtube(?:-nocookie)?\.com\/(?:.*[?&]v=|embed\/|shorts\/|live\/)|youtu\.be\/)([A-Za-z0-9_-]{11})/i);
    if (!match) { ytError.textContent = "Enter a valid YouTube watch or youtu.be URL."; ytError.classList.remove("hidden"); return; }
    stagedDetailAttachments.push({ kind: "YOUTUBE", url: "https://www.youtube.com/watch?v=" + match[1], title: ytNameInput.value.trim() || "YouTube video" });
    renderDetailAttachments(); syncDetailAttachmentMetadata(); ytModal.classList.add("hidden");
  });
  document.getElementById("cw-link-add")?.addEventListener("click", function () {
    var raw = linkUrlInput.value.trim(); var parsed;
    try { parsed = new URL(raw); } catch (_) { parsed = null; }
    if (!parsed || !["http:", "https:"].includes(parsed.protocol) || !parsed.hostname) { linkError.textContent = "Enter a valid link starting with http:// or https://."; linkError.classList.remove("hidden"); return; }
    stagedDetailAttachments.push({ kind: "LINK", url: raw, title: linkNameInput.value.trim() || parsed.hostname });
    renderDetailAttachments(); syncDetailAttachmentMetadata(); addLinkModal.classList.add("hidden");
  });
  if (detailExistingAttachments) detailExistingAttachments.querySelectorAll(".js-remove-existing-attachment").forEach(function (button) {
    button.addEventListener("click", function () { var row = button.closest(".existing-assignment-attachment"); if (row) { row.classList.add("is-removed"); row.hidden = true; syncDetailAttachmentMetadata(); } });
  });

  if (assignForm) {
    assignForm.addEventListener("submit", function (e) {
      syncDueTimeMinAndClamp();
      syncRichDescription();
      syncDetailAttachmentMetadata();
      if (assignAllCb && !assignAllCb.checked && !studentCbs.some(function (cb) { return cb.checked; })) {
        e.preventDefault();
        if (typeof window.aceToast === "function") {
          window.aceToast("Please select at least one student or choose All students.", "error");
        }
      }
    });
  }

  if (editDetailBtn) {
    editDetailBtn.addEventListener("click", function () {
      applyDueDateMin();
      setAssignedSelection(editDetailBtn.dataset.assignedIds || "");
      resetDetailAttachments();
      openModal("assignment-modal");
    });
  }
})();
