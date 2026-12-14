const CARD_ORDER_KEY = "ace_classroom_card_order";
const HIDDEN_CLASSES_KEY = "ace_hidden_class_ids";
let isShowingHidden = false;
let currentFilterRole = "all";

document.addEventListener("DOMContentLoaded", function () {
  const filterTabs = document.querySelectorAll(".filter-tab");
  const countLabel = document.getElementById("course-count-label");
  const emptyState = document.getElementById("empty-state-box");
  const grid = document.getElementById("classesGrid");

  // 1. Restore saved Drag-and-Drop card order first
  restoreCardOrder();

  // 2. Initialize 3-dots menus & Drag-and-Drop
  initCardMenus();
  initDragAndDrop();

  // 3. Filter & Hidden Sync Combined
  function refreshDashboardView() {
    const classCards = document.querySelectorAll(".class-card");
    const hiddenIds = getHiddenClassIds();
    const bar = document.getElementById("hiddenClassesBar");
    const toggleBtn = document.getElementById("toggleHiddenBtn");

    let visibleCount = 0;
    let hiddenEnrolledCount = 0;

    // Update Active Tab UI
    filterTabs.forEach((tab) => {
      tab.classList.toggle("active", tab.dataset.filter === currentFilterRole);
    });

    classCards.forEach((card) => {
      const cardRole = card.dataset.role; // "teaching" or "enrolled"
      const classId = String(card.dataset.classId);
      const isHidden = hiddenIds.includes(classId);
      const menuLabel = card.querySelector(".hide-toggle-item");

      // Update Hide / Unhide label
      if (isHidden) {
        card.classList.add("is-hidden-card");
        if (menuLabel) menuLabel.textContent = "Unhide";
        if (cardRole === "enrolled") hiddenEnrolledCount++;
      } else {
        card.classList.remove("is-hidden-card");
        if (menuLabel) menuLabel.textContent = "Hide";
      }

      // Check Tab Filter
      const matchesTab = currentFilterRole === "all" || cardRole === currentFilterRole;

      if (!matchesTab) {
        card.style.display = "none";
      } else if (isHidden && !isShowingHidden) {
        card.style.display = "none";
      } else {
        card.style.display = "flex";
        if (!isHidden) visibleCount++;
      }
    });

    // Toggle "showing-hidden" grid class
    if (grid) {
      grid.classList.toggle("showing-hidden", isShowingHidden);
    }

    // Show/Hide bottom "Show hidden classes (X)" pill button
    if (bar && toggleBtn) {
      if (hiddenEnrolledCount > 0 && currentFilterRole !== "teaching") {
        bar.style.display = "block";
        toggleBtn.textContent = isShowingHidden
          ? `Hide hidden classes (${hiddenEnrolledCount})`
          : `Show hidden classes (${hiddenEnrolledCount})`;
      } else {
        bar.style.display = "none";
        if (hiddenEnrolledCount === 0) isShowingHidden = false;
      }
    }

    // Update Course Count Subtitle
    if (countLabel) {
      let labelText = "active courses";
      if (currentFilterRole === "teaching") labelText = "teaching courses";
      if (currentFilterRole === "enrolled") labelText = "enrolled courses";
      countLabel.textContent = visibleCount + " " + labelText + " · Fall 2026";
    }

    // Show Empty Message if 0 visible cards
    if (emptyState) {
      const hasShownHidden = isShowingHidden && hiddenEnrolledCount > 0 && currentFilterRole !== "teaching";
      emptyState.style.display = (visibleCount === 0 && !hasShownHidden) ? "block" : "none";
    }
  }

  // Expose refresh globally for onclick handlers
  window.refreshDashboardView = refreshDashboardView;

  // Click Events for Top Filter Tabs
  filterTabs.forEach((tab) => {
    tab.addEventListener("click", function () {
      currentFilterRole = this.dataset.filter;
      refreshDashboardView();
    });
  });

  // Click Events for Sidebar Section Buttons (TEACHING / ENROLLED)
  const sidebarFilterBtns = document.querySelectorAll("[data-sidebar-filter]");
  sidebarFilterBtns.forEach((btn) => {
    btn.addEventListener("click", function () {
      currentFilterRole = this.dataset.sidebarFilter;
      refreshDashboardView();
    });
  });

  // Make entire Class Card clickable to open Stream page (ignore buttons/links/menus)
  document.querySelectorAll(".class-card").forEach((card) => {
    card.addEventListener("click", function (e) {
      if (e.target.closest("a, button, .card-menu-wrapper")) {
        return;
      }
      const titleLink = card.querySelector(".card-title");
      if (titleLink && titleLink.href) {
        window.location.href = titleLink.href;
      }
    });
  });

  // Initial render sync
  refreshDashboardView();
});

