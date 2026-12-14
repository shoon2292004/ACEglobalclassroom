document.addEventListener("DOMContentLoaded", () => {
  const container = document.querySelector(".people-container");
  if (!container) return;

  const classroomId = container.dataset.classroomId;
  const isTeacherOrOwner = container.dataset.isTeacherOrOwner === "true";

  // Helper for email chip inputs + live user lookup & MX email validation
  const initEmailChipController = (boxId, inputId, suggestionBoxId, inlineErrorId) => {
    const box = document.getElementById(boxId);
    const input = document.getElementById(inputId);
    const suggestionBox = document.getElementById(suggestionBoxId);
    const inlineError = inlineErrorId ? document.getElementById(inlineErrorId) : null;
    let emails = [];
    let debounceTimer = null;
    let lastLookupSeq = 0;
    const rejectedEmails = new Map();

    const isLikelyEmail = (val) => /^[a-z0-9._%+\-]+@[a-z0-9.\-]+\.[a-z]{2,}$/i.test(val);

    const showInlineError = (msg) => {
      if (!inlineError) return;
      if (msg) {
        inlineError.textContent = msg;
        inlineError.classList.remove("hidden");
      } else {
        inlineError.classList.add("hidden");
      }
    };

    const clearSuggestions = () => {
      if (!suggestionBox) return;
      suggestionBox.innerHTML = "";
      suggestionBox.classList.add("hidden");
    };

    const renderCandidates = (candidates) => {
      if (!suggestionBox) return;
      suggestionBox.innerHTML = "";
      if (!Array.isArray(candidates) || candidates.length === 0) {
        suggestionBox.classList.add("hidden");
        return;
      }

      candidates.forEach((cand) => {
        const emailLower = (cand.email || "").toLowerCase();
        if (!cand.registered && (!cand.validEmailFormat || !cand.mxValid)) {
          rejectedEmails.set(emailLower, cand.statusNote || "Please enter a real, valid email address");
          const errEl = document.createElement("div");
          errEl.className = "invite-candidate-error";
          errEl.textContent = cand.statusNote || "Please enter a real, valid email address";
          suggestionBox.appendChild(errEl);
          return;
        }

        const disabled = Boolean(cand.alreadyMember || cand.alreadyInvited || emails.includes(emailLower));
        if (cand.alreadyMember || cand.alreadyInvited) {
          rejectedEmails.set(emailLower, cand.statusNote || "Already in class or invited");
        } else {
          rejectedEmails.delete(emailLower);
        }

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = `invite-candidate-card${disabled ? " is-disabled" : ""}`;
        btn.disabled = disabled;

        const left = document.createElement("div");
        left.className = "invite-candidate-left";

        const avatar = document.createElement("span");
        avatar.className = `invite-candidate-avatar${cand.registered ? "" : " is-new"}`;
        avatar.textContent = cand.initials || (emailLower ? emailLower.charAt(0).toUpperCase() : "?");

        const info = document.createElement("div");
        info.className = "invite-candidate-info";

        const nameEl = document.createElement("span");
        nameEl.className = "invite-candidate-name";
        nameEl.textContent = cand.registered
          ? (cand.fullName || cand.email)
          : `Invite new user: ${cand.email}`;

        const emailEl = document.createElement("span");
        emailEl.className = "invite-candidate-email";
        emailEl.textContent = cand.registered
          ? cand.email
          : "Will register upon accepting";

        info.appendChild(nameEl);
        info.appendChild(emailEl);
        left.appendChild(avatar);
        left.appendChild(info);

        const badge = document.createElement("span");
        if (cand.alreadyMember) {
          badge.className = "invite-candidate-badge is-status";
          badge.textContent = "Already in class";
        } else if (cand.alreadyInvited) {
          badge.className = "invite-candidate-badge is-status";
          badge.textContent = "Already invited";
        } else if (emails.includes(emailLower)) {
          badge.className = "invite-candidate-badge is-status";
          badge.textContent = "Added";
        } else if (cand.registered) {
          badge.className = "invite-candidate-badge";
          badge.textContent = "Registered account";
        } else {
          badge.className = "invite-candidate-badge is-new";
          badge.textContent = "New user";
        }

        btn.appendChild(left);
        btn.appendChild(badge);

        if (!disabled) {
          btn.addEventListener("click", () => {
            addSingleEmail(emailLower);
            input.value = "";
            clearSuggestions();
            input.focus();
          });
        }
        suggestionBox.appendChild(btn);
      });

      suggestionBox.classList.remove("hidden");
    };

    const scheduleLookup = () => {
      if (!input) return;
      const query = input.value.trim();
      clearTimeout(debounceTimer);
      if (query.length < 2) {
        clearSuggestions();
        return;
      }
      const seq = ++lastLookupSeq;
      debounceTimer = setTimeout(async () => {
        try {
          const url = `${CONTEXT_PATH}/classroom/api/people/lookup-email?classroomId=${encodeURIComponent(classroomId)}&q=${encodeURIComponent(query)}`;
          const res = await fetch(url, { headers: { "Accept": "application/json" } });
          if (!res.ok || seq !== lastLookupSeq) return;
          const data = await res.json();
          if (seq !== lastLookupSeq) return;
          renderCandidates(data);
        } catch (_) {
          // Ignore transient lookup failures; backend validates on submit as well
        }
      }, 220);
    };

    const render = () => {
      if (!box || !input) return;
      box.querySelectorAll(".email-chip").forEach((el) => el.remove());
      emails.forEach((email, idx) => {
        const chip = document.createElement("span");
        chip.className = "email-chip";

        const label = document.createElement("span");
        label.textContent = email;

        const rmBtn = document.createElement("button");
        rmBtn.type = "button";
        rmBtn.className = "email-chip-remove";
        rmBtn.innerHTML = "&times;";
        rmBtn.setAttribute("aria-label", `Remove ${email}`);
        rmBtn.addEventListener("click", () => {
          emails.splice(idx, 1);
          render();
          scheduleLookup();
          input.focus();
        });

        chip.appendChild(label);
        chip.appendChild(rmBtn);
        box.insertBefore(chip, input);
      });
    };

    const addSingleEmail = (rawEmail) => {
      const clean = (rawEmail || "").trim().toLowerCase();
      if (!clean) return false;
      if (!isLikelyEmail(clean)) {
        showInlineError("Please enter a real, valid email address");
        return false;
      }
      if (rejectedEmails.has(clean)) {
        showInlineError(rejectedEmails.get(clean));
        return false;
      }
      if (!emails.includes(clean)) {
        emails.push(clean);
      }
      showInlineError("");
      render();
      return true;
    };

    const addFromText = (rawText) => {
      if (!rawText) return true;
      const tokens = rawText.split(/[,;\s]+/).filter((t) => t.trim().length > 0);
      let allOk = true;
      tokens.forEach((t) => {
        if (!addSingleEmail(t)) {
          allOk = false;
        }
      });
      return allOk;
    };

    box?.addEventListener("click", () => input?.focus());

    input?.addEventListener("input", () => {
      showInlineError("");
      scheduleLookup();
    });

    input?.addEventListener("keydown", (e) => {
      if (e.key === "Enter" || e.key === ",") {
        e.preventDefault();
        if (addFromText(input.value)) {
          input.value = "";
          clearSuggestions();
        }
      } else if (e.key === "Backspace" && !input.value && emails.length > 0) {
        emails.pop();
        render();
        scheduleLookup();
      }
    });

    input?.addEventListener("paste", (e) => {
      const text = e.clipboardData?.getData("text");
      if (text && /[,;\s]/.test(text)) {
        e.preventDefault();
        addFromText(text);
        clearSuggestions();
      }
    });

    return {
      getEmails: () => {
        if (input && input.value.trim()) {
          if (!addFromText(input.value)) {
            return null;
          }
          input.value = "";
          clearSuggestions();
        }
        return [...emails];
      },
      reset: () => {
        emails = [];
        rejectedEmails.clear();
        clearTimeout(debounceTimer);
        if (input) input.value = "";
        showInlineError("");
        render();
        clearSuggestions();
      },
      focus: () => input?.focus()
    };
  };

  if (!isTeacherOrOwner) {
    return;
  }

  // 1. Row & Bulk Dropdown Menus
  const bulkActionsBtn = document.getElementById("bulk-actions-btn");
  const bulkActionsMenu = document.getElementById("bulk-actions-menu");

  const closeAllMenus = () => {
    document.querySelectorAll(".person-row-dropdown").forEach((menu) => menu.classList.add("hidden"));
    document.querySelectorAll(".row-menu-btn, #bulk-actions-btn").forEach((btn) => btn.setAttribute("aria-expanded", "false"));
  };

  document.addEventListener("click", (e) => {
    const rowMenuBtn = e.target.closest(".row-menu-btn");
    if (rowMenuBtn) {
      e.stopPropagation();
      const menu = rowMenuBtn.nextElementSibling;
      const wasHidden = menu?.classList.contains("hidden");
      closeAllMenus();
      if (wasHidden && menu) {
        menu.classList.remove("hidden");
        rowMenuBtn.setAttribute("aria-expanded", "true");
      }
      return;
    }

    if (e.target.closest("#bulk-actions-btn")) {
      e.stopPropagation();
      if (bulkActionsBtn?.disabled) return;
      const wasHidden = bulkActionsMenu?.classList.contains("hidden");
      closeAllMenus();
      if (wasHidden && bulkActionsMenu) {
        bulkActionsMenu.classList.remove("hidden");
        bulkActionsBtn.setAttribute("aria-expanded", "true");
      }
      return;
    }

    if (!e.target.closest(".person-row-dropdown")) {
      closeAllMenus();
    }
  });

  // 2. Student Checkboxes & Bulk Actions
  const selectAllCb = document.getElementById("select-all-students-cb");
  const getStudentCheckboxes = () => Array.from(document.querySelectorAll(".student-row-cb"));
  const getCheckedStudentCheckboxes = () => getStudentCheckboxes().filter((cb) => cb.checked);

  const syncBulkState = () => {
    const all = getStudentCheckboxes();
    const checked = getCheckedStudentCheckboxes();
    if (selectAllCb) {
      selectAllCb.checked = all.length > 0 && checked.length === all.length;
    }
    if (bulkActionsBtn) {
      bulkActionsBtn.disabled = checked.length === 0;
    }
  };

  selectAllCb?.addEventListener("change", () => {
    const checked = selectAllCb.checked;
    getStudentCheckboxes().forEach((cb) => { cb.checked = checked; });
    syncBulkState();
  });

  container.addEventListener("change", (e) => {
    if (e.target.classList.contains("student-row-cb")) {
      syncBulkState();
    }
  });

  const postPeopleAction = async (endpoint, params) => {
    const body = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (Array.isArray(v)) {
        v.forEach((item) => body.append(k, String(item)));
      } else if (v !== undefined && v !== null) {
        body.append(k, String(v));
      }
    });

    const res = await fetch(`${CONTEXT_PATH}${endpoint}`, {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
      body: body.toString()
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Action failed");
    return data;
  };

  // Bulk Email
  document.getElementById("bulk-email-btn")?.addEventListener("click", () => {
    const emails = getCheckedStudentCheckboxes().map((cb) => cb.dataset.email).filter(Boolean);
    closeAllMenus();
    if (emails.length > 0) {
      window.location.href = `mailto:?bcc=${encodeURIComponent(emails.join(","))}`;
    }
  });

  // Bulk Mute / Unmute / Remove
  document.getElementById("bulk-mute-btn")?.addEventListener("click", async () => {
    const ids = getCheckedStudentCheckboxes().map((cb) => cb.value);
    closeAllMenus();
    if (ids.length === 0) return;
    try {
      await postPeopleAction("/classroom/api/people/mute", { classroomId, memberIds: ids, muted: true });
      window.location.reload();
    } catch (err) {
      aceToast(err.message, "error");
    }
  });

  document.getElementById("bulk-unmute-btn")?.addEventListener("click", async () => {
    const ids = getCheckedStudentCheckboxes().map((cb) => cb.value);
    closeAllMenus();
    if (ids.length === 0) return;
    try {
      await postPeopleAction("/classroom/api/people/mute", { classroomId, memberIds: ids, muted: false });
      window.location.reload();
    } catch (err) {
      aceToast(err.message, "error");
    }
  });

  document.getElementById("bulk-remove-btn")?.addEventListener("click", async () => {
    const ids = getCheckedStudentCheckboxes().map((cb) => cb.value);
    closeAllMenus();
    if (ids.length === 0) return;
    const confirmed = await aceConfirm({
      title: "Remove students?",
      message: `Remove ${ids.length} selected student(s) from this class?`,
      confirmText: "Remove",
      variant: "danger"
    });
    if (!confirmed) return;
    try {
      await postPeopleAction("/classroom/api/people/remove", { classroomId, memberIds: ids });
      window.location.reload();
    } catch (err) {
      aceToast(err.message, "error");
    }
  });

  // 3. Single Row Actions (Mute, Remove, Make Owner, Leave Class, Resend/Cancel Invite)
  container.addEventListener("click", async (e) => {
    const muteBtn = e.target.closest(".toggle-mute-btn");
    if (muteBtn) {
      closeAllMenus();
      const memberId = muteBtn.dataset.memberId;
      const currentlyMuted = muteBtn.dataset.muted === "true";
      try {
        await postPeopleAction("/classroom/api/people/mute", { classroomId, memberId, muted: !currentlyMuted });
        window.location.reload();
      } catch (err) {
        aceToast(err.message, "error");
      }
      return;
    }

    const removeBtn = e.target.closest(".remove-member-btn");
    if (removeBtn) {
      closeAllMenus();
      const memberId = removeBtn.dataset.memberId;
      const name = removeBtn.dataset.name || "this member";
      const confirmed = await aceConfirm({
        title: "Remove member?",
        message: `Remove ${name} from this class?`,
        confirmText: "Remove",
        variant: "danger"
      });
      if (!confirmed) return;
      try {
        await postPeopleAction("/classroom/api/people/remove", { classroomId, memberId });
        window.location.reload();
      } catch (err) {
        aceToast(err.message, "error");
      }
      return;
    }

    const makeOwnerBtn = e.target.closest(".make-owner-btn");
    if (makeOwnerBtn) {
      closeAllMenus();
      const memberId = makeOwnerBtn.dataset.memberId;
      const name = makeOwnerBtn.dataset.name || "this co-teacher";
      const confirmed = await aceConfirm({
        title: "Transfer class ownership?",
        message: `Transfer class ownership to ${name}? You will become a Co-teacher.`,
        confirmText: "Make owner",
        variant: "primary"
      });
      if (!confirmed) return;
      try {
        await postPeopleAction("/classroom/api/people/make-owner", { classroomId, memberId });
        window.location.reload();
      } catch (err) {
        aceToast(err.message, "error");
      }
      return;
    }

    const leaveBtn = e.target.closest(".leave-class-btn");
    if (leaveBtn) {
      closeAllMenus();
      const confirmed = await aceConfirm({
        title: "Leave class?",
        message: "Are you sure you want to leave this class? You will no longer have teacher access.",
        confirmText: "Leave class",
        variant: "danger"
      });
      if (!confirmed) return;
      try {
        await postPeopleAction("/classroom/api/people/leave", { classroomId });
        window.location.href = `${CONTEXT_PATH}/dashboard`;
      } catch (err) {
        aceToast(err.message, "error");
      }
      return;
    }

    const resendBtn = e.target.closest(".resend-invite-btn");
    if (resendBtn) {
      closeAllMenus();
      const invitationId = resendBtn.dataset.invitationId;
      resendBtn.disabled = true;
      try {
        await postPeopleAction("/classroom/api/people/resend-invite", { classroomId, invitationId });
        aceToast("Invitation email resent.", "success");
        setTimeout(() => window.location.reload(), 650);
      } catch (err) {
        aceToast(err.message, "error");
        resendBtn.disabled = false;
      }
      return;
    }

    const revokeBtn = e.target.closest(".revoke-invite-btn");
    if (revokeBtn) {
      closeAllMenus();
      const invitationId = revokeBtn.dataset.invitationId;
      const confirmed = await aceConfirm({
        title: "Cancel invitation?",
        message: "Cancel this pending invitation? The invitation link will no longer work.",
        confirmText: "Cancel invite",
        variant: "danger"
      });
      if (!confirmed) return;
      try {
        await postPeopleAction("/classroom/api/people/invitations/revoke", { classroomId, invitationId });
        window.location.reload();
      } catch (err) {
        aceToast(err.message, "error");
      }
    }
  });

  // 4. Invite Teachers Modal
  const inviteTeachersModal = document.getElementById("invite-teachers-modal");
  const teachersChips = initEmailChipController("invite-teachers-chips", "invite-teachers-input", "invite-teachers-suggestion", "invite-teachers-error");
  const inviteTeachersError = document.getElementById("invite-teachers-error");
  const submitInviteTeachersBtn = document.getElementById("submit-invite-teachers-btn");

  const openInviteTeachers = () => {
    teachersChips.reset();
    inviteTeachersError?.classList.add("hidden");
    inviteTeachersModal?.classList.remove("hidden");
    setTimeout(() => teachersChips.focus(), 40);
  };
  const closeInviteTeachers = () => inviteTeachersModal?.classList.add("hidden");

  document.getElementById("open-invite-teachers-btn")?.addEventListener("click", openInviteTeachers);
  document.getElementById("close-invite-teachers-btn")?.addEventListener("click", closeInviteTeachers);
  document.getElementById("cancel-invite-teachers-btn")?.addEventListener("click", closeInviteTeachers);
  inviteTeachersModal?.addEventListener("click", (e) => {
    if (e.target === inviteTeachersModal) closeInviteTeachers();
  });

  submitInviteTeachersBtn?.addEventListener("click", async () => {
    const emails = teachersChips.getEmails();
    if (emails === null) return;
    if (emails.length === 0) {
      if (inviteTeachersError) {
        inviteTeachersError.textContent = "Please enter at least one email address.";
        inviteTeachersError.classList.remove("hidden");
      }
      return;
    }
    inviteTeachersError?.classList.add("hidden");
    submitInviteTeachersBtn.disabled = true;
    submitInviteTeachersBtn.innerHTML = '<span class="btn-spinner" aria-hidden="true"></span>Sending...';
    try {
      const data = await postPeopleAction("/classroom/api/people/invite-teachers", { classroomId, emails });
      if (data.skippedMessages && data.skippedMessages.length > 0) {
        aceToast(`Sent ${data.invitedCount} invitation(s). Skipped: ${data.skippedMessages.join(", ")}`, "info");
        setTimeout(() => window.location.reload(), 900);
        return;
      }
      window.location.reload();
    } catch (err) {
      if (inviteTeachersError) {
        inviteTeachersError.textContent = err.message;
        inviteTeachersError.classList.remove("hidden");
      }
      submitInviteTeachersBtn.disabled = false;
      submitInviteTeachersBtn.textContent = "Invite";
    }
  });

  // 5. Invite Students Modal
  const inviteStudentsModal = document.getElementById("invite-students-modal");
  const studentsChips = initEmailChipController("invite-students-chips", "invite-students-input", "invite-students-suggestion", "invite-students-error");
  const inviteStudentsError = document.getElementById("invite-students-error");
  const submitInviteStudentsBtn = document.getElementById("submit-invite-students-btn");
  const copyCodeBtn = document.getElementById("invite-modal-copy-code-btn");
  const copyCodeLabel = document.getElementById("invite-modal-copy-label");

  const openInviteStudents = () => {
    studentsChips.reset();
    inviteStudentsError?.classList.add("hidden");
    inviteStudentsModal?.classList.remove("hidden");
    setTimeout(() => studentsChips.focus(), 40);
  };
  const closeInviteStudents = () => inviteStudentsModal?.classList.add("hidden");

  document.getElementById("open-invite-students-btn")?.addEventListener("click", openInviteStudents);
  document.getElementById("close-invite-students-btn")?.addEventListener("click", closeInviteStudents);
  document.getElementById("cancel-invite-students-btn")?.addEventListener("click", closeInviteStudents);
  inviteStudentsModal?.addEventListener("click", (e) => {
    if (e.target === inviteStudentsModal) closeInviteStudents();
  });

  copyCodeBtn?.addEventListener("click", async () => {
    const code = copyCodeBtn.dataset.code || "";
    if (!code) return;
    try {
      await navigator.clipboard.writeText(code);
      if (copyCodeLabel) {
        copyCodeLabel.textContent = "Copied!";
        setTimeout(() => { copyCodeLabel.textContent = "Copy"; }, 1800);
      }
    } catch (_) {}
  });

  submitInviteStudentsBtn?.addEventListener("click", async () => {
    const emails = studentsChips.getEmails();
    if (emails === null) return;
    if (emails.length === 0) {
      if (inviteStudentsError) {
        inviteStudentsError.textContent = "Please enter at least one email address.";
        inviteStudentsError.classList.remove("hidden");
      }
      return;
    }
    inviteStudentsError?.classList.add("hidden");
    submitInviteStudentsBtn.disabled = true;
    submitInviteStudentsBtn.innerHTML = '<span class="btn-spinner" aria-hidden="true"></span>Sending...';
    try {
      const data = await postPeopleAction("/classroom/api/people/invite-students", { classroomId, emails });
      if (data.skippedMessages && data.skippedMessages.length > 0) {
        aceToast(`Sent ${data.invitedCount} invitation(s). Skipped: ${data.skippedMessages.join(", ")}`, "info");
        setTimeout(() => window.location.reload(), 900);
        return;
      }
      window.location.reload();
    } catch (err) {
      if (inviteStudentsError) {
        inviteStudentsError.textContent = err.message;
        inviteStudentsError.classList.remove("hidden");
      }
      submitInviteStudentsBtn.disabled = false;
      submitInviteStudentsBtn.textContent = "Invite";
    }
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      closeInviteTeachers();
      closeInviteStudents();
      closeAllMenus();
    }
  });
});
