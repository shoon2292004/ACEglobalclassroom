document.addEventListener("DOMContentLoaded", () => {
  // Stream Feed Section Check
  const feedSection = document.querySelector(".stream-feed");
  if (!feedSection) return;

  const {
    classroomId,
    classroomName = "",
    teacherId,
    currentUserId,
    currentUserInitial = "U",
    isTeacherOrOwner = "false",
    isMutedStudent = "false"
  } = feedSection.dataset;

  const isTeacher = String(isTeacherOrOwner) === "true";
  const isMuted = String(isMutedStudent) === "true";

  // Highlight reported/linked post when arriving via #post-<id>
  const highlightPostFromHash = () => {
    const match = (window.location.hash || "").match(/^#post-(\d+)$/);
    if (!match) return;
    const postEl = document.getElementById(`post-${match[1]}`)
      || document.querySelector(`.post-card[data-post-id="${match[1]}"]`);
    if (!postEl) return;
    setTimeout(() => {
      postEl.scrollIntoView({ behavior: "smooth", block: "center" });
      postEl.classList.add("is-reported-highlight");
      setTimeout(() => postEl.classList.remove("is-reported-highlight"), 4500);
    }, 80);
  };
  highlightPostFromHash();
  window.addEventListener("hashchange", highlightPostFromHash);

  // 1. Hero Class Information Drawer Toggle (All Active Members)
  const heroBanner = document.getElementById("stream-hero-banner");
  const toggleInfoBtn = document.getElementById("toggle-class-info-btn");
  const classInfoDrawer = document.getElementById("class-info-drawer");

  toggleInfoBtn?.addEventListener("click", () => {
    if (!classInfoDrawer || !heroBanner) return;
    const isNowHidden = classInfoDrawer.classList.toggle("hidden");
    const isExpanded = !isNowHidden;
    heroBanner.classList.toggle("drawer-open", isExpanded);
    toggleInfoBtn.setAttribute("aria-expanded", String(isExpanded));
    const label = isExpanded ? "Hide class information" : "View class information";
    toggleInfoBtn.setAttribute("title", label);
    toggleInfoBtn.setAttribute("aria-label", label);
  });

  // 1b. Teacher/Owner Class Code Sidebar Card & Display Modal
  const classCodeCard = document.getElementById("class-code-card");
  const showClassCodePill = document.getElementById("show-class-code-pill");
  const classCodeMenuBtn = document.getElementById("class-code-menu-btn");
  const classCodeDropdown = document.getElementById("class-code-dropdown-menu");
  const menuCopyCodeBtn = document.getElementById("menu-copy-class-code-btn");
  const menuDisplayCodeBtn = document.getElementById("menu-display-class-code-btn");
  const menuResetCodeBtn = document.getElementById("menu-reset-class-code-btn");
  const menuHideCodeBtn = document.getElementById("menu-hide-class-code-btn");
  const openClassCodeModalBtn = document.getElementById("open-class-code-modal-btn");
  const classCodeCopiedToast = document.getElementById("class-code-copy-feedback");
  const classCodeCardValueEl = document.getElementById("class-code-card-value");
  const classCodeGiantTextEl = document.getElementById("class-code-giant-text");
  const classInfoCodeValueEl = document.getElementById("class-info-code-value");

  const classCodeModal = document.getElementById("class-code-display-modal");
  const classCodeModalBox = document.getElementById("class-code-modal-box");
  const closeClassCodeModalBtn = document.getElementById("close-class-code-modal-btn");
  const modalCopyCodeBtn = document.getElementById("modal-copy-class-code-btn");
  const modalCopyCodeLabel = document.getElementById("modal-copy-code-label");
  const modalFullscreenCodeBtn = document.getElementById("modal-fullscreen-class-code-btn");

  const copyRawClassCode = async (code) => {
    if (!code) return false;
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        await navigator.clipboard.writeText(code);
        return true;
      }
    } catch (_) {}
    try {
      const tmp = document.createElement("textarea");
      tmp.value = code;
      tmp.style.position = "fixed";
      tmp.style.opacity = "0";
      document.body.appendChild(tmp);
      tmp.select();
      const ok = document.execCommand("copy");
      tmp.remove();
      return ok;
    } catch (_) {
      return false;
    }
  };

  if (isTeacher && classCodeCard) {
    let currentClassCode = classCodeCard.dataset.code || "";
    const hideStorageKey = `ace_hide_class_code_${classroomId}`;

    const setClassCodeHidden = (hidden) => {
      classCodeCard.classList.toggle("hidden", hidden);
      showClassCodePill?.classList.toggle("hidden", !hidden);
      try {
        if (hidden) {
          localStorage.setItem(hideStorageKey, "true");
        } else {
          localStorage.removeItem(hideStorageKey);
        }
      } catch (_) {}
    };

    try {
      if (localStorage.getItem(hideStorageKey) === "true") {
        setClassCodeHidden(true);
      }
    } catch (_) {}

    classCodeMenuBtn?.addEventListener("click", (e) => {
      e.stopPropagation();
      const isHidden = classCodeDropdown?.classList.toggle("hidden");
      classCodeMenuBtn.setAttribute("aria-expanded", String(!isHidden));
    });

    document.addEventListener("click", (e) => {
      if (classCodeDropdown && !e.target.closest(".class-code-menu-wrapper")) {
        classCodeDropdown.classList.add("hidden");
        classCodeMenuBtn?.setAttribute("aria-expanded", "false");
      }
    });

    menuCopyCodeBtn?.addEventListener("click", async () => {
      classCodeDropdown?.classList.add("hidden");
      classCodeMenuBtn?.setAttribute("aria-expanded", "false");
      if (await copyRawClassCode(currentClassCode)) {
        if (classCodeCopiedToast) {
          classCodeCopiedToast.textContent = "Class code copied";
          classCodeCopiedToast.classList.remove("hidden");
          setTimeout(() => classCodeCopiedToast.classList.add("hidden"), 1800);
        }
      }
    });

    menuResetCodeBtn?.addEventListener("click", async () => {
      classCodeDropdown?.classList.add("hidden");
      classCodeMenuBtn?.setAttribute("aria-expanded", "false");
      menuResetCodeBtn.disabled = true;
      try {
        const body = new URLSearchParams({ classroomId });
        const res = await fetch(`${CONTEXT_PATH}/classroom/code/reset`, {
          method: "POST",
          headers: {
            "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
            "Accept": "application/json"
          },
          body: body.toString()
        });
        const data = await res.json();
        if (!res.ok || !data.success || !data.classCode) {
          throw new Error(data.message || "Failed to reset class code.");
        }
        currentClassCode = data.classCode;
        classCodeCard.dataset.code = currentClassCode;
        if (classCodeCardValueEl) classCodeCardValueEl.textContent = currentClassCode;
        if (classCodeGiantTextEl) classCodeGiantTextEl.textContent = currentClassCode;
        if (classInfoCodeValueEl) classInfoCodeValueEl.textContent = currentClassCode;
        aceToast("Class code reset", "success");
      } catch (err) {
        aceToast(err.message || "Unable to reset class code.", "error");
      } finally {
        menuResetCodeBtn.disabled = false;
      }
    });

    menuHideCodeBtn?.addEventListener("click", () => {
      classCodeDropdown?.classList.add("hidden");
      classCodeMenuBtn?.setAttribute("aria-expanded", "false");
      setClassCodeHidden(true);
    });

    showClassCodePill?.addEventListener("click", () => {
      setClassCodeHidden(false);
    });

    const openClassCodeModal = () => {
      if (!classCodeModal) return;
      classCodeDropdown?.classList.add("hidden");
      classCodeMenuBtn?.setAttribute("aria-expanded", "false");
      classCodeModalBox?.classList.remove("is-fullscreen");
      classCodeModal.classList.remove("hidden");
    };

    const closeClassCodeModal = () => {
      if (!classCodeModal) return;
      if (document.fullscreenElement) {
        document.exitFullscreen().catch(() => {});
      }
      classCodeModalBox?.classList.remove("is-fullscreen");
      classCodeModal.classList.add("hidden");
    };

    openClassCodeModalBtn?.addEventListener("click", openClassCodeModal);
    menuDisplayCodeBtn?.addEventListener("click", openClassCodeModal);
    closeClassCodeModalBtn?.addEventListener("click", closeClassCodeModal);
    classCodeModal?.addEventListener("click", (e) => {
      if (e.target === classCodeModal) closeClassCodeModal();
    });

    modalCopyCodeBtn?.addEventListener("click", async () => {
      if (await copyRawClassCode(currentClassCode)) {
        if (modalCopyCodeLabel) {
          modalCopyCodeLabel.textContent = "Copied!";
          setTimeout(() => { modalCopyCodeLabel.textContent = "Copy class code"; }, 1800);
        }
      }
    });

    modalFullscreenCodeBtn?.addEventListener("click", async () => {
      if (!classCodeModalBox) return;
      if (document.fullscreenElement) {
        try {
          await document.exitFullscreen();
        } catch (_) {}
        classCodeModalBox.classList.remove("is-fullscreen");
        return;
      }
      try {
        if (classCodeModalBox.requestFullscreen) {
          await classCodeModalBox.requestFullscreen();
          classCodeModalBox.classList.add("is-fullscreen");
          return;
        }
      } catch (_) {}
      classCodeModalBox.classList.toggle("is-fullscreen");
    });

    document.addEventListener("fullscreenchange", () => {
      if (!document.fullscreenElement) {
        classCodeModalBox?.classList.remove("is-fullscreen");
      }
    });

    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape" && classCodeModal && !classCodeModal.classList.contains("hidden")) {
        closeClassCodeModal();
      }
    });
  }

  // 1c. Teacher/Owner Customize Appearance Modal (Theme Colors + Preset/Custom Banner Images)
  const BANNER_THEMES = [
    "bg-banner-ocean",
    "bg-banner-teal",
    "bg-banner-indigo",
    "bg-banner-amber",
    "bg-banner-emerald",
    "bg-banner-rose",
    "bg-banner-plum",
    "bg-banner-slate",
    "bg-banner-blue"
  ];
  const openCustomizeBtn = document.getElementById("open-customize-appearance-btn");
  const customizeModal = document.getElementById("customize-appearance-modal");
  const closeCustomizeBtn = document.getElementById("close-customize-modal-btn");
  const cancelCustomizeBtn = document.getElementById("cancel-customize-modal-btn");
  const saveCustomizeBtn = document.getElementById("save-customize-btn");
  const customizePreview = document.getElementById("customize-banner-preview");

  const openSelectPhotoBtn = document.getElementById("open-select-photo-modal-btn");
  const openUploadBannerBtn = document.getElementById("open-upload-banner-btn");
  const clearBannerImageBtn = document.getElementById("clear-banner-image-btn");
  const bannerFileInput = document.getElementById("customize-banner-file-input");

  const selectPhotoModal = document.getElementById("select-banner-photo-modal");
  const closeSelectPhotoBtn = document.getElementById("close-select-photo-modal-btn");
  const cancelSelectPhotoBtn = document.getElementById("cancel-select-photo-btn");
  const confirmSelectPhotoBtn = document.getElementById("confirm-select-photo-btn");
  const presetClearCard = document.getElementById("preset-clear-image-card");

  if (isTeacher && customizeModal) {
    let selectedBannerTheme = customizePreview?.dataset.initialTheme || "bg-banner-ocean";
    let pendingImageMode = "keep"; // "keep" | "preset" | "upload" | "clear"
    let pendingPresetUrl = null;
    let pendingUploadFile = null;
    let previewObjectUrl = null;
    let galleryTempSelection = null; // null = clear, string = presetUrl

    const revokePreviewUrl = () => {
      if (previewObjectUrl) {
        URL.revokeObjectURL(previewObjectUrl);
        previewObjectUrl = null;
      }
    };

    const normalizeTheme = (theme) => (theme === "bg-banner-blue" ? "bg-banner-ocean" : theme);

    const applyThemeClass = (el, theme) => {
      if (!el) return;
      BANNER_THEMES.forEach((t) => el.classList.remove(t));
      el.classList.add(normalizeTheme(theme));
    };

    const applyBannerImage = (el, fullUrl) => {
      if (!el) return;
      if (fullUrl) {
        el.classList.add("has-banner-image");
        el.style.backgroundImage = `url("${fullUrl}")`;
      } else {
        el.classList.remove("has-banner-image");
        el.style.backgroundImage = "";
      }
    };

    const buildFullImageUrl = (relativeUrl, cacheBust = false) => {
      if (!relativeUrl) return "";
      const base = `${CONTEXT_PATH}${relativeUrl}`;
      if (cacheBust && relativeUrl.startsWith("/classroom/api/banners/")) {
        return `${base}?v=${Date.now()}`;
      }
      return base;
    };

    const syncCustomizeSelection = (theme) => {
      const normalized = normalizeTheme(theme);
      selectedBannerTheme = normalized;
      applyThemeClass(customizePreview, normalized);
      customizeModal.querySelectorAll(".theme-swatch").forEach((swatch) => {
        swatch.classList.toggle("is-selected", swatch.dataset.theme === normalized);
      });
    };

    const openCustomizeModal = () => {
      revokePreviewUrl();
      pendingImageMode = "keep";
      pendingPresetUrl = null;
      pendingUploadFile = null;
      if (bannerFileInput) bannerFileInput.value = "";

      const currentTheme = BANNER_THEMES.find((t) => heroBanner?.classList.contains(t))
        || customizePreview?.dataset.initialTheme
        || "bg-banner-ocean";
      syncCustomizeSelection(currentTheme);

      const currentImage = customizePreview?.dataset.initialImage || "";
      applyBannerImage(customizePreview, buildFullImageUrl(currentImage, false));
      clearBannerImageBtn?.classList.toggle("hidden", !currentImage);

      customizeModal.classList.remove("hidden");
    };

    const closeCustomizeModal = () => {
      revokePreviewUrl();
      pendingUploadFile = null;
      if (bannerFileInput) bannerFileInput.value = "";
      customizeModal.classList.add("hidden");
    };

    openCustomizeBtn?.addEventListener("click", openCustomizeModal);
    closeCustomizeBtn?.addEventListener("click", closeCustomizeModal);
    cancelCustomizeBtn?.addEventListener("click", closeCustomizeModal);
    customizeModal.addEventListener("click", (e) => {
      if (e.target === customizeModal) closeCustomizeModal();
    });

    customizeModal.querySelectorAll(".theme-swatch").forEach((swatch) => {
      swatch.addEventListener("click", () => {
        const theme = swatch.dataset.theme;
        if (theme) syncCustomizeSelection(theme);
      });
    });

    // Clear photo back to color-only
    clearBannerImageBtn?.addEventListener("click", () => {
      revokePreviewUrl();
      pendingImageMode = "clear";
      pendingPresetUrl = null;
      pendingUploadFile = null;
      if (bannerFileInput) bannerFileInput.value = "";
      applyBannerImage(customizePreview, "");
      clearBannerImageBtn.classList.add("hidden");
    });

    // Upload custom photo (JPG/PNG/WebP <= 5 MB)
    openUploadBannerBtn?.addEventListener("click", () => {
      bannerFileInput?.click();
    });

    bannerFileInput?.addEventListener("change", () => {
      const file = bannerFileInput.files && bannerFileInput.files[0];
      if (!file) return;

      const allowedTypes = ["image/jpeg", "image/jpg", "image/png", "image/webp"];
      const validExt = /\.(jpe?g|png|webp)$/i.test(file.name);
      if ((!file.type || !allowedTypes.includes(file.type.toLowerCase())) && !validExt) {
        aceToast("Only JPG, PNG, and WebP images are allowed.", "error");
        bannerFileInput.value = "";
        return;
      }
      if (file.size > 5 * 1024 * 1024) {
        aceToast("Banner image must not exceed 5 MB.", "error");
        bannerFileInput.value = "";
        return;
      }

      revokePreviewUrl();
      previewObjectUrl = URL.createObjectURL(file);
      pendingImageMode = "upload";
      pendingPresetUrl = null;
      pendingUploadFile = file;
      applyBannerImage(customizePreview, previewObjectUrl);
      clearBannerImageBtn?.classList.remove("hidden");
    });

    // Select Preset Photo Gallery Sub-Modal
    const syncGallerySelection = (presetUrl) => {
      galleryTempSelection = presetUrl || null;
      selectPhotoModal?.querySelectorAll(".banner-preset-card").forEach((card) => {
        const cardUrl = card.dataset.presetUrl || null;
        card.classList.toggle("is-selected", cardUrl === galleryTempSelection);
      });
    };

    const openSelectPhotoModal = () => {
      if (!selectPhotoModal) return;
      let activePreset = null;
      if (pendingImageMode === "preset") {
        activePreset = pendingPresetUrl;
      } else if (pendingImageMode === "keep") {
        const initImg = customizePreview?.dataset.initialImage || "";
        activePreset = initImg.startsWith("/resources/images/banners/") ? initImg : null;
      }
      syncGallerySelection(activePreset);
      selectPhotoModal.classList.remove("hidden");
    };

    const closeSelectPhotoModal = () => selectPhotoModal?.classList.add("hidden");

    openSelectPhotoBtn?.addEventListener("click", openSelectPhotoModal);
    closeSelectPhotoBtn?.addEventListener("click", closeSelectPhotoModal);
    cancelSelectPhotoBtn?.addEventListener("click", closeSelectPhotoModal);
    selectPhotoModal?.addEventListener("click", (e) => {
      if (e.target === selectPhotoModal) closeSelectPhotoModal();
    });

    selectPhotoModal?.addEventListener("click", (e) => {
      const card = e.target.closest(".banner-preset-card");
      if (!card) return;
      if (card === presetClearCard) {
        syncGallerySelection(null);
      } else {
        syncGallerySelection(card.dataset.presetUrl || null);
      }
    });

    confirmSelectPhotoBtn?.addEventListener("click", () => {
      revokePreviewUrl();
      pendingUploadFile = null;
      if (bannerFileInput) bannerFileInput.value = "";

      if (galleryTempSelection) {
        pendingImageMode = "preset";
        pendingPresetUrl = galleryTempSelection;
        applyBannerImage(customizePreview, buildFullImageUrl(galleryTempSelection, false));
        clearBannerImageBtn?.classList.remove("hidden");
      } else {
        pendingImageMode = "clear";
        pendingPresetUrl = null;
        applyBannerImage(customizePreview, "");
        clearBannerImageBtn?.classList.add("hidden");
      }
      closeSelectPhotoModal();
    });

    document.addEventListener("keydown", (e) => {
      if (e.key !== "Escape") return;
      if (selectPhotoModal && !selectPhotoModal.classList.contains("hidden")) {
        closeSelectPhotoModal();
      } else if (!customizeModal.classList.contains("hidden")) {
        closeCustomizeModal();
      }
    });

    saveCustomizeBtn?.addEventListener("click", async () => {
      saveCustomizeBtn.disabled = true;
      try {
        const formData = new FormData();
        formData.append("classroomId", classroomId);
        formData.append("bannerTheme", selectedBannerTheme);

        if (pendingImageMode === "upload" && pendingUploadFile) {
          formData.append("bannerFile", pendingUploadFile);
        } else if (pendingImageMode === "preset" && pendingPresetUrl) {
          formData.append("presetImageUrl", pendingPresetUrl);
        } else if (pendingImageMode === "clear") {
          formData.append("clearImage", "true");
        }

        const res = await fetch(`${CONTEXT_PATH}/classroom/api/appearance`, {
          method: "POST",
          body: formData
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to update appearance");

        const savedTheme = data.bannerTheme || selectedBannerTheme;
        const savedImage = data.bannerImageUrl || "";
        applyThemeClass(heroBanner, savedTheme);
        applyBannerImage(heroBanner, buildFullImageUrl(savedImage, true));

        if (customizePreview) {
          customizePreview.dataset.initialTheme = savedTheme;
          customizePreview.dataset.initialImage = savedImage;
        }

        document.querySelectorAll(`.app-sidebar a[href$="/classroom/stream?id=${classroomId}"] .class-avatar-circle`)
          .forEach((badge) => applyThemeClass(badge, savedTheme));

        closeCustomizeModal();
      } catch (err) {
        aceToast(err.message, "error");
      } finally {
        saveCustomizeBtn.disabled = false;
      }
    });
  }

  const formatCommentTriggerLabel = (count) => {
    if (count === 0) return "Add comment";
    if (count === 1) return "1 class comment";
    return `${count} class comments`;
  };

  // Extract plain text while preserving bullet list items as "• item"
  const extractCommentPlainText = (editorEl) => {
    if (!editorEl) return "";
    const lines = [];

    const walk = (node, listBullet = null) => {
      if (node.nodeType === Node.TEXT_NODE) {
        const val = node.textContent.replace(/\u00A0/g, " ");
        if (val.trim().length > 0) {
          lines.push(listBullet ? `${listBullet} ${val.trim()}` : val.trim());
        }
        return;
      }

      if (node.nodeType !== Node.ELEMENT_NODE) return;
      const tag = node.tagName.toLowerCase();

      if (tag === "li") {
        const liText = node.innerText.replace(/\u00A0/g, " ").trim();
        if (liText) lines.push(`• ${liText}`);
        return;
      }

      if (tag === "ul" || tag === "ol") {
        Array.from(node.children).forEach((child) => walk(child, "•"));
        return;
      }

      if (tag === "div" || tag === "p") {
        const blockText = node.innerText.replace(/\u00A0/g, " ").trim();
        if (blockText) {
          lines.push(listBullet ? `${listBullet} ${blockText}` : blockText);
        }
        return;
      }

      Array.from(node.childNodes).forEach((child) => walk(child, listBullet));
    };

    Array.from(editorEl.childNodes).forEach((child) => walk(child, null));
    return lines.join("\n").trim();
  };

  const escapeHtml = (str) => {
    const div = document.createElement("div");
    div.textContent = str ?? "";
    return div.innerHTML;
  };

  const formatFileSize = (bytes) => {
    if (!bytes && bytes !== 0) return "";
    if (bytes < 1024) return `${bytes} B`;
    const kb = bytes / 1024;
    if (kb < 1024) return `${kb.toFixed(1)} KB`;
    return `${(kb / 1024).toFixed(1)} MB`;
  };

  const extractYoutubeVideoId = (url) => {
    if (!url) return null;
    try {
      const parsed = new URL(url.trim());
      if (parsed.protocol !== "http:" && parsed.protocol !== "https:") return null;
    } catch (_) {
      return null;
    }
    const match = url.match(/(?:youtube\.com\/(?:watch\?(?:.*&)?v=|embed\/|shorts\/|live\/)|youtu\.be\/)([A-Za-z0-9_-]{11})/);
    return match ? match[1] : null;
  };

  // =========================================================================
  // 2. Role-Aware Announcement Modal, Targeting, Toolbar & Attachments
  // =========================================================================
  const annModal = document.getElementById("announcement-modal");
  const openAnnBtn = document.getElementById("open-announcement-modal-btn");
  const closeAnnBtn = document.getElementById("close-ann-modal-btn");
  const cancelAnnBtn = document.getElementById("cancel-ann-modal-btn");
  const richEditor = document.getElementById("ann-rich-editor");
  const annForm = document.getElementById("ajax-announcement-form");
  const submitAnnBtn = document.getElementById("submit-ann-btn");

  // Teacher-only targeting controls
  const classPickerBtn = document.getElementById("ann-class-picker-btn");
  const classPickerLabel = document.getElementById("ann-class-picker-label");
  const classDropdown = document.getElementById("ann-class-dropdown");
  const studentsPickerBtn = document.getElementById("ann-students-picker-btn");
  const studentsPickerLabel = document.getElementById("ann-students-picker-label");
  const recipientsModal = document.getElementById("ann-recipients-modal");
  const closeRecipientsBtn = document.getElementById("close-recipients-modal-btn");
  const doneRecipientsBtn = document.getElementById("done-recipients-modal-btn");
  const allStudentsCheckbox = document.getElementById("ann-all-students-checkbox");

  // Split post dropdown (Teacher)
  const postOptionsBtn = document.getElementById("ann-post-options-btn");
  const postOptionsMenu = document.getElementById("ann-post-options-menu");

  // Attachments controls (Both Teacher & Student)
  const attachPreviewEl = document.getElementById("ann-attachments-preview");
  const attachYoutubeBtn = document.getElementById("ann-attach-youtube-btn");
  const attachFileBtn = document.getElementById("ann-attach-file-btn");
  const attachLinkBtn = document.getElementById("ann-attach-link-btn");
  const fileInput = document.getElementById("ann-file-input");

  const ytModal = document.getElementById("ann-youtube-modal");
  const ytUrlInput = document.getElementById("yt-url-input");
  const ytTitleInput = document.getElementById("yt-title-input");
  const ytPreviewBox = document.getElementById("yt-preview-box");
  const ytPreviewThumb = document.getElementById("yt-preview-thumb");
  const ytPreviewId = document.getElementById("yt-preview-id");
  const ytErrorMsg = document.getElementById("yt-error-msg");
  const closeYtBtn = document.getElementById("close-yt-modal-btn");
  const cancelYtBtn = document.getElementById("cancel-yt-modal-btn");
  const confirmYtBtn = document.getElementById("confirm-yt-btn");

  const linkModal = document.getElementById("ann-link-modal");
  const linkUrlInput = document.getElementById("link-url-input");
  const linkTitleInput = document.getElementById("link-title-input");
  const linkErrorMsg = document.getElementById("link-error-msg");
  const closeLinkBtn = document.getElementById("close-link-modal-btn");
  const cancelLinkBtn = document.getElementById("cancel-link-modal-btn");
  const confirmLinkBtn = document.getElementById("confirm-link-btn");

  let stagedAttachments = []; // { kind: "YOUTUBE"|"FILE"|"LINK", ... }
  let pendingSubmitStatus = "Published";

  const syncAnnToolbarState = () => {
    if (!annModal || !richEditor) return;
    annModal.querySelectorAll(".fmt-btn").forEach((btn) => {
      const cmd = btn.dataset.cmd;
      if (!cmd || cmd === "removeFormat") {
        btn.classList.remove("is-active");
        return;
      }
      let isActive = false;
      try {
        isActive = document.queryCommandState(cmd);
      } catch (_) {
        isActive = false;
      }
      btn.classList.toggle("is-active", isActive);
    });
  };

  const renderStagedAttachments = () => {
    if (!attachPreviewEl) return;
    attachPreviewEl.innerHTML = "";
    if (stagedAttachments.length === 0) {
      attachPreviewEl.classList.add("hidden");
      return;
    }
    attachPreviewEl.classList.remove("hidden");

    stagedAttachments.forEach((item, index) => {
      let badgeClass = "type-link";
      let badgeLabel = "LINK";
      let titleText = item.title || item.url;
      let subText = item.url || "";

      if (item.kind === "YOUTUBE") {
        badgeClass = "type-youtube";
        badgeLabel = "YOUTUBE";
        titleText = item.title || `YouTube (${item.videoId})`;
        subText = item.url;
      } else if (item.kind === "FILE") {
        badgeClass = "type-file";
        badgeLabel = "FILE";
        titleText = item.file.name;
        subText = formatFileSize(item.file.size);
      }

      attachPreviewEl.insertAdjacentHTML(
        "beforeend",
        `
        <div class="staged-att-item">
          <div class="staged-att-meta">
            <span class="staged-att-badge ${badgeClass}">${badgeLabel}</span>
            <div class="staged-att-text">
              <span class="staged-att-title">${escapeHtml(titleText)}</span>
              <span class="staged-att-sub">${escapeHtml(subText)}</span>
            </div>
          </div>
          <button type="button" class="staged-att-remove" data-index="${index}" title="Remove attachment" aria-label="Remove attachment">&times;</button>
        </div>
        `
      );
    });
  };

  attachPreviewEl?.addEventListener("click", (e) => {
    const removeBtn = e.target.closest(".staged-att-remove");
    if (!removeBtn) return;
    const idx = parseInt(removeBtn.dataset.index, 10);
    if (!Number.isNaN(idx)) {
      stagedAttachments.splice(idx, 1);
      renderStagedAttachments();
    }
  });

  const getSelectedClassCheckboxes = () => {
    if (!classDropdown) return [];
    return Array.from(classDropdown.querySelectorAll(".ann-class-checkbox:checked"));
  };

  const getStudentCheckboxes = () => {
    if (!recipientsModal) return [];
    return Array.from(recipientsModal.querySelectorAll(".ann-student-checkbox"));
  };

  const updateTargetingLabels = () => {
    if (!isTeacher) return;

    const checkedClasses = getSelectedClassCheckboxes();
    if (classPickerLabel) {
      if (checkedClasses.length === 0) {
        classPickerLabel.textContent = classroomName || "Select class";
      } else if (checkedClasses.length === 1) {
        classPickerLabel.textContent = checkedClasses[0].dataset.title || classroomName;
      } else {
        classPickerLabel.textContent = `${checkedClasses.length} classes`;
      }
    }

    const multiClass = checkedClasses.length > 1;
    if (studentsPickerBtn) {
      studentsPickerBtn.disabled = multiClass;
      studentsPickerBtn.title = multiClass
        ? "Specific student targeting is only available when posting to one class"
        : "";
    }

    if (multiClass && allStudentsCheckbox) {
      allStudentsCheckbox.checked = true;
      getStudentCheckboxes().forEach((cb) => { cb.checked = true; });
    }

    if (studentsPickerLabel) {
      if (multiClass || !allStudentsCheckbox || allStudentsCheckbox.checked) {
        studentsPickerLabel.textContent = "All students";
      } else {
        const selectedStudents = getStudentCheckboxes().filter((cb) => cb.checked);
        if (selectedStudents.length === 0) {
          studentsPickerLabel.textContent = "No students";
        } else if (selectedStudents.length === 1) {
          studentsPickerLabel.textContent = selectedStudents[0].dataset.name || "1 student";
        } else {
          studentsPickerLabel.textContent = `${selectedStudents.length} students`;
        }
      }
    }
  };

  const resetAnnModalState = () => {
    if (richEditor) richEditor.innerHTML = "";
    stagedAttachments = [];
    renderStagedAttachments();
    if (fileInput) fileInput.value = "";
    pendingSubmitStatus = "Published";
    classDropdown?.classList.add("hidden");
    postOptionsMenu?.classList.add("hidden");

    if (isTeacher && classDropdown) {
      classDropdown.querySelectorAll(".ann-class-checkbox").forEach((cb) => {
        cb.checked = String(cb.value) === String(classroomId);
      });
    }
    if (isTeacher && allStudentsCheckbox) {
      allStudentsCheckbox.checked = true;
      getStudentCheckboxes().forEach((cb) => { cb.checked = true; });
    }
    updateTargetingLabels();

    annModal?.querySelectorAll(".fmt-btn").forEach((btn) => btn.classList.remove("is-active"));
  };

  const openAnnModal = () => {
    if (!annModal) return;
    resetAnnModalState();
    annModal.classList.remove("hidden");
    setTimeout(() => {
      richEditor?.focus();
      syncAnnToolbarState();
    }, 50);
  };

  const closeAnnModal = () => {
    if (!annModal) return;
    annModal.classList.add("hidden");
    resetAnnModalState();
  };

  openAnnBtn?.addEventListener("click", openAnnModal);
  closeAnnBtn?.addEventListener("click", closeAnnModal);
  cancelAnnBtn?.addEventListener("click", closeAnnModal);

  annModal?.addEventListener("click", (e) => {
    if (e.target === annModal) closeAnnModal();
    if (classDropdown && !e.target.closest(".ann-picker-wrapper")) {
      classDropdown.classList.add("hidden");
      classPickerBtn?.setAttribute("aria-expanded", "false");
    }
    if (postOptionsMenu && !e.target.closest(".ann-post-split")) {
      postOptionsMenu.classList.add("hidden");
      postOptionsBtn?.setAttribute("aria-expanded", "false");
    }
  });

  // Rich Text Formatting Buttons in Announcement Modal (B, I, U, List, Clear including UL)
  annModal?.querySelectorAll(".fmt-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      if (!richEditor) return;
      const cmd = btn.dataset.cmd;
      richEditor.focus();

      if (cmd === "removeFormat") {
        try {
          if (document.queryCommandState("insertUnorderedList")) {
            document.execCommand("insertUnorderedList", false, null);
          }
          if (document.queryCommandState("insertOrderedList")) {
            document.execCommand("insertOrderedList", false, null);
          }
        } catch (_) {}
        document.execCommand("removeFormat", false, null);
      } else {
        document.execCommand(cmd, false, null);
      }

      syncAnnToolbarState();
    });
  });

  richEditor?.addEventListener("input", syncAnnToolbarState);
  richEditor?.addEventListener("keyup", syncAnnToolbarState);
  richEditor?.addEventListener("mouseup", syncAnnToolbarState);

  // Teacher Multi-class Picker
  classPickerBtn?.addEventListener("click", (e) => {
    e.stopPropagation();
    const isHidden = classDropdown?.classList.toggle("hidden");
    classPickerBtn.setAttribute("aria-expanded", String(!isHidden));
  });

  classDropdown?.addEventListener("change", (e) => {
    const cb = e.target.closest(".ann-class-checkbox");
    if (!cb) return;
    const checked = getSelectedClassCheckboxes();
    if (checked.length === 0) {
      cb.checked = true;
      aceToast("Please select at least one class.", "error");
      return;
    }
    updateTargetingLabels();
  });

  // Teacher "Announce to" Student Picker Modal
  studentsPickerBtn?.addEventListener("click", () => {
    if (studentsPickerBtn.disabled || !recipientsModal) return;
    recipientsModal.classList.remove("hidden");
  });

  const closeRecipientsModal = () => {
    recipientsModal?.classList.add("hidden");
    updateTargetingLabels();
  };

  closeRecipientsBtn?.addEventListener("click", closeRecipientsModal);
  doneRecipientsBtn?.addEventListener("click", closeRecipientsModal);
  recipientsModal?.addEventListener("click", (e) => {
    if (e.target === recipientsModal) closeRecipientsModal();
  });

  allStudentsCheckbox?.addEventListener("change", () => {
    const checked = allStudentsCheckbox.checked;
    getStudentCheckboxes().forEach((cb) => { cb.checked = checked; });
    updateTargetingLabels();
  });

  recipientsModal?.addEventListener("change", (e) => {
    if (!e.target.classList.contains("ann-student-checkbox")) return;
    const allBoxes = getStudentCheckboxes();
    if (allBoxes.length > 0 && allStudentsCheckbox) {
      allStudentsCheckbox.checked = allBoxes.every((cb) => cb.checked);
    }
    updateTargetingLabels();
  });

  // Split Post / Save as Draft Controls
  postOptionsBtn?.addEventListener("click", (e) => {
    e.stopPropagation();
    const isHidden = postOptionsMenu?.classList.toggle("hidden");
    postOptionsBtn.setAttribute("aria-expanded", String(!isHidden));
  });

  postOptionsMenu?.querySelectorAll(".ann-post-opt-item").forEach((opt) => {
    opt.addEventListener("click", () => {
      pendingSubmitStatus = opt.dataset.submitStatus || "Published";
      postOptionsMenu.classList.add("hidden");
      postOptionsBtn?.setAttribute("aria-expanded", "false");
      annForm?.requestSubmit();
    });
  });

  // YouTube Attachment Sub-Modal
  const openYtModal = () => {
    if (!ytModal) return;
    ytUrlInput.value = "";
    ytTitleInput.value = "";
    ytPreviewBox?.classList.add("hidden");
    ytErrorMsg?.classList.add("hidden");
    ytModal.classList.remove("hidden");
    setTimeout(() => ytUrlInput?.focus(), 40);
  };

  const closeYtModal = () => ytModal?.classList.add("hidden");

  attachYoutubeBtn?.addEventListener("click", openYtModal);
  closeYtBtn?.addEventListener("click", closeYtModal);
  cancelYtBtn?.addEventListener("click", closeYtModal);
  ytModal?.addEventListener("click", (e) => {
    if (e.target === ytModal) closeYtModal();
  });

  ytUrlInput?.addEventListener("input", () => {
    ytErrorMsg?.classList.add("hidden");
    const vid = extractYoutubeVideoId(ytUrlInput.value);
    if (vid && ytPreviewBox && ytPreviewThumb && ytPreviewId) {
      ytPreviewThumb.src = `https://img.youtube.com/vi/${vid}/hqdefault.jpg`;
      ytPreviewId.textContent = `Video ID: ${vid}`;
      ytPreviewBox.classList.remove("hidden");
    } else {
      ytPreviewBox?.classList.add("hidden");
    }
  });

  confirmYtBtn?.addEventListener("click", () => {
    const url = ytUrlInput?.value.trim() || "";
    const vid = extractYoutubeVideoId(url);
    if (!vid) {
      if (ytErrorMsg) {
        ytErrorMsg.textContent = "Please enter a valid YouTube video URL (youtube.com or youtu.be).";
        ytErrorMsg.classList.remove("hidden");
      }
      return;
    }
    const title = ytTitleInput?.value.trim() || `YouTube Video (${vid})`;
    stagedAttachments.push({
      kind: "YOUTUBE",
      url: `https://www.youtube.com/watch?v=${vid}`,
      title,
      videoId: vid
    });
    renderStagedAttachments();
    closeYtModal();
  });

  // Upload File Attachment
  attachFileBtn?.addEventListener("click", () => {
    fileInput?.click();
  });

  fileInput?.addEventListener("change", () => {
    const selected = Array.from(fileInput.files || []);
    const maxBytes = 20 * 1024 * 1024;
    for (const file of selected) {
      if (file.size > maxBytes) {
        aceToast(`"${file.name}" exceeds the 20 MB file size limit.`, "error");
        continue;
      }
      stagedAttachments.push({ kind: "FILE", file });
    }
    fileInput.value = "";
    renderStagedAttachments();
  });

  // Add Link Sub-Modal
  const openLinkModal = () => {
    if (!linkModal) return;
    linkUrlInput.value = "";
    linkTitleInput.value = "";
    linkErrorMsg?.classList.add("hidden");
    linkModal.classList.remove("hidden");
    setTimeout(() => linkUrlInput?.focus(), 40);
  };

  const closeLinkModal = () => linkModal?.classList.add("hidden");

  attachLinkBtn?.addEventListener("click", openLinkModal);
  closeLinkBtn?.addEventListener("click", closeLinkModal);
  cancelLinkBtn?.addEventListener("click", closeLinkModal);
  linkModal?.addEventListener("click", (e) => {
    if (e.target === linkModal) closeLinkModal();
  });

  confirmLinkBtn?.addEventListener("click", () => {
    const rawUrl = linkUrlInput?.value.trim() || "";
    let parsed;
    try {
      parsed = new URL(rawUrl);
    } catch (_) {
      parsed = null;
    }
    if (!parsed || (parsed.protocol !== "http:" && parsed.protocol !== "https:") || !parsed.hostname) {
      if (linkErrorMsg) {
        linkErrorMsg.textContent = "Please enter a valid URL starting with http:// or https://.";
        linkErrorMsg.classList.remove("hidden");
      }
      return;
    }
    const title = linkTitleInput?.value.trim() || parsed.hostname;
    stagedAttachments.push({
      kind: "LINK",
      url: rawUrl,
      title
    });
    renderStagedAttachments();
    closeLinkModal();
  });

  // =========================================================================
  // 3. Create Announcement via AJAX (Multipart FormData, No Reload)
  // =========================================================================
  const defaultAnnouncementSubmitLabel = submitAnnBtn?.textContent?.trim() || "Post";
  const readAnnouncementResponse = async (response) => {
    const type = (response.headers.get("content-type") || "").toLowerCase();
    const text = await response.text();
    if (!text.trim() || !type.includes("application/json")) return null;
    try { return JSON.parse(text); } catch (_) { return null; }
  };
  annForm?.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (submitAnnBtn?.disabled) return;
    if (submitAnnBtn) { submitAnnBtn.disabled = true; submitAnnBtn.textContent = "Posting..."; }
    if (postOptionsBtn) postOptionsBtn.disabled = true;
    const restorePostControls = () => {
      if (submitAnnBtn) { submitAnnBtn.disabled = false; submitAnnBtn.textContent = defaultAnnouncementSubmitLabel; }
      if (postOptionsBtn) postOptionsBtn.disabled = false;
    };
    const plainText = richEditor?.innerText.trim() || "";
    const htmlContent = richEditor?.innerHTML.trim() || "";

    if (!plainText && stagedAttachments.length === 0) {
      aceToast("Please enter announcement text or attach a file, link, or YouTube video.", "error");
      restorePostControls();
      return;
    }

    const submitStatus = pendingSubmitStatus || "Published";
    pendingSubmitStatus = "Published";

    const formData = new FormData();
    formData.append("classroomId", classroomId);
    formData.append("content", plainText ? htmlContent : "");
    formData.append("status", isTeacher ? submitStatus : "Published");

    if (isTeacher) {
      const selectedClassIds = getSelectedClassCheckboxes().map((cb) => cb.value);
      if (selectedClassIds.length === 0) {
        formData.append("targetClassroomIds", classroomId);
      } else {
        selectedClassIds.forEach((cid) => formData.append("targetClassroomIds", cid));
      }

      const isMultiClass = selectedClassIds.length > 1;
      const sendToAll = isMultiClass || !allStudentsCheckbox || allStudentsCheckbox.checked;
      formData.append("targetAllStudents", String(sendToAll));

      if (!sendToAll) {
        const selectedStudents = getStudentCheckboxes().filter((cb) => cb.checked).map((cb) => cb.value);
        if (selectedStudents.length === 0) {
          aceToast("Please select at least one student or choose All students.", "error");
          restorePostControls();
          return;
        }
        selectedStudents.forEach((sid) => formData.append("recipientStudentIds", sid));
      }
    } else {
      formData.append("targetAllStudents", "true");
    }

    stagedAttachments.forEach((att) => {
      if (att.kind === "YOUTUBE") {
        formData.append("youtubeUrls", att.url);
        formData.append("youtubeTitles", att.title || "");
      } else if (att.kind === "LINK") {
        formData.append("linkUrls", att.url);
        formData.append("linkTitles", att.title || "");
      } else if (att.kind === "FILE") {
        formData.append("files", att.file);
      }
    });

    try {
      const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/create`, {
        method: "POST",
        headers: { "Accept": "application/json", "X-Requested-With": "XMLHttpRequest" },
        body: formData
      });
      const data = await readAnnouncementResponse(res);
      if (!res.ok || data?.success === false) throw new Error(data?.error || data?.message || "Failed to post announcement");

      if (data?.postedToCurrentClass && data.primary) {
        document.getElementById("stream-empty-state")?.remove();
        const feedList = document.getElementById("announcements-feed-list");
        const alreadyInserted = feedList?.querySelector(`[data-post-id="${data.primary.id}"]`);
        if (feedList && !alreadyInserted) feedList.insertAdjacentHTML("afterbegin", renderPostCardHTML(data.primary));
      } else if (data?.createdCount > 0) {
        aceToast(`Announcement saved to ${data.createdCount} selected class(es).`, "success");
      }

      closeAnnModal();
      if (data?.postedToCurrentClass && data.primary) {
        aceToast(data.primary.status === "Draft" ? "Draft saved." : "Announcement posted.", "success");
      } else {
        window.location.reload();
      }
    } catch (err) {
      aceToast(err.message || "Failed to post announcement.", "error");
    } finally {
      restorePostControls();
    }
  });

  // =========================================================================
  // 4. Class Comments Modal Controls (Preserved Existing Behavior)
  // =========================================================================
  const commentsModal = document.getElementById("class-comments-modal");
  const closeCommentsModalBtn = document.getElementById("close-comments-modal-btn");
  const modalCommentsList = document.getElementById("modal-comments-list");
  const modalCommentForm = document.getElementById("modal-ajax-comment-form");
  const modalCommentEditor = document.getElementById("modal-comment-rich-input");
  const modalCommentSendBtn = document.getElementById("modal-comment-send-btn");
  let activeCommentsPostId = null;

  const syncCommentToolbarState = () => {
    if (!commentsModal || !modalCommentEditor) return;
    commentsModal.querySelectorAll(".comment-fmt-btn").forEach((btn) => {
      const cmd = btn.dataset.cmd;
      if (!cmd || cmd === "removeFormat") {
        btn.classList.remove("is-active");
        return;
      }
      let isActive = false;
      try {
        isActive = document.queryCommandState(cmd);
      } catch (_) {
        isActive = false;
      }
      btn.classList.toggle("is-active", isActive);
    });
  };

  const openCommentsModal = (postId) => {
    if (!commentsModal || !modalCommentsList) return;
    activeCommentsPostId = String(postId);
    modalCommentsList.innerHTML = "";

    const dataTemplate = document.getElementById(`post-comments-data-${postId}`);
    if (dataTemplate) {
      dataTemplate.content.querySelectorAll(".comment-item-data").forEach((el) => {
        modalCommentsList.insertAdjacentHTML(
          "beforeend",
          renderCommentHTML({
            id: el.dataset.id,
            userId: el.dataset.userId,
            edited: el.dataset.edited === "true",
            userInitial: el.dataset.initial,
            userName: el.dataset.author,
            createdAtFormatted: el.dataset.time,
            commentText: el.textContent
          })
        );
      });
    }

    if (modalCommentEditor) modalCommentEditor.innerHTML = "";
    modalCommentSendBtn?.classList.remove("is-active");
    commentsModal.classList.remove("hidden");
    setTimeout(() => {
      modalCommentEditor?.focus();
      syncCommentToolbarState();
    }, 50);
  };

  const closeCommentsModal = () => {
    if (!commentsModal) return;
    commentsModal.classList.add("hidden");
    activeCommentsPostId = null;
    if (modalCommentEditor) modalCommentEditor.innerHTML = "";
    modalCommentSendBtn?.classList.remove("is-active");
    commentsModal.querySelectorAll(".comment-fmt-btn").forEach((btn) => {
      btn.classList.remove("is-active");
    });
  };

  closeCommentsModalBtn?.addEventListener("click", closeCommentsModal);
  commentsModal?.addEventListener("click", (e) => {
    if (e.target === commentsModal) closeCommentsModal();
  });

  // Comment Toolbar Buttons inside Modal (B, I, U, List, Clear)
  commentsModal?.addEventListener("click", (e) => {
    const fmtBtn = e.target.closest(".comment-fmt-btn");
    if (!fmtBtn || !modalCommentEditor) return;
    const cmd = fmtBtn.dataset.cmd;
    modalCommentEditor.focus();

    if (cmd === "removeFormat") {
      try {
        if (document.queryCommandState("insertUnorderedList")) {
          document.execCommand("insertUnorderedList", false, null);
        }
      } catch (_) {}
      document.execCommand("removeFormat", false, null);
    } else {
      document.execCommand(cmd, false, null);
    }

    syncCommentToolbarState();
  });

  modalCommentEditor?.addEventListener("input", () => {
    const hasText = extractCommentPlainText(modalCommentEditor).length > 0;
    modalCommentSendBtn?.classList.toggle("is-active", hasText);
    syncCommentToolbarState();
  });

  modalCommentEditor?.addEventListener("keyup", syncCommentToolbarState);
  modalCommentEditor?.addEventListener("mouseup", syncCommentToolbarState);

  // =========================================================================
  // 5. Attachment Lightbox Preview Modal
  // =========================================================================
  const previewModal = document.getElementById("attachment-preview-modal");
  const closePreviewBtn = document.getElementById("close-preview-modal-btn");
  const previewTitleEl = document.getElementById("preview-modal-title");
  const previewMetaEl = document.getElementById("preview-modal-meta");
  const previewDownloadBtn = document.getElementById("preview-download-btn");
  const previewNewTabBtn = document.getElementById("preview-newtab-btn");
  const previewStageEl = document.getElementById("preview-modal-stage");

  const closeAttachmentPreview = () => {
    if (!previewModal) return;
    previewModal.classList.add("hidden");
    if (previewStageEl) {
      previewStageEl.querySelectorAll("iframe").forEach((iframe) => {
        iframe.src = "about:blank";
      });
      previewStageEl.innerHTML = "";
    }
    document.body.style.overflow = "";
  };

  const openAttachmentPreview = (cardEl) => {
    if (!previewModal || !previewStageEl || !cardEl) return;

    const type = (cardEl.dataset.attType || "").toUpperCase();
    const title = cardEl.dataset.attTitle || "Attachment";
    const url = cardEl.dataset.attUrl || cardEl.getAttribute("href") || "#";
    const downloadUrl = cardEl.dataset.attDownloadUrl || `${url}?download=true`;
    const mime = (cardEl.dataset.attMime || "").toLowerCase();
    const size = cardEl.dataset.attSize || "";
    const youtubeId = cardEl.dataset.youtubeId || "";

    if (previewTitleEl) previewTitleEl.textContent = title;
    if (previewNewTabBtn) previewNewTabBtn.href = url;

    if (previewMetaEl) {
      const metaText = type === "YOUTUBE" ? "YouTube video" : size;
      if (metaText) {
        previewMetaEl.textContent = metaText;
        previewMetaEl.classList.remove("hidden");
      } else {
        previewMetaEl.textContent = "";
        previewMetaEl.classList.add("hidden");
      }
    }

    previewStageEl.innerHTML = "";

    if (type === "YOUTUBE" && youtubeId) {
      previewDownloadBtn?.classList.add("hidden");
      const wrap = document.createElement("div");
      wrap.className = "lightbox-youtube-wrap";
      const iframe = document.createElement("iframe");
      iframe.className = "lightbox-youtube-frame";
      iframe.src = `https://www.youtube.com/embed/${encodeURIComponent(youtubeId)}?autoplay=1&rel=0`;
      iframe.title = title;
      iframe.allow = "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share";
      iframe.allowFullscreen = true;
      wrap.appendChild(iframe);
      previewStageEl.appendChild(wrap);
    } else if (type === "FILE") {
      if (previewDownloadBtn) {
        previewDownloadBtn.href = downloadUrl;
        previewDownloadBtn.setAttribute("download", title);
        previewDownloadBtn.classList.remove("hidden");
      }

      const isPdf = mime === "application/pdf" || /\.pdf$/i.test(title);
      const isImage = mime.startsWith("image/") || /\.(png|jpe?g|gif|webp|bmp|svg)$/i.test(title);

      if (isPdf) {
        const iframe = document.createElement("iframe");
        iframe.className = "lightbox-pdf-frame";
        iframe.src = url;
        iframe.title = title;
        previewStageEl.appendChild(iframe);
      } else if (isImage) {
        const img = document.createElement("img");
        img.className = "lightbox-image";
        img.src = url;
        img.alt = title;
        previewStageEl.appendChild(img);
      } else {
        previewStageEl.innerHTML = `
          <div class="lightbox-fallback-card">
            <div class="lightbox-fallback-icon" aria-hidden="true">
              <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
              </svg>
            </div>
            <p class="lightbox-fallback-name">${escapeHtml(title)}</p>
            <p class="lightbox-fallback-meta">${escapeHtml(size || "Preview is not available for this file type.")}</p>
            <a href="${escapeHtml(downloadUrl)}" class="lightbox-fallback-download" download="${escapeHtml(title)}">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="7 10 12 15 17 10"/>
                <line x1="12" y1="15" x2="12" y2="3"/>
              </svg>
              <span>Download file</span>
            </a>
          </div>
        `;
      }
    } else {
      window.open(url, "_blank", "noopener,noreferrer");
      return;
    }

    previewModal.classList.remove("hidden");
    document.body.style.overflow = "hidden";
  };

  closePreviewBtn?.addEventListener("click", closeAttachmentPreview);
  previewModal?.addEventListener("click", (e) => {
    if (e.target === previewModal || e.target === previewStageEl) {
      closeAttachmentPreview();
    }
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && previewModal && !previewModal.classList.contains("hidden")) {
      closeAttachmentPreview();
    }
  });

  // =========================================================================
  // 5b. Edit Announcement Modal & Report Abuse Modal Controls
  // =========================================================================
  const editAnnModal = document.getElementById("edit-announcement-modal");
  const editAnnForm = document.getElementById("edit-announcement-form");
  const editAnnEditor = document.getElementById("edit-ann-rich-editor");
  const closeEditAnnBtn = document.getElementById("close-edit-ann-modal-btn");
  const cancelEditAnnBtn = document.getElementById("cancel-edit-ann-modal-btn");
  const saveEditAnnBtn = document.getElementById("save-edit-ann-btn");
  let editingAnnouncementId = null;

  const syncEditAnnToolbarState = () => {
    if (!editAnnModal || !editAnnEditor) return;
    editAnnModal.querySelectorAll(".edit-fmt-btn").forEach((btn) => {
      const cmd = btn.dataset.cmd;
      if (!cmd || cmd === "removeFormat") {
        btn.classList.remove("is-active");
        return;
      }
      let isActive = false;
      try { isActive = document.queryCommandState(cmd); } catch (_) { isActive = false; }
      btn.classList.toggle("is-active", isActive);
    });
  };

  const openEditAnnModal = (postId, currentHtml) => {
    if (!editAnnModal || !editAnnEditor) return;
    editingAnnouncementId = String(postId);
    editAnnEditor.innerHTML = currentHtml || "";
    editAnnModal.classList.remove("hidden");
    setTimeout(() => {
      editAnnEditor.focus();
      syncEditAnnToolbarState();
    }, 40);
  };

  const closeEditAnnModal = () => {
    if (!editAnnModal) return;
    editAnnModal.classList.add("hidden");
    editingAnnouncementId = null;
    if (editAnnEditor) editAnnEditor.innerHTML = "";
  };

  closeEditAnnBtn?.addEventListener("click", closeEditAnnModal);
  cancelEditAnnBtn?.addEventListener("click", closeEditAnnModal);
  editAnnModal?.addEventListener("click", (e) => {
    if (e.target === editAnnModal) closeEditAnnModal();
  });

  editAnnModal?.querySelectorAll(".edit-fmt-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      if (!editAnnEditor) return;
      const cmd = btn.dataset.cmd;
      editAnnEditor.focus();
      if (cmd === "removeFormat") {
        try {
          if (document.queryCommandState("insertUnorderedList")) document.execCommand("insertUnorderedList", false, null);
          if (document.queryCommandState("insertOrderedList")) document.execCommand("insertOrderedList", false, null);
        } catch (_) {}
        document.execCommand("removeFormat", false, null);
      } else {
        document.execCommand(cmd, false, null);
      }
      syncEditAnnToolbarState();
    });
  });
  editAnnEditor?.addEventListener("input", syncEditAnnToolbarState);
  editAnnEditor?.addEventListener("keyup", syncEditAnnToolbarState);
  editAnnEditor?.addEventListener("mouseup", syncEditAnnToolbarState);

  editAnnForm?.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!editingAnnouncementId || !editAnnEditor || saveEditAnnBtn?.disabled) return;
    const htmlContent = editAnnEditor.innerHTML.trim();
    const origLabel = saveEditAnnBtn?.textContent || "Save changes";
    if (saveEditAnnBtn) { saveEditAnnBtn.disabled = true; saveEditAnnBtn.textContent = "Saving..."; }
    try {
      const body = new URLSearchParams({
        classroomId,
        announcementId: editingAnnouncementId,
        content: htmlContent
      });
      const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/edit`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json" },
        body: body.toString()
      });
      const data = await readAnnouncementResponse(res);
      if (!res.ok || data?.success === false) throw new Error(data?.error || data?.message || "Failed to update announcement.");
      const updatedPost = data?.post || data?.primary;
      const existingCard = document.querySelector(`.post-card[data-post-id="${editingAnnouncementId}"]`);
      if (existingCard && updatedPost && updatedPost.id) {
        existingCard.outerHTML = renderPostCardHTML(updatedPost);
      }
      closeEditAnnModal();
      aceToast("Announcement updated.", "success");
    } catch (err) {
      aceToast(err.message || "Failed to update announcement.", "error");
    } finally {
      if (saveEditAnnBtn) { saveEditAnnBtn.disabled = false; saveEditAnnBtn.textContent = origLabel; }
    }
  });

  const reportModal = document.getElementById("report-abuse-modal");
  const reportForm = document.getElementById("report-abuse-form");
  const reportContextEl = document.getElementById("report-abuse-context");
  const reportNoteInput = document.getElementById("report-abuse-note");
  const reportErrorEl = document.getElementById("report-abuse-error");
  const closeReportBtn = document.getElementById("close-report-abuse-modal-btn");
  const cancelReportBtn = document.getElementById("cancel-report-abuse-btn");
  const submitReportBtn = document.getElementById("submit-report-abuse-btn");
  let reportingAnnouncementId = null;

  const openReportModal = (postId, authorName) => {
    if (!reportModal) return;
    reportingAnnouncementId = String(postId);
    if (reportContextEl) {
      reportContextEl.textContent = authorName
        ? `Report ${authorName}'s post to the class owner for review.`
        : "Report this post to the class owner for review.";
    }
    const firstRadio = reportModal.querySelector('input[name="reportReason"]');
    if (firstRadio) firstRadio.checked = true;
    if (reportNoteInput) reportNoteInput.value = "";
    reportErrorEl?.classList.add("hidden");
    reportModal.classList.remove("hidden");
  };

  const closeReportModal = () => {
    if (!reportModal) return;
    reportModal.classList.add("hidden");
    reportingAnnouncementId = null;
  };

  closeReportBtn?.addEventListener("click", closeReportModal);
  cancelReportBtn?.addEventListener("click", closeReportModal);
  reportModal?.addEventListener("click", (e) => {
    if (e.target === reportModal) closeReportModal();
  });

  reportForm?.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!reportingAnnouncementId || submitReportBtn?.disabled) return;
    const reason = reportModal?.querySelector('input[name="reportReason"]:checked')?.value || "Spam or misleading";
    const note = reportNoteInput?.value.trim() || "";
    const origLabel = submitReportBtn?.textContent || "Submit report";
    if (submitReportBtn) { submitReportBtn.disabled = true; submitReportBtn.textContent = "Submitting..."; }
    reportErrorEl?.classList.add("hidden");
    try {
      const body = new URLSearchParams({
        classroomId,
        announcementId: reportingAnnouncementId,
        reason,
        note
      });
      const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/report`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json" },
        body: body.toString()
      });
      const data = await readAnnouncementResponse(res);
      if (!res.ok || data?.success === false) {
        throw new Error(data?.error || data?.message || "Unable to submit report.");
      }
      closeReportModal();
      aceToast(data?.message || "Report submitted to the class owner.", "success");
    } catch (err) {
      if (reportErrorEl) {
        reportErrorEl.textContent = err.message || "Unable to submit report.";
        reportErrorEl.classList.remove("hidden");
      } else {
        aceToast(err.message || "Unable to submit report.", "error");
      }
    } finally {
      if (submitReportBtn) { submitReportBtn.disabled = false; submitReportBtn.textContent = origLabel; }
    }
  });

  const closeAllPostMenus = (exceptMenu = null) => {
    document.querySelectorAll(".post-dropdown-menu").forEach((menu) => {
      if (menu !== exceptMenu) {
        menu.classList.add("hidden");
        menu.closest(".post-menu-wrapper")?.querySelector(".post-menu-btn")?.setAttribute("aria-expanded", "false");
      }
    });
  };

  const closeAllCommentMenus = (exceptMenu = null) => {
    document.querySelectorAll(".comment-dropdown-menu").forEach((menu) => {
      if (menu !== exceptMenu) {
        menu.classList.add("hidden");
        menu.closest(".comment-menu-wrapper")?.querySelector(".comment-menu-btn")?.setAttribute("aria-expanded", "false");
      }
    });
  };

  document.addEventListener("click", (e) => {
    if (!e.target.closest(".post-menu-wrapper")) {
      closeAllPostMenus();
    }
    if (!e.target.closest(".comment-menu-wrapper")) {
      closeAllCommentMenus();
    }
  });

  document.addEventListener("keydown", (e) => {
    if (e.key !== "Escape") return;
    closeAllPostMenus();
    closeAllCommentMenus();
    if (editAnnModal && !editAnnModal.classList.contains("hidden")) closeEditAnnModal();
    if (reportModal && !reportModal.classList.contains("hidden")) closeReportModal();
  });

  // =========================================================================
  // 6. Event Delegation on Feed: Attachment Preview, Comments Modal, 3-Dot Actions
  // =========================================================================
  feedSection.addEventListener("click", async (e) => {
    const postMenuBtn = e.target.closest(".post-menu-btn");
    if (postMenuBtn) {
      e.stopPropagation();
      const wrapper = postMenuBtn.closest(".post-menu-wrapper");
      const menu = wrapper?.querySelector(".post-dropdown-menu");
      if (menu) {
        closeAllPostMenus(menu);
        const isHidden = menu.classList.toggle("hidden");
        postMenuBtn.setAttribute("aria-expanded", String(!isHidden));
      }
      return;
    }

    const editPostBtn = e.target.closest(".edit-post-btn");
    if (editPostBtn) {
      closeAllPostMenus();
      const postId = editPostBtn.dataset.id;
      const card = editPostBtn.closest(".post-card");
      const currentHtml = card?.querySelector(".post-rich-content")?.innerHTML || "";
      openEditAnnModal(postId, currentHtml);
      return;
    }

    const moveTopBtn = e.target.closest(".move-post-top-btn");
    if (moveTopBtn) {
      closeAllPostMenus();
      const postId = moveTopBtn.dataset.id;
      try {
        const body = new URLSearchParams({ classroomId, announcementId: postId });
        const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/move-to-top`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json" },
          body: body.toString()
        });
        const data = await readAnnouncementResponse(res);
        if (!res.ok || data?.success === false) throw new Error(data?.error || data?.message || "Failed to move post to top.");
        const movedPost = data?.post || data?.primary;
        const card = document.querySelector(`.post-card[data-post-id="${postId}"]`);
        const feedList = document.getElementById("announcements-feed-list");
        if (card && feedList && movedPost && movedPost.id) {
          card.remove();
          feedList.insertAdjacentHTML("afterbegin", renderPostCardHTML(movedPost));
        }
        aceToast("Moved to top of stream.", "success");
      } catch (err) {
        aceToast(err.message || "Failed to move post to top.", "error");
      }
      return;
    }

    const copyLinkBtn = e.target.closest(".copy-post-link-btn");
    if (copyLinkBtn) {
      closeAllPostMenus();
      const postId = copyLinkBtn.dataset.id;
      const postUrl = `${window.location.origin}${CONTEXT_PATH}/classroom/stream?id=${classroomId}#post-${postId}`;
      if (await copyRawClassCode(postUrl)) {
        aceToast("Post link copied.", "success");
      } else {
        aceToast("Unable to copy link.", "error");
      }
      return;
    }

    const reportPostBtn = e.target.closest(".report-post-btn");
    if (reportPostBtn) {
      closeAllPostMenus();
      openReportModal(reportPostBtn.dataset.id, reportPostBtn.dataset.author || "");
      return;
    }
    const attCard = e.target.closest(".ann-attachment-card");
    if (attCard && !e.target.closest(".att-download-link")) {
      const attType = (attCard.dataset.attType || "").toUpperCase();
      if (attType === "FILE" || attType === "YOUTUBE") {
        e.preventDefault();
        openAttachmentPreview(attCard);
        return;
      }
    }

    const openCommentsBtn = e.target.closest(".open-comments-modal-btn");
    if (openCommentsBtn) {
      openCommentsModal(openCommentsBtn.dataset.postId);
      return;
    }

    const publishDraftBtn = e.target.closest(".btn-publish-draft");
    if (publishDraftBtn) {
      const postId = publishDraftBtn.dataset.id;
      const originalLabel = publishDraftBtn.textContent;
      publishDraftBtn.disabled = true;
      publishDraftBtn.textContent = "Publishing...";
      try {
        const formData = new URLSearchParams({ announcementId: postId });
        const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/publish`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json", "X-Requested-With": "XMLHttpRequest" },
          body: formData.toString()
        });
        const updated = await readAnnouncementResponse(res);
        if (!res.ok || updated?.success === false) throw new Error(updated?.error || updated?.message || "Failed to publish draft");
        const publishedPost = updated?.post || updated?.primary || (updated?.id ? updated : null);
        const existingCard = document.querySelector(`.post-card[data-post-id="${postId}"]`);
        if (existingCard && publishedPost && publishedPost.id) {
          existingCard.outerHTML = renderPostCardHTML(publishedPost);
          aceToast("Draft published.", "success");
        } else window.location.reload();
      } catch (err) {
        aceToast(err.message, "error");
        publishDraftBtn.disabled = false;
        publishDraftBtn.textContent = originalLabel;
      }
      return;
    }

    const deleteBtn = e.target.closest(".delete-post-btn");
    if (deleteBtn) {
      closeAllPostMenus();
      const confirmed = await aceConfirm({
        title: "Delete announcement?",
        message: "This announcement and its comments will be permanently removed.",
        confirmText: "Delete",
        variant: "danger"
      });
      if (!confirmed) return;
      const postId = deleteBtn.dataset.id;

      const formData = new URLSearchParams({ classroomId, announcementId: postId });

      try {
        const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/delete`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json" },
          body: formData.toString()
        });
        const data = await readAnnouncementResponse(res);
        if (!res.ok || data?.success === false) {
          throw new Error(data?.error || data?.message || "Failed to delete post.");
        }
        document.querySelector(`.post-card[data-post-id="${postId}"]`)?.remove();
        aceToast("Announcement deleted.", "success");
      } catch (err) {
        aceToast(err.message || "Failed to delete post.", "error");
      }
    }
  });

  // Comment Actions inside Modal (3-dot menu, inline edit, delete)
  const syncPostCommentCountInDom = (postId, delta) => {
    const card = document.querySelector(`.post-card[data-post-id="${postId}"]`);
    const footer = card?.querySelector(".post-comments-footer");
    const labelEl = card?.querySelector(".comment-trigger-label");
    const currentCount = parseInt(footer?.dataset.commentCount, 10) || 0;
    const nextCount = Math.max(0, currentCount + delta);
    if (footer) footer.dataset.commentCount = String(nextCount);
    if (labelEl) labelEl.textContent = formatCommentTriggerLabel(nextCount);
  };

  modalCommentsList?.addEventListener("click", async (e) => {
    const menuBtn = e.target.closest(".comment-menu-btn");
    if (menuBtn) {
      e.stopPropagation();
      const menu = menuBtn.closest(".comment-menu-wrapper")?.querySelector(".comment-dropdown-menu");
      if (menu) {
        closeAllCommentMenus(menu);
        const isHidden = menu.classList.toggle("hidden");
        menuBtn.setAttribute("aria-expanded", String(!isHidden));
      }
      return;
    }

    const editBtn = e.target.closest(".edit-comment-btn");
    if (editBtn) {
      closeAllCommentMenus();
      const thread = editBtn.closest(".fb-comment-thread");
      const bodyEl = thread?.querySelector(".fb-comment-body");
      const textEl = thread?.querySelector(".fb-comment-text");
      if (!thread || !bodyEl || !textEl || bodyEl.querySelector(".comment-inline-edit-box")) return;

      const currentText = textEl.textContent || "";
      textEl.classList.add("hidden");

      const editBox = document.createElement("div");
      editBox.className = "comment-inline-edit-box";
      const textarea = document.createElement("textarea");
      textarea.className = "comment-inline-edit-input";
      textarea.value = currentText;

      const actions = document.createElement("div");
      actions.className = "comment-inline-edit-actions";

      const cancelEditBtn = document.createElement("button");
      cancelEditBtn.type = "button";
      cancelEditBtn.className = "btn-sm-secondary cancel-inline-comment-btn";
      cancelEditBtn.textContent = "Cancel";

      const saveEditBtn = document.createElement("button");
      saveEditBtn.type = "button";
      saveEditBtn.className = "btn-sm-primary save-inline-comment-btn";
      saveEditBtn.dataset.id = editBtn.dataset.id;
      saveEditBtn.textContent = "Save";

      actions.appendChild(cancelEditBtn);
      actions.appendChild(saveEditBtn);
      editBox.appendChild(textarea);
      editBox.appendChild(actions);
      bodyEl.appendChild(editBox);
      textarea.focus();
      return;
    }

    const cancelInlineBtn = e.target.closest(".cancel-inline-comment-btn");
    if (cancelInlineBtn) {
      const thread = cancelInlineBtn.closest(".fb-comment-thread");
      thread?.querySelector(".comment-inline-edit-box")?.remove();
      thread?.querySelector(".fb-comment-text")?.classList.remove("hidden");
      return;
    }

    const saveInlineBtn = e.target.closest(".save-inline-comment-btn");
    if (saveInlineBtn) {
      const commentId = saveInlineBtn.dataset.id;
      const thread = saveInlineBtn.closest(".fb-comment-thread");
      const textarea = thread?.querySelector(".comment-inline-edit-input");
      const newText = textarea?.value.trim() || "";
      if (!newText) {
        aceToast("Comment cannot be empty.", "error");
        return;
      }
      saveInlineBtn.disabled = true;
      saveInlineBtn.textContent = "Saving...";
      try {
        const body = new URLSearchParams({
          classroomId,
          commentId,
          commentText: newText
        });
        const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/comment/edit`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json" },
          body: body.toString()
        });
        const data = await readAnnouncementResponse(res);
        if (!res.ok || data?.success === false || !data?.comment) {
          throw new Error(data?.error || data?.message || "Failed to update comment.");
        }
        const updatedCmt = data.comment;
        thread.outerHTML = renderCommentHTML(updatedCmt);

        const dataTemplate = document.getElementById(`post-comments-data-${activeCommentsPostId}`);
        const storedItem = dataTemplate?.content.querySelector(`.comment-item-data[data-id="${commentId}"]`);
        if (storedItem) {
          storedItem.textContent = updatedCmt.commentText ?? "";
          storedItem.dataset.edited = String(Boolean(updatedCmt.edited));
        }
        aceToast("Comment updated.", "success");
      } catch (err) {
        aceToast(err.message || "Failed to update comment.", "error");
        saveInlineBtn.disabled = false;
        saveInlineBtn.textContent = "Save";
      }
      return;
    }

    const deleteCommentBtn = e.target.closest(".delete-comment-btn");
    if (deleteCommentBtn) {
      closeAllCommentMenus();
      const commentId = deleteCommentBtn.dataset.id;
      const confirmed = await aceConfirm({
        title: "Delete comment?",
        message: "This class comment will be permanently removed.",
        confirmText: "Delete",
        variant: "danger"
      });
      if (!confirmed) return;

      try {
        const body = new URLSearchParams({ classroomId, commentId });
        const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/comment/delete`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8", "Accept": "application/json" },
          body: body.toString()
        });
        const data = await readAnnouncementResponse(res);
        if (!res.ok || data?.success === false) {
          throw new Error(data?.error || data?.message || "Failed to delete comment.");
        }
        modalCommentsList.querySelector(`.fb-comment-thread[data-comment-id="${commentId}"]`)?.remove();
        const dataTemplate = document.getElementById(`post-comments-data-${activeCommentsPostId}`);
        dataTemplate?.content.querySelector(`.comment-item-data[data-id="${commentId}"]`)?.remove();
        syncPostCommentCountInDom(activeCommentsPostId, -1);
        aceToast("Comment deleted.", "success");
      } catch (err) {
        aceToast(err.message || "Failed to delete comment.", "error");
      }
    }
  });

  // =========================================================================
  // 6b. Submit Comment Inside Modal via AJAX (No Reload)
  // =========================================================================
  modalCommentForm?.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!activeCommentsPostId || !modalCommentEditor) return;

    const text = extractCommentPlainText(modalCommentEditor);
    if (!text) return;

    const formData = new URLSearchParams({
      classroomId,
      announcementId: activeCommentsPostId,
      commentText: text
    });

    try {
      const res = await fetch(`${CONTEXT_PATH}/classroom/api/announcements/comment`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
        body: formData.toString()
      });
      const cmt = await res.json();
      if (!res.ok) throw new Error(cmt.error || "Failed to send comment");

      modalCommentsList.insertAdjacentHTML("beforeend", renderCommentHTML(cmt));

      // Save new comment in hidden <template> so reopening modal keeps it
      const dataTemplate = document.getElementById(`post-comments-data-${activeCommentsPostId}`);
      if (dataTemplate) {
        const itemDiv = document.createElement("div");
        itemDiv.className = "comment-item-data";
        itemDiv.dataset.id = cmt.id;
        itemDiv.dataset.userId = cmt.userId ?? currentUserId ?? "";
        itemDiv.dataset.edited = String(Boolean(cmt.edited));
        itemDiv.dataset.initial = cmt.userInitial ?? "";
        itemDiv.dataset.author = cmt.userName ?? "";
        itemDiv.dataset.time = cmt.createdAtFormatted ?? "";
        itemDiv.textContent = cmt.commentText ?? "";
        dataTemplate.content.appendChild(itemDiv);
      }

      // Update card footer count ("Add comment" -> "1 class comment" -> "2 class comments")
      const card = document.querySelector(`.post-card[data-post-id="${activeCommentsPostId}"]`);
      const footer = card?.querySelector(".post-comments-footer");
      const labelEl = card?.querySelector(".comment-trigger-label");
      const currentCount = parseInt(footer?.dataset.commentCount, 10) || 0;
      const nextCount = currentCount + 1;
      if (footer) footer.dataset.commentCount = String(nextCount);
      if (labelEl) labelEl.textContent = formatCommentTriggerLabel(nextCount);

      modalCommentEditor.innerHTML = "";
      modalCommentSendBtn?.classList.remove("is-active");
      syncCommentToolbarState();
    } catch (err) {
      aceToast(err.message, "error");
    }
  });

  // =========================================================================
  // 7. HTML Builders for Instant DOM Injection
  // =========================================================================
  const renderAttachmentHTML = (att) => {
    if (att.attachmentType === "YOUTUBE") {
      const vid = escapeHtml(att.youtubeVideoId);
      const url = escapeHtml(att.url);
      const title = escapeHtml(att.title || "YouTube video");
      return `
        <a href="${url}" target="_blank" rel="noopener noreferrer"
           class="post-attachment-card ann-attachment-card att-youtube"
           data-att-type="YOUTUBE"
           data-att-title="${title}"
           data-att-url="${url}"
           data-youtube-id="${vid}">
          <div class="att-thumb-box">
            <img src="https://img.youtube.com/vi/${vid}/hqdefault.jpg" alt="${title}" loading="lazy">
            <span class="att-yt-play" aria-hidden="true">▶</span>
          </div>
          <div class="att-card-info">
            <span class="att-card-title">${title}</span>
            <span class="att-card-meta">YouTube video</span>
          </div>
        </a>`;
    }

    if (att.attachmentType === "FILE") {
      const dlUrl = `${CONTEXT_PATH}${att.downloadUrl || ""}`;
      const forceDlUrl = `${dlUrl}?download=true`;
      const name = escapeHtml(att.originalFileName || att.title || "File");
      const size = escapeHtml(att.fileSizeFormatted || "");
      const mime = escapeHtml(att.mimeType || "");
      return `
        <div class="post-attachment-card att-file">
          <a href="${dlUrl}" target="_blank" rel="noopener"
             class="att-file-main ann-attachment-card"
             data-att-type="FILE"
             data-att-title="${name}"
             data-att-url="${dlUrl}"
             data-att-download-url="${forceDlUrl}"
             data-att-mime="${mime}"
             data-att-size="${size}">
            <div class="att-icon-badge att-icon-file" aria-hidden="true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
              </svg>
            </div>
            <div class="att-card-info">
              <span class="att-card-title">${name}</span>
              <span class="att-card-meta">${size}</span>
            </div>
          </a>
          <a href="${forceDlUrl}" class="att-download-link" title="Download file" aria-label="Download file" download>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
              <polyline points="7 10 12 15 17 10"/>
              <line x1="12" y1="15" x2="12" y2="3"/>
            </svg>
          </a>
        </div>`;
    }

    const linkUrl = escapeHtml(att.url);
    const linkTitle = escapeHtml(att.title || att.url);
    return `
      <a href="${linkUrl}" target="_blank" rel="noopener noreferrer" class="post-attachment-card att-link">
        <div class="att-icon-badge att-icon-link" aria-hidden="true">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/>
            <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/>
          </svg>
        </div>
        <div class="att-card-info">
          <span class="att-card-title">${linkTitle}</span>
          <span class="att-card-meta">${linkUrl}</span>
        </div>
      </a>`;
  };

  const renderPostCardHTML = (post) => {
    const isInstructor = Boolean(post.instructorPost) || String(post.authorId) === String(teacherId);
    const isCoTeacher = String(post.authorRole || "").toUpperCase() === "TEACHER";
    const roleBadgeHtml = isCoTeacher
      ? '<span class="role-badge-coteacher">Co-teacher</span>'
      : (isInstructor
        ? '<span class="role-badge-instructor">Teacher</span>'
        : '<span class="role-badge-student">Student</span>');
    const isOwnPost = String(post.authorId) === String(currentUserId);
    const canDelete = isOwnPost || isTeacher;
    const isDraft = post.status === "Draft";
    const count = post.commentCount ?? 0;
    const attachments = Array.isArray(post.attachments) ? post.attachments : [];
    const recipientNames = Array.isArray(post.recipientNames) ? post.recipientNames : [];
    const targetBadge = post.targetAllStudents === false
      ? `<span class="post-target-badge" title="${escapeHtml(recipientNames.join(", "))}">For ${post.recipientCount} ${post.recipientCount === 1 ? "student" : "students"}</span>`
      : "";

    const commentsDataHtml = (Array.isArray(post.comments) ? post.comments : []).map((cmt) => `
      <div class="comment-item-data"
           data-id="${cmt.id}"
           data-user-id="${cmt.userId ?? ""}"
           data-edited="${Boolean(cmt.edited)}"
           data-initial="${escapeHtml(cmt.userInitial)}"
           data-author="${escapeHtml(cmt.userName)}"
           data-time="${escapeHtml(cmt.createdAtFormatted)}">${escapeHtml(cmt.commentText)}</div>
    `).join("");

    return `
      <article class="post-card ${isDraft ? "is-draft-card" : ""}"
               id="post-${post.id}"
               data-post-id="${post.id}"
               data-author-id="${post.authorId}"
               data-author-name="${escapeHtml(post.authorName)}">
        <header class="post-header" style="display:flex; justify-content:space-between; align-items:flex-start;">
          <div class="post-author-info">
            <div class="avatar-circle">${escapeHtml(post.authorInitial)}</div>
            <div>
              <div class="post-author-row">
                <span class="post-author-name">${escapeHtml(post.authorName)}</span>
                ${roleBadgeHtml}
                ${isDraft ? '<span class="post-status-badge post-status-draft">Draft</span>' : ""}
                ${targetBadge}
              </div>
              <span class="post-timestamp">${escapeHtml(post.createdAtFormatted)}</span>
            </div>
          </div>
          <div class="post-header-actions">
            ${isDraft && isOwnPost ? `<button type="button" class="btn-publish-draft" data-id="${post.id}">Publish now</button>` : ""}
            <div class="post-menu-wrapper">
              <button type="button" class="icon-btn-sm post-menu-btn"
                      aria-haspopup="true" aria-expanded="false"
                      aria-label="Post options" title="More options">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                  <circle cx="12" cy="5" r="2" />
                  <circle cx="12" cy="12" r="2" />
                  <circle cx="12" cy="19" r="2" />
                </svg>
              </button>
              <div class="post-dropdown-menu hidden">
                ${isOwnPost ? `
                  <button type="button" class="post-dropdown-item edit-post-btn" data-id="${post.id}">Edit</button>
                  <button type="button" class="post-dropdown-item move-post-top-btn" data-id="${post.id}">Move to top</button>
                ` : ""}
                <button type="button" class="post-dropdown-item copy-post-link-btn" data-id="${post.id}">Copy link</button>
                ${!isOwnPost ? `<button type="button" class="post-dropdown-item report-post-btn" data-id="${post.id}" data-author="${escapeHtml(post.authorName)}">Report abuse</button>` : ""}
                ${canDelete ? `<button type="button" class="post-dropdown-item is-danger delete-post-btn" data-id="${post.id}">Delete</button>` : ""}
              </div>
            </div>
          </div>
        </header>
        <div class="post-body">
          ${post.content ? `<div class="post-rich-content">${post.content}</div>` : ""}
          ${attachments.length > 0 ? `<div class="post-attachments-list">${attachments.map(renderAttachmentHTML).join("")}</div>` : ""}
        </div>
        <div class="post-comments-footer" data-comment-count="${count}">
          <button type="button" class="open-comments-modal-btn" data-post-id="${post.id}">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
            </svg>
            <span class="comment-trigger-label">${formatCommentTriggerLabel(count)}</span>
          </button>
          <template class="post-comments-data" id="post-comments-data-${post.id}">${commentsDataHtml}</template>
        </div>
      </article>`;
  };

  const renderCommentHTML = (cmt) => {
    const isOwnComment = String(cmt.userId) === String(currentUserId);
    const canEditComment = isOwnComment && !isMuted;
    const canDeleteComment = isOwnComment || isTeacher;
    const hasActions = canEditComment || canDeleteComment;
    return `
      <div class="fb-comment-thread" data-comment-id="${cmt.id}">
        <div class="avatar-circle-sm">${escapeHtml(cmt.userInitial)}</div>
        <div class="fb-comment-body">
          <div class="fb-comment-header-row">
            <div class="fb-comment-header">
              <span class="fb-comment-author">${escapeHtml(cmt.userName)}</span>
              <span class="fb-comment-dot">•</span>
              <span class="fb-comment-time">${escapeHtml(cmt.createdAtFormatted)}</span>
              ${cmt.edited ? '<span class="fb-comment-edited">(Edited)</span>' : ""}
            </div>
            ${hasActions ? `
              <div class="comment-menu-wrapper">
                <button type="button" class="icon-btn-sm comment-menu-btn" aria-haspopup="true" aria-expanded="false" aria-label="Comment options" title="Comment options">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                    <circle cx="12" cy="5" r="2" />
                    <circle cx="12" cy="12" r="2" />
                    <circle cx="12" cy="19" r="2" />
                  </svg>
                </button>
                <div class="comment-dropdown-menu hidden">
                  ${canEditComment ? `<button type="button" class="comment-dropdown-item edit-comment-btn" data-id="${cmt.id}">Edit</button>` : ""}
                  ${canDeleteComment ? `<button type="button" class="comment-dropdown-item is-danger delete-comment-btn" data-id="${cmt.id}">Delete</button>` : ""}
                </div>
              </div>
            ` : ""}
          </div>
          <p class="fb-comment-text">${escapeHtml(cmt.commentText)}</p>
        </div>
      </div>`;
  };
});