/* =========================================
   3-Dots Menu Toggle
   ========================================= */
function initCardMenus() {
  document.addEventListener("click", function (e) {
    const menuBtn = e.target.closest(".card-menu-btn");

    // Close all other open dropdowns
    document.querySelectorAll(".card-dropdown-menu.open").forEach((menu) => {
      if (!menuBtn || menu !== menuBtn.nextElementSibling) {
        menu.classList.remove("open");
      }
    });

    if (menuBtn) {
      e.preventDefault();
      e.stopPropagation();
      const dropdown = menuBtn.nextElementSibling;
      if (dropdown) dropdown.classList.toggle("open");
    }
  });
}

/* =========================================
   Drag and Drop Card Reordering
   ========================================= */
function initDragAndDrop() {
  const grid = document.getElementById("classesGrid");
  if (!grid) return;

  let draggedCard = null;
  const placeholder = document.createElement("div");
  placeholder.className = "card-drop-placeholder";

  grid.addEventListener("dragstart", function (e) {
    if (e.target.closest(".card-actions") || e.target.closest("a")) {
      e.preventDefault();
      return;
    }

    const card = e.target.closest(".class-card");
    if (!card) return;

    draggedCard = card;
    placeholder.style.height = `${card.offsetHeight}px`;

    setTimeout(() => {
      card.classList.add("dragging");
      grid.insertBefore(placeholder, card.nextSibling);
      card.style.display = "none";
    }, 0);
  });

  grid.addEventListener("dragover", function (e) {
    e.preventDefault();
    const targetCard = e.target.closest(".class-card");
    if (!targetCard || targetCard === draggedCard) return;

    const rect = targetCard.getBoundingClientRect();
    const midX = rect.left + rect.width / 2;

    if (e.clientX < midX) {
      grid.insertBefore(placeholder, targetCard);
    } else {
      grid.insertBefore(placeholder, targetCard.nextSibling);
    }
  });

  grid.addEventListener("dragend", function () {
    if (!draggedCard) return;

    draggedCard.style.display = "flex";
    draggedCard.classList.remove("dragging");
    grid.insertBefore(draggedCard, placeholder);
    placeholder.remove();

    const newOrder = [...grid.querySelectorAll(".class-card")].map(
      (c) => c.dataset.classId
    );
    localStorage.setItem(CARD_ORDER_KEY, JSON.stringify(newOrder));
    draggedCard = null;
  });
}

function restoreCardOrder() {
  const grid = document.getElementById("classesGrid");
  if (!grid) return;

  const savedOrder = JSON.parse(localStorage.getItem(CARD_ORDER_KEY) || "[]");
  savedOrder.forEach((id) => {
    const card = grid.querySelector(`.class-card[data-class-id="${id}"]`);
    if (card) grid.appendChild(card);
  });
}

/* =========================================
   Hide / Unhide Enrolled Classes
   ========================================= */
function getHiddenClassIds() {
  return JSON.parse(localStorage.getItem(HIDDEN_CLASSES_KEY) || "[]");
}

function toggleHideClass(classId) {
  const idStr = String(classId);
  let hiddenIds = getHiddenClassIds();

  if (hiddenIds.includes(idStr)) {
    hiddenIds = hiddenIds.filter((id) => id !== idStr);
  } else {
    hiddenIds.push(idStr);
  }

  localStorage.setItem(HIDDEN_CLASSES_KEY, JSON.stringify(hiddenIds));
  if (window.refreshDashboardView) window.refreshDashboardView();
}

function toggleShowHiddenClasses() {
  isShowingHidden = !isShowingHidden;
  if (window.refreshDashboardView) window.refreshDashboardView();
}

/* =========================================
   Card Dropdown Actions
   ========================================= */
   function copyInviteLink(classCode) {
     const basePath = typeof CONTEXT_PATH !== "undefined" ? CONTEXT_PATH : "/ACE_GlobalClassroom";
     const inviteUrl = `${window.location.origin}${basePath}/classroom/join?cjc=${encodeURIComponent(classCode)}`;
     navigator.clipboard.writeText(inviteUrl).then(() => {
       aceToast("Invite link copied to clipboard", "success");
     });
   }

