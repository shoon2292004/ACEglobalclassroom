document.addEventListener("DOMContentLoaded", function () {
  // 1. Sidebar Toggle
  const toggleBtn = document.getElementById("sidebar-toggle-btn");
  const sidebar = document.getElementById("app-sidebar");

  if (toggleBtn && sidebar) {
    toggleBtn.addEventListener("click", function () {
      const isCollapsed = sidebar.classList.toggle("collapsed");
      toggleBtn.setAttribute("aria-expanded", String(!isCollapsed));
    });
  }

  // 2. '+' Button Dropdown Menu & Account Popover Menu
  const addClassBtn = document.getElementById("add-class-btn");
  const addClassMenu = document.getElementById("add-class-menu");
  const accountMenuBtn = document.getElementById("account-menu-btn");
  const accountPopover = document.getElementById("account-popover");
  const closeAccountPopoverBtn = document.getElementById("close-account-popover-btn");

  if (addClassBtn && addClassMenu) {
    addClassBtn.addEventListener("click", function (e) {
      e.stopPropagation();
      if (accountPopover && accountMenuBtn) {
        accountPopover.classList.add("hidden");
        accountMenuBtn.setAttribute("aria-expanded", "false");
      }
      const isHidden = addClassMenu.classList.toggle("hidden");
      addClassBtn.setAttribute("aria-expanded", String(!isHidden));
    });

    // Close dropdown when clicking outside
    document.addEventListener("click", function (e) {
      if (!addClassMenu.contains(e.target) && !addClassBtn.contains(e.target)) {
        addClassMenu.classList.add("hidden");
        addClassBtn.setAttribute("aria-expanded", "false");
      }
    });
  }

  if (accountMenuBtn && accountPopover) {
    accountMenuBtn.addEventListener("click", function (e) {
      e.stopPropagation();
      if (addClassMenu && addClassBtn) {
        addClassMenu.classList.add("hidden");
        addClassBtn.setAttribute("aria-expanded", "false");
      }
      const isHidden = accountPopover.classList.toggle("hidden");
      accountMenuBtn.setAttribute("aria-expanded", String(!isHidden));
    });

    if (closeAccountPopoverBtn) {
      closeAccountPopoverBtn.addEventListener("click", function () {
        accountPopover.classList.add("hidden");
        accountMenuBtn.setAttribute("aria-expanded", "false");
      });
    }

    document.addEventListener("click", function (e) {
      if (!accountPopover.contains(e.target) && !accountMenuBtn.contains(e.target)) {
        accountPopover.classList.add("hidden");
        accountMenuBtn.setAttribute("aria-expanded", "false");
      }
    });
  }

  // 3. Open Join / Create Modals
  const openJoinBtn = document.getElementById("open-join-modal-btn");
  const openCreateBtn = document.getElementById("open-create-modal-btn");
  const joinModal = document.getElementById("join-class-modal");
  const createModal = document.getElementById("create-class-modal");

  if (openJoinBtn && joinModal) {
    openJoinBtn.addEventListener("click", function () {
      addClassMenu.classList.add("hidden");
      joinModal.classList.remove("hidden");
    });
  }

  if (openCreateBtn && createModal) {
    openCreateBtn.addEventListener("click", function () {
      addClassMenu.classList.add("hidden");
      createModal.classList.remove("hidden");
    });
  }

  // 4. Close Modals (Cancel / X button or Backdrop click)
  document.querySelectorAll(".close-modal-btn").forEach(function (btn) {
    btn.addEventListener("click", function () {
      const targetModal = document.getElementById(this.dataset.target);
      if (targetModal) targetModal.classList.add("hidden");
    });
  });

  document.querySelectorAll(".modal-backdrop").forEach(function (backdrop) {
    backdrop.addEventListener("click", function (e) {
      if (e.target === backdrop) {
        backdrop.classList.add("hidden");
      }
    });
  });
// 5. Sidebar Section Hide/Show (Teaching & Enrolled) + State Memory
  document.querySelectorAll(".toggle-section-btn").forEach(function (btn) {
    const targetId = btn.dataset.target;
    const targetContent = document.getElementById(targetId);

    if (!targetContent) return;

    // Page စဖွင့်ချိန်တွင် အရင်က ပိတ်ထားခဲ့ဖူးလျှင် ပြန်ပိတ်ပေးထားရန်
    const storageKey = "sidebar_section_collapsed_" + targetId;
    if (localStorage.getItem(storageKey) === "true") {
      targetContent.classList.add("hidden");
      btn.classList.add("collapsed");
      btn.setAttribute("aria-expanded", "false");
    }

    // Button ကို နှိပ်လိုက်ချိန်တွင် ဖွင့်/ပိတ် လုပ်ပြီး မှတ်ထားရန်
    btn.addEventListener("click", function () {
      const isHidden = targetContent.classList.toggle("hidden");
      btn.classList.toggle("collapsed", isHidden);
      btn.setAttribute("aria-expanded", String(!isHidden));
      localStorage.setItem(storageKey, String(isHidden));
    });
  });

  // 6. Top Navbar Notification Bell & Dropdown
  const bellBtn = document.getElementById("notification-bell-btn");
  const notifDropdown = document.getElementById("notification-dropdown");
  const notifList = document.getElementById("notification-list");
  const unreadDot = document.getElementById("notification-unread-dot");
  const unreadBadge = document.getElementById("notification-unread-badge");
  const sidebarBadge = document.getElementById("sidebar-notif-badge");
  const markAllBtn = document.getElementById("mark-all-read-btn");
  const basePath = window.ACE_CONTEXT_PATH || "";

  let lastSeenUnreadCount = null;
  let lastSeenLatestId = null;

  const appendHighlightedText = (parentEl, text) => {
    const str = String(text || "");
    const parts = str.split(/(\*\*[^*]+\*\*)/g);
    parts.forEach((part) => {
      if (part.startsWith("**") && part.endsWith("**") && part.length > 4) {
        const strong = document.createElement("strong");
        strong.textContent = part.slice(2, -2);
        parentEl.appendChild(strong);
      } else if (part) {
        parentEl.appendChild(document.createTextNode(part));
      }
    });
  };
  window.aceParseBoldText = appendHighlightedText;

  const updateUnreadIndicators = (count) => {
    const num = Number(count) || 0;
    if (unreadDot) unreadDot.classList.toggle("hidden", num <= 0);
    if (unreadBadge) {
      unreadBadge.textContent = num > 99 ? "99+" : String(num);
      unreadBadge.classList.toggle("hidden", num <= 0);
    }
    if (sidebarBadge) {
      sidebarBadge.textContent = num > 99 ? "99+" : String(num);
      sidebarBadge.classList.toggle("hidden", num <= 0);
    }
    if (markAllBtn && num <= 0) {
      markAllBtn.classList.add("hidden");
    }
  };
  window.aceUpdateUnreadIndicators = updateUnreadIndicators;

  const showDesktopNotificationToast = (item) => {
    if (!item) return;
    document.querySelectorAll(".ace-desktop-notif-toast").forEach((el) => el.remove());

    const popup = document.createElement("div");
    popup.className = "ace-desktop-notif-toast";
    popup.setAttribute("role", "status");

    const head = document.createElement("div");
    head.className = "ace-desktop-notif-head";

    const kicker = document.createElement("span");
    kicker.className = "ace-desktop-notif-kicker";
    kicker.textContent = "New Notification";

    const time = document.createElement("span");
    time.className = "notification-item-time";
    time.textContent = item.relativeTime || "Just now";

    head.appendChild(kicker);
    head.appendChild(time);

    const title = document.createElement("div");
    title.className = "ace-desktop-notif-title";
    title.textContent = item.title || "ACE Global Classroom";

    const msg = document.createElement("div");
    msg.className = "ace-desktop-notif-msg";
    appendHighlightedText(msg, item.message || "");

    popup.appendChild(head);
    popup.appendChild(title);
    if (item.message) popup.appendChild(msg);

    popup.addEventListener("click", async () => {
      try {
        if (item.id) {
          await fetch(`${basePath}/notifications/${item.id}/read`, { method: "POST" });
        }
      } catch (_) {}
      const target = item.targetUrl || "/notifications";
      window.location.href = target.startsWith("/") ? `${basePath}${target}` : target;
    });

    document.body.appendChild(popup);
    requestAnimationFrame(() => popup.classList.add("is-visible"));

    setTimeout(() => {
      popup.classList.remove("is-visible");
      setTimeout(() => popup.remove(), 250);
    }, 5000);
  };

  const renderNotifTitle = (el, rawTitle) => {
    if (!el) return;
    const text = String(rawTitle || "Notification");
    el.textContent = "";
    const match = text.match(/^\[([^\]]+)\]\s*(.*)$/);
    if (match) {
      const badge = document.createElement("span");
      badge.className = "notif-class-badge";
      badge.textContent = match[1].trim();
      const rest = document.createElement("span");
      rest.className = "notif-title-text";
      rest.textContent = match[2] || "Notification";
      el.appendChild(badge);
      el.appendChild(rest);
    } else {
      el.textContent = text;
    }
  };
  window.aceRenderNotifTitle = renderNotifTitle;

  const renderNotifications = (feed) => {
    const unreadCount = Number(feed?.unreadCount) || 0;
    const items = Array.isArray(feed?.items) ? feed.items : [];
    updateUnreadIndicators(unreadCount);
    if (markAllBtn) {
      markAllBtn.classList.toggle("hidden", unreadCount <= 0 || items.length === 0);
    }
    if (!notifList) return;
    if (items.length === 0) {
      notifList.innerHTML = '<div class="notification-empty">You\'re all caught up — no notifications yet.</div>';
      return;
    }

    notifList.innerHTML = "";
    items.forEach((item) => {
      const row = document.createElement("button");
      row.type = "button";
      const isAbuseReport = String(item.notificationType || "").toUpperCase() === "REPORT_ABUSE";
      row.className = "notification-item" + (item.read ? "" : " is-unread") + (isAbuseReport ? " is-report-abuse" : "");

      const topRow = document.createElement("div");
      topRow.className = "notification-item-top";

      const titleEl = document.createElement("span");
      titleEl.className = "notification-item-title";
      renderNotifTitle(titleEl, item.title || "Notification");
      topRow.appendChild(titleEl);

      if (!item.read) {
        const dot = document.createElement("span");
        dot.className = "notification-unread-dot";
        dot.setAttribute("aria-hidden", "true");
        topRow.appendChild(dot);
      }

      const msgEl = document.createElement("span");
      msgEl.className = "notification-item-msg";
      appendHighlightedText(msgEl, item.message || "");

      const timeEl = document.createElement("span");
      timeEl.className = "notification-item-time";
      timeEl.textContent = item.relativeTime || item.createdAtFormatted || "";

      row.appendChild(topRow);
      if (item.message) row.appendChild(msgEl);
      row.appendChild(timeEl);

      row.addEventListener("click", async () => {
        try {
          if (!item.read && item.id) {
            await fetch(`${basePath}/notifications/${item.id}/read`, { method: "POST" });
          }
        } catch (_) {}
        const target = item.targetUrl || "/dashboard";
        window.location.href = target.startsWith("/") ? `${basePath}${target}` : target;
      });

      notifList.appendChild(row);
    });
  };

  const fetchNotifications = async () => {
    if (!bellBtn) return;
    try {
      const res = await fetch(`${basePath}/notifications/feed?limit=6`, { headers: { "Accept": "application/json" } });
      if (!res.ok) return;
      const data = await res.json();
      renderNotifications(data);
      lastSeenUnreadCount = Number(data?.unreadCount) || 0;
      const items = Array.isArray(data?.items) ? data.items : [];
      if (items.length > 0 && items[0]?.id) {
        lastSeenLatestId = items[0].id;
      }
    } catch (_) {}
  };
  window.aceRefreshNotifications = fetchNotifications;

  const pollUnreadSummary = async () => {
    if (!bellBtn) return;
    try {
      const res = await fetch(`${basePath}/api/notifications/unread-count`, { headers: { "Accept": "application/json" } });
      if (!res.ok) return;
      const summary = await res.json();
      const newUnread = Number(summary?.unreadCount) || 0;
      const latest = summary?.latestNotification || null;
      const latestId = latest?.id || null;

      updateUnreadIndicators(newUnread);

      const hasNewArrival =
        lastSeenUnreadCount !== null &&
        ((newUnread > lastSeenUnreadCount) || (latestId && lastSeenLatestId && latestId > lastSeenLatestId));

      if (hasNewArrival && latest && !latest.read) {
        bellBtn.classList.remove("is-ringing");
        void bellBtn.offsetWidth;
        bellBtn.classList.add("is-ringing");
        setTimeout(() => bellBtn.classList.remove("is-ringing"), 900);
        showDesktopNotificationToast(latest);
        if (!notifDropdown?.classList.contains("hidden")) {
          fetchNotifications();
        }
      }

      lastSeenUnreadCount = newUnread;
      if (latestId) lastSeenLatestId = latestId;
    } catch (_) {}
  };

  if (bellBtn && notifDropdown) {
    fetchNotifications();
    setInterval(pollUnreadSummary, 15000);

    bellBtn.addEventListener("click", (e) => {
      e.stopPropagation();
      if (addClassMenu && addClassBtn) {
        addClassMenu.classList.add("hidden");
        addClassBtn.setAttribute("aria-expanded", "false");
      }
      if (accountPopover && accountMenuBtn) {
        accountPopover.classList.add("hidden");
        accountMenuBtn.setAttribute("aria-expanded", "false");
      }
      const isHidden = notifDropdown.classList.toggle("hidden");
      bellBtn.setAttribute("aria-expanded", String(!isHidden));
      if (!isHidden) {
        fetchNotifications();
      }
    });

    document.addEventListener("click", (e) => {
      if (!notifDropdown.contains(e.target) && !bellBtn.contains(e.target)) {
        notifDropdown.classList.add("hidden");
        bellBtn.setAttribute("aria-expanded", "false");
      }
    });

    markAllBtn?.addEventListener("click", async (e) => {
      e.stopPropagation();
      try {
        const res = await fetch(`${basePath}/notifications/read-all`, { method: "POST" });
        if (res.ok) {
          await fetchNotifications();
          window.aceToast?.("All notifications marked as read", "success");
        }
      } catch (_) {}
    });
  }
});

