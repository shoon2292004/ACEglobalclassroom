document.addEventListener("DOMContentLoaded", () => {
  const container = document.querySelector(".notif-center-container");
  if (!container) return;

  const listEl = document.getElementById("notif-center-list");
  const reportSectionEl = document.getElementById("report-abuse-owner-section");
  const reportListEl = document.getElementById("report-abuse-list");
  const emptyCard = document.getElementById("notif-empty-state");
  const emptyText = document.getElementById("notif-empty-text");
  const subtitleEl = document.getElementById("notif-page-subtitle");
  const tabUnreadCount = document.getElementById("tab-unread-count");
  const tabReportAbuseCount = document.getElementById("tab-report-abuse-count");
  const markAllBtn = document.getElementById("page-mark-all-read-btn");
  const clearReadBtn = document.getElementById("page-clear-read-btn");
  const clearAllBtn = document.getElementById("page-clear-all-btn");

  let activeFilter = "all";

  // Parse [ClassName] badge and **bold** markers safely inside server-rendered notifications
  document.querySelectorAll(".notif-row-title[data-raw-title]").forEach((h) => {
    const rawTitle = h.dataset.rawTitle || "";
    if (window.aceRenderNotifTitle) {
      window.aceRenderNotifTitle(h, rawTitle);
    }
  });
  document.querySelectorAll(".notif-row-msg[data-raw-msg]").forEach((p) => {
    const raw = p.dataset.rawMsg || "";
    if (window.aceParseBoldText) {
      p.textContent = "";
      window.aceParseBoldText(p, raw);
    }
  });

  const syncCountsAndEmptyState = () => {
    const cards = Array.from(document.querySelectorAll(".notif-row-card"));
    const unreadCards = cards.filter((c) => c.dataset.read !== "true");
    const unreadCount = unreadCards.length;
    const reportCards = cards.filter((c) => (c.dataset.type || "").toUpperCase() === "REPORT_ABUSE");

    let visibleCount = 0;
    let visibleReportCount = 0;
    let visibleRegularCount = 0;
    cards.forEach((card) => {
      const isReport = (card.dataset.type || "").toUpperCase() === "REPORT_ABUSE";
      let show = true;
      if (activeFilter === "unread") {
        show = card.dataset.read !== "true";
      } else if (activeFilter === "report_abuse") {
        show = isReport;
      }
      card.classList.toggle("hidden", !show);
      if (show) {
        visibleCount++;
        if (isReport) visibleReportCount++;
        else visibleRegularCount++;
      }
    });

    if (reportSectionEl) {
      reportSectionEl.classList.toggle("hidden", visibleReportCount === 0);
    }
    if (listEl) {
      listEl.classList.toggle("hidden", activeFilter === "report_abuse" || visibleRegularCount === 0);
    }

    if (subtitleEl) {
      subtitleEl.textContent = unreadCount > 0
        ? `${unreadCount} unread notification${unreadCount === 1 ? "" : "s"}`
        : "You're all caught up";
    }
    if (tabUnreadCount) {
      tabUnreadCount.textContent = String(unreadCount);
      tabUnreadCount.classList.toggle("hidden", unreadCount === 0);
    }
    if (tabReportAbuseCount) {
      tabReportAbuseCount.textContent = String(reportCards.length);
      tabReportAbuseCount.classList.toggle("hidden", reportCards.length === 0);
    }
    if (markAllBtn) markAllBtn.classList.toggle("hidden", unreadCount === 0);
    if (clearReadBtn) clearReadBtn.classList.toggle("hidden", cards.length === 0);
    if (clearAllBtn) clearAllBtn.classList.toggle("hidden", cards.length === 0);

    if (emptyCard && emptyText) {
      emptyCard.classList.toggle("hidden", visibleCount > 0);
      if (activeFilter === "unread") {
        emptyText.textContent = "No unread notifications.";
      } else if (activeFilter === "report_abuse") {
        emptyText.textContent = "No abuse reports to review.";
      } else {
        emptyText.textContent = "You're all caught up — no notifications yet.";
      }
    }

    window.aceUpdateUnreadIndicators?.(unreadCount);
  };

  document.querySelectorAll(".notif-filter-tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      activeFilter = tab.dataset.filter || "all";
      document.querySelectorAll(".notif-filter-tab").forEach((t) => t.classList.toggle("active", t === tab));
      syncCountsAndEmptyState();
    });
  });

  const detailModal = document.getElementById("notif-detail-modal");
  const detailTitle = document.getElementById("notif-detail-title");
  const detailMessage = document.getElementById("notif-detail-message");
  const detailTime = document.getElementById("notif-detail-time");

  const closeDetailModal = () => detailModal?.classList.add("hidden");
  document.getElementById("close-notif-detail-btn")?.addEventListener("click", closeDetailModal);
  document.getElementById("cancel-notif-detail-btn")?.addEventListener("click", closeDetailModal);
  detailModal?.addEventListener("click", (e) => {
    if (e.target === detailModal) closeDetailModal();
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && detailModal && !detailModal.classList.contains("hidden")) {
      closeDetailModal();
    }
  });

  const openDetailModal = (card) => {
    if (!detailModal || !card) return;
    if (detailTitle) detailTitle.textContent = card.dataset.title || "Notification";
    if (detailTime) detailTime.textContent = card.dataset.time || "";
    if (detailMessage) {
      const rawMsg = card.querySelector(".notif-row-msg")?.dataset.rawMsg || "";
      detailMessage.textContent = "";
      if (window.aceParseBoldText) {
        window.aceParseBoldText(detailMessage, rawMsg);
      } else {
        detailMessage.textContent = rawMsg;
      }
    }
    detailModal.classList.remove("hidden");
  };

  const markCardReadInDom = (card) => {
    if (!card) return;
    const id = card.dataset.id;
    card.dataset.read = "true";
    card.classList.remove("is-unread");
    card.querySelector(".notif-row-dot")?.remove();
    const readBtn = card.querySelector(".mark-single-read-btn");
    if (readBtn) {
      readBtn.className = "notif-row-btn mark-single-unread-btn";
      readBtn.textContent = "Mark as unread";
      readBtn.dataset.id = id;
    }
  };

  const markCardUnreadInDom = (card) => {
    if (!card) return;
    const id = card.dataset.id;
    card.dataset.read = "false";
    card.classList.add("is-unread");
    const titleLine = card.querySelector(".notif-row-title-line");
    if (titleLine && !titleLine.querySelector(".notif-row-dot")) {
      const dot = document.createElement("span");
      dot.className = "notif-row-dot";
      dot.setAttribute("aria-hidden", "true");
      titleLine.insertBefore(dot, titleLine.firstChild);
    }
    const unreadBtn = card.querySelector(".mark-single-unread-btn");
    if (unreadBtn) {
      unreadBtn.className = "notif-row-btn mark-single-read-btn";
      unreadBtn.textContent = "Mark as read";
      unreadBtn.dataset.id = id;
    }
  };

  container.addEventListener("click", async (e) => {
    const reviewLink = e.target.closest(".review-reported-post-link");
    if (reviewLink) {
      e.preventDefault();
      e.stopPropagation();
      const id = reviewLink.dataset.id;
      const card = reviewLink.closest(".notif-row-card");
      const href = reviewLink.getAttribute("href");
      if (card && card.dataset.read !== "true" && id) {
        try {
          await fetch(`${CONTEXT_PATH}/notifications/${id}/read`, { method: "POST" });
        } catch (_) {}
      }
      if (href) window.location.href = href;
      return;
    }

    const markReadBtn = e.target.closest(".mark-single-read-btn");
    if (markReadBtn) {
      e.stopPropagation();
      const id = markReadBtn.dataset.id;
      const card = markReadBtn.closest(".notif-row-card");
      try {
        const res = await fetch(`${CONTEXT_PATH}/notifications/${id}/read`, { method: "POST" });
        if (!res.ok) throw new Error("Failed to mark as read.");
        markCardReadInDom(card);
        syncCountsAndEmptyState();
        window.aceRefreshNotifications?.();
      } catch (err) {
        window.aceToast?.(err.message, "error");
      }
      return;
    }

    const markUnreadBtn = e.target.closest(".mark-single-unread-btn");
    if (markUnreadBtn) {
      e.stopPropagation();
      const id = markUnreadBtn.dataset.id;
      const card = markUnreadBtn.closest(".notif-row-card");
      try {
        const res = await fetch(`${CONTEXT_PATH}/notifications/${id}/unread`, { method: "POST" });
        if (!res.ok) throw new Error("Failed to mark as unread.");
        markCardUnreadInDom(card);
        syncCountsAndEmptyState();
        window.aceRefreshNotifications?.();
      } catch (err) {
        window.aceToast?.(err.message, "error");
      }
      return;
    }

    const delBtn = e.target.closest(".delete-single-notif-btn");
    if (delBtn) {
      e.stopPropagation();
      const id = delBtn.dataset.id;
      const card = delBtn.closest(".notif-row-card");
      try {
        const res = await fetch(`${CONTEXT_PATH}/notifications/${id}/delete`, { method: "POST" });
        if (!res.ok) throw new Error("Failed to delete notification.");
        card?.remove();
        syncCountsAndEmptyState();
        window.aceRefreshNotifications?.();
        window.aceToast?.("Notification deleted", "success");
      } catch (err) {
        window.aceToast?.(err.message, "error");
      }
      return;
    }

    const card = e.target.closest(".notif-row-card");
    if (card) {
      const id = card.dataset.id;
      const isRead = card.dataset.read === "true";
      const type = (card.dataset.type || "").toUpperCase();
      const targetUrl = card.dataset.targetUrl || "/dashboard";
      if (!isRead && id) {
        try {
          await fetch(`${CONTEXT_PATH}/notifications/${id}/read`, { method: "POST" });
          markCardReadInDom(card);
          syncCountsAndEmptyState();
          window.aceRefreshNotifications?.();
        } catch (_) {}
      }
      if (type === "REMOVED_FROM_CLASS" || type === "CLASSROOM_DELETED" || !targetUrl || targetUrl === "/dashboard") {
        openDetailModal(card);
      } else {
        window.location.href = targetUrl.startsWith("/") ? `${CONTEXT_PATH}${targetUrl}` : targetUrl;
      }
    }
  });

  markAllBtn?.addEventListener("click", async () => {
    try {
      const res = await fetch(`${CONTEXT_PATH}/notifications/read-all`, { method: "POST" });
      if (!res.ok) throw new Error("Failed to mark all as read.");
      document.querySelectorAll(".notif-row-card.is-unread").forEach(markCardReadInDom);
      syncCountsAndEmptyState();
      window.aceRefreshNotifications?.();
      window.aceToast?.("All notifications marked as read", "success");
    } catch (err) {
      window.aceToast?.(err.message, "error");
    }
  });

  clearReadBtn?.addEventListener("click", async () => {
    const confirmed = await window.aceConfirm?.({
      title: "Clear read history?",
      message: "Remove all notifications you have already read?",
      confirmText: "Clear read",
      variant: "primary"
    });
    if (!confirmed) return;

    try {
      const res = await fetch(`${CONTEXT_PATH}/notifications/clear-read`, { method: "POST" });
      if (!res.ok) throw new Error("Failed to clear read history.");
      document.querySelectorAll('.notif-row-card[data-read="true"]').forEach((c) => c.remove());
      syncCountsAndEmptyState();
      window.aceRefreshNotifications?.();
      window.aceToast?.("Read notifications cleared", "success");
    } catch (err) {
      window.aceToast?.(err.message, "error");
    }
  });

  clearAllBtn?.addEventListener("click", async () => {
    const confirmed = await window.aceConfirm?.({
      title: "Clear all notifications?",
      message: "Permanently delete every notification in your inbox?",
      confirmText: "Clear all",
      variant: "danger"
    });
    if (!confirmed) return;

    try {
      const res = await fetch(`${CONTEXT_PATH}/notifications/clear-all`, { method: "POST" });
      if (!res.ok) throw new Error("Failed to clear notifications.");
      document.querySelectorAll(".notif-row-card").forEach((c) => c.remove());
      syncCountsAndEmptyState();
      window.aceRefreshNotifications?.();
      window.aceToast?.("All notifications cleared", "success");
    } catch (err) {
      window.aceToast?.(err.message, "error");
    }
  });
});
