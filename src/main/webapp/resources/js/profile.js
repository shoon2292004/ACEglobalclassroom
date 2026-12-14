document.addEventListener("DOMContentLoaded", () => {
  const container = document.querySelector(".profile-container");
  if (!container) return;

  let activeTimezone = container.dataset.timezone || "Asia/Yangon";
  const clockEl = document.getElementById("timezone-live-clock");
  const zoneLabelEl = document.getElementById("timezone-live-label");

  const updateLiveClock = () => {
    if (!clockEl) return;
    try {
      const now = new Date();
      clockEl.textContent = now.toLocaleTimeString([], {
        timeZone: activeTimezone,
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit"
      });
    } catch (_) {
      clockEl.textContent = new Date().toLocaleTimeString();
    }
    if (zoneLabelEl) zoneLabelEl.textContent = activeTimezone;
  };
  updateLiveClock();
  setInterval(updateLiveClock, 1000);

  const toggleEditMode = (field, editing) => {
    const row = container.querySelector(`.profile-field-row[data-field="${field}"]`);
    if (!row) return;
    row.querySelector(".profile-field-view")?.classList.toggle("hidden", editing);
    row.querySelector(".profile-field-edit")?.classList.toggle("hidden", !editing);
  };

  container.querySelectorAll("[data-edit-field]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const field = btn.dataset.editField;
      toggleEditMode(field, true);
      document.getElementById(`input-${field}`)?.focus();
    });
  });

  container.querySelectorAll("[data-cancel-field]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const field = btn.dataset.cancelField;
      toggleEditMode(field, false);
    });
  });

  document.getElementById("detect-timezone-btn")?.addEventListener("click", () => {
    try {
      const detected = Intl.DateTimeFormat().resolvedOptions().timeZone;
      const select = document.getElementById("input-timezone");
      if (!detected || !select) return;
      let exists = Array.from(select.options).some((opt) => opt.value === detected);
      if (!exists) {
        const opt = document.createElement("option");
        opt.value = detected;
        opt.textContent = detected;
        select.appendChild(opt);
      }
      select.value = detected;
      window.aceToast?.(`Detected timezone: ${detected}`, "info");
    } catch (_) {
      window.aceToast?.("Could not detect browser timezone.", "error");
    }
  });

  container.querySelectorAll("[data-save-field]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const field = btn.dataset.saveField;
      const input = document.getElementById(`input-${field}`);
      if (!input) return;

      btn.disabled = true;
      try {
        const body = new URLSearchParams({ field, value: input.value });
        const res = await fetch(`${CONTEXT_PATH}/profile/update-field`, {
          method: "POST",
          headers: {
            "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
            "Accept": "application/json"
          },
          body: body.toString()
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || "Failed to update profile.");

        const viewEl = document.getElementById(`view-${field}`);
        if (field === "fullName") {
          if (viewEl) viewEl.textContent = data.fullName;
          const summaryName = document.getElementById("profile-summary-name");
          const summaryAvatar = document.getElementById("profile-summary-avatar");
          if (summaryName) summaryName.textContent = data.fullName;
          if (summaryAvatar && data.initials) summaryAvatar.textContent = data.initials;
        } else if (field === "bio") {
          if (viewEl) {
            viewEl.textContent = data.bio || "Add a short bio...";
            viewEl.classList.toggle("is-empty", !data.bio);
          }
        } else if (field === "phone") {
          if (viewEl) {
            viewEl.textContent = data.phone || "Not provided";
            viewEl.classList.toggle("is-empty", !data.phone);
          }
        } else if (field === "timezone") {
          if (viewEl) viewEl.textContent = data.timezone;
          activeTimezone = data.timezone;
          updateLiveClock();
          const footerTz = document.querySelector(".timezone-pill span");
          if (footerTz) footerTz.textContent = data.timezone;
        }

        toggleEditMode(field, false);
        window.aceToast?.("Saved successfully", "success");
      } catch (err) {
        window.aceToast?.(err.message || "Unable to update field.", "error");
      } finally {
        btn.disabled = false;
      }
    });
  });

  // Auto-saving Deadline Reminder Toggles
  const prefCheckboxes = container.querySelectorAll(".pref-toggle-cb");
  prefCheckboxes.forEach((cb) => {
    cb.addEventListener("change", async () => {
      const body = new URLSearchParams({
        notify24h: String(document.getElementById("pref-notify24h")?.checked ?? true),
        notify2h: String(document.getElementById("pref-notify2h")?.checked ?? true),
        notify1h: String(document.getElementById("pref-notify1h")?.checked ?? true),
        notifyOverdue: String(document.getElementById("pref-notifyOverdue")?.checked ?? true)
      });
      try {
        const res = await fetch(`${CONTEXT_PATH}/profile/preferences/notifications`, {
          method: "POST",
          headers: {
            "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
            "Accept": "application/json"
          },
          body: body.toString()
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || "Failed to save preference.");
        window.aceToast?.("Reminder preference saved", "success");
      } catch (err) {
        cb.checked = !cb.checked;
        window.aceToast?.(err.message || "Failed to save preference.", "error");
      }
    });
  });

  // Security & Password Accordion Toggle
  const pwAccordionBtn = document.getElementById("toggle-password-accordion-btn");
  const pwAccordionBody = document.getElementById("password-accordion-body");
  const setPasswordAccordionOpen = (open) => {
    if (!pwAccordionBtn || !pwAccordionBody) return;
    pwAccordionBtn.setAttribute("aria-expanded", String(open));
    pwAccordionBody.classList.toggle("hidden", !open);
  };
  pwAccordionBtn?.addEventListener("click", () => {
    const isExpanded = pwAccordionBtn.getAttribute("aria-expanded") === "true";
    setPasswordAccordionOpen(!isExpanded);
  });

  // Password show/hide toggles
  container.querySelectorAll(".pw-eye-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      const target = document.getElementById(btn.dataset.target);
      if (!target) return;
      const isPassword = target.type === "password";
      target.type = isPassword ? "text" : "password";
      btn.textContent = isPassword ? "Hide" : "Show";
    });
  });

  // Change Password submit
  const pwForm = document.getElementById("change-password-form");
  const savePwBtn = document.getElementById("save-password-btn");
  pwForm?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const currentPassword = document.getElementById("current-password")?.value || "";
    const newPassword = document.getElementById("new-password")?.value || "";
    const confirmPassword = document.getElementById("confirm-password")?.value || "";

    if (newPassword.length < 8) {
      setPasswordAccordionOpen(true);
      window.aceToast?.("New password must be at least 8 characters.", "error");
      return;
    }
    if (newPassword !== confirmPassword) {
      setPasswordAccordionOpen(true);
      window.aceToast?.("New password and confirmation do not match.", "error");
      return;
    }

    if (savePwBtn) savePwBtn.disabled = true;
    try {
      const body = new URLSearchParams({ currentPassword, newPassword, confirmPassword });
      const res = await fetch(`${CONTEXT_PATH}/profile/change-password`, {
        method: "POST",
        headers: {
          "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
          "Accept": "application/json"
        },
        body: body.toString()
      });
      const data = await res.json();
      if (!res.ok || !data.success) throw new Error(data.message || "Failed to update password.");
      pwForm.reset();
      setPasswordAccordionOpen(false);
      window.aceToast?.("Password updated successfully", "success");
    } catch (err) {
      setPasswordAccordionOpen(true);
      window.aceToast?.(err.message || "Failed to update password.", "error");
    } finally {
      if (savePwBtn) savePwBtn.disabled = false;
    }
  });
});