/* =========================================
   Global ACE Toast & Confirm Modal Helpers
   ========================================= */
window.aceToast = function (message, type) {
  if (!message) return;
  let container = document.getElementById("ace-toast-container");
  if (!container) {
    container = document.createElement("div");
    container.id = "ace-toast-container";
    container.className = "ace-toast-container";
    container.setAttribute("aria-live", "polite");
    document.body.appendChild(container);
  }

  const toast = document.createElement("div");
  const variant = type === "error" ? "is-error" : (type === "success" ? "is-success" : "is-info");
  toast.className = "ace-toast " + variant;

  const dot = document.createElement("span");
  dot.className = "ace-toast-dot";
  dot.setAttribute("aria-hidden", "true");

  const text = document.createElement("span");
  text.textContent = String(message);

  toast.appendChild(dot);
  toast.appendChild(text);
  container.appendChild(toast);

  requestAnimationFrame(function () {
    toast.classList.add("is-visible");
  });

  setTimeout(function () {
    toast.classList.remove("is-visible");
    setTimeout(function () {
      toast.remove();
    }, 200);
  }, 3200);
};

window.aceConfirm = function (options) {
  const opts = options || {};
  const title = opts.title || "Confirm action";
  const message = opts.message || "";
  const confirmText = opts.confirmText || "Confirm";
  const cancelText = opts.cancelText || "Cancel";
  const variant = opts.variant === "danger" ? "danger" : "primary";

  return new Promise(function (resolve) {
    const backdrop = document.createElement("div");
    backdrop.className = "ace-confirm-backdrop";
    backdrop.setAttribute("role", "dialog");
    backdrop.setAttribute("aria-modal", "true");

    const card = document.createElement("div");
    card.className = "ace-confirm-card";

    const titleEl = document.createElement("h3");
    titleEl.className = "ace-confirm-title";
    titleEl.textContent = title;

    const msgEl = document.createElement("p");
    msgEl.className = "ace-confirm-message";
    msgEl.textContent = message;

    const actions = document.createElement("div");
    actions.className = "ace-confirm-actions";

    const cancelBtn = document.createElement("button");
    cancelBtn.type = "button";
    cancelBtn.className = "ace-confirm-cancel-btn";
    cancelBtn.textContent = cancelText;

    const okBtn = document.createElement("button");
    okBtn.type = "button";
    okBtn.className = "ace-confirm-ok-btn" + (variant === "danger" ? " is-danger" : "");
    okBtn.textContent = confirmText;

    const cleanup = function (result) {
      document.removeEventListener("keydown", onKeyDown);
      backdrop.remove();
      resolve(result);
    };

    const onKeyDown = function (e) {
      if (e.key === "Escape") {
        cleanup(false);
      }
    };

    cancelBtn.addEventListener("click", function () { cleanup(false); });
    okBtn.addEventListener("click", function () { cleanup(true); });
    backdrop.addEventListener("click", function (e) {
      if (e.target === backdrop) cleanup(false);
    });
    document.addEventListener("keydown", onKeyDown);

    actions.appendChild(cancelBtn);
    actions.appendChild(okBtn);
    card.appendChild(titleEl);
    card.appendChild(msgEl);
    card.appendChild(actions);
    backdrop.appendChild(card);
    document.body.appendChild(backdrop);

    okBtn.focus();
  });
};