function submitClassroomPost(path, params) {
  const form = document.createElement("form");
  form.method = "POST";
  form.action = path;
  Object.entries(params).forEach(([key, value]) => {
    const input = document.createElement("input");
    input.type = "hidden";
    input.name = key;
    input.value = value != null ? String(value) : "";
    form.appendChild(input);
  });
  document.body.appendChild(form);
  form.submit();
}

function closeEditClassModal() {
  const modal = document.getElementById("edit-class-modal");
  if (modal) modal.classList.add("hidden");
}

function openEditClassModal(classId) {
  const modal = document.getElementById("edit-class-modal");
  const card = document.querySelector(`.class-card[data-class-id="${classId}"]`);
  if (!modal || !card) return;

  const idInput = document.getElementById("edit-class-id");
  const nameInput = document.getElementById("edit-class-name");
  const sectionInput = document.getElementById("edit-class-section");
  const subjectInput = document.getElementById("edit-class-subject");

  if (idInput) idInput.value = classId;
  if (nameInput) nameInput.value = card.dataset.title || "";
  if (sectionInput) sectionInput.value = card.dataset.section || "";
  if (subjectInput) subjectInput.value = card.dataset.subject || "";

  document.querySelectorAll(".card-dropdown-menu.open").forEach((m) => m.classList.remove("open"));
  modal.classList.remove("hidden");
  if (nameInput) setTimeout(() => nameInput.focus(), 30);
}

document.addEventListener("DOMContentLoaded", function () {
  const modal = document.getElementById("edit-class-modal");
  document.getElementById("close-edit-class-modal-btn")?.addEventListener("click", closeEditClassModal);
  document.getElementById("cancel-edit-class-modal-btn")?.addEventListener("click", closeEditClassModal);
  modal?.addEventListener("click", function (e) {
    if (e.target === modal) closeEditClassModal();
  });
  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape" && modal && !modal.classList.contains("hidden")) {
      closeEditClassModal();
    }
  });
  document.querySelectorAll(".delete-archived-class-form").forEach(function (form) {
    form.addEventListener("submit", function (e) {
      e.preventDefault();
      aceConfirm({
        title: "Delete class permanently?",
        message: "This class and all of its posts, assignments, and grades will be permanently deleted, and all students and co-teachers will be notified.",
        confirmText: "Delete",
        variant: "danger"
      }).then(function (confirmed) {
        if (confirmed) form.submit();
      });
    });
  });
});

function copyClass(classId) {
  const basePath = typeof CONTEXT_PATH !== "undefined" ? CONTEXT_PATH : "/ACE_GlobalClassroom";
  submitClassroomPost(`${basePath}/classroom/copy`, { classroomId: classId });
}

function archiveClass(classId) {
  const basePath = typeof CONTEXT_PATH !== "undefined" ? CONTEXT_PATH : "/ACE_GlobalClassroom";
  window.location.href = `${basePath}/classroom/archive?id=${classId}`;
}

function deleteClass(classId) {
  const basePath = typeof CONTEXT_PATH !== "undefined" ? CONTEXT_PATH : "/ACE_GlobalClassroom";
  const card = document.querySelector(`.class-card[data-class-id="${classId}"]`);
  const classTitle = card?.dataset.title || "this class";
  document.querySelectorAll(".card-dropdown-menu.open").forEach((m) => m.classList.remove("open"));
  aceConfirm({
    title: "Delete classroom?",
    message: `Permanently delete "${classTitle}"? The classroom will no longer be available, and all students and co-teachers will be notified.`,
    confirmText: "Delete",
    variant: "danger"
  }).then(function (confirmed) {
    if (confirmed) {
      submitClassroomPost(`${basePath}/classroom/delete`, {
        classroomId: classId,
        returnTo: "dashboard"
      });
    }
  });
}

function unenrollClass(classId) {
  const basePath = typeof CONTEXT_PATH !== "undefined" ? CONTEXT_PATH : "/ACE_GlobalClassroom";
  aceConfirm({
    title: "Unenroll from class?",
    message: "You will be removed from this class and lose access to its stream and coursework.",
    confirmText: "Unenroll",
    variant: "danger"
  }).then(function (confirmed) {
    if (confirmed) {
      submitClassroomPost(`${basePath}/classroom/unenroll`, { classroomId: classId });
    }
  });
}