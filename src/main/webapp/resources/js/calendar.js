(function () {
  "use strict";

  var container = document.querySelector(".cal-container");
  if (!container) return;

  var viewerTz = container.dataset.viewerTimezone || "Asia/Yangon";
  var monthViewEl = document.getElementById("cal-month-view");
  var monthGridEl = document.getElementById("cal-month-grid");
  var weekViewEl = document.getElementById("cal-week-view");
  var periodLabelEl = document.getElementById("cal-period-label");
  var classFilterEl = document.getElementById("cal-class-filter");
  var dayModalEl = document.getElementById("cal-day-modal");
  var dayModalTitle = document.getElementById("cal-day-modal-title");
  var dayModalBody = document.getElementById("cal-day-modal-body");

  function pad2(n) {
    return n < 10 ? "0" + n : "" + n;
  }

  function toYmd(y, mZeroBased, d) {
    var dt = new Date(Date.UTC(y, mZeroBased, d));
    return dt.getUTCFullYear() + "-" + pad2(dt.getUTCMonth() + 1) + "-" + pad2(dt.getUTCDate());
  }

  function getTodayYmdInZone() {
    try {
      return new Intl.DateTimeFormat("en-CA", {
        timeZone: viewerTz,
        year: "numeric",
        month: "2-digit",
        day: "2-digit"
      }).format(new Date());
    } catch (e) {
      var now = new Date();
      return toYmd(now.getFullYear(), now.getMonth(), now.getDate());
    }
  }

  var todayYmd = getTodayYmdInZone();
  var todayParts = todayYmd.split("-");
  var anchorDate = new Date(Date.UTC(
    parseInt(todayParts[0], 10),
    parseInt(todayParts[1], 10) - 1,
    parseInt(todayParts[2], 10)
  ));
  var activeView = "month";

  // Read events from server-rendered DOM store
  var eventsByDate = {};
  document.querySelectorAll("#cal-events-store .js-cal-event").forEach(function (el) {
    var d = el.dataset.date;
    if (!d) return;
    if (!eventsByDate[d]) eventsByDate[d] = [];
    eventsByDate[d].push({
      assignmentId: el.dataset.assignmentId,
      className: el.dataset.className || "",
      title: el.dataset.title || "",
      date: d,
      time: el.dataset.time || "",
      due: el.dataset.due || "",
      status: el.dataset.status || "NOT_SUBMITTED",
      statusLabel: el.dataset.statusLabel || "",
      roleLabel: el.dataset.roleLabel || "",
      detailUrl: el.dataset.detailUrl || "#"
    });
  });

  function buildEventChip(ev, showStatus) {
    var a = document.createElement("a");
    a.className = "cal-event-chip st-" + ev.status;
    a.href = (window.CONTEXT_PATH || "") + ev.detailUrl;
    a.title = ev.className + " · " + ev.title + " (" + ev.time + ")";

    var title = document.createElement("span");
    title.className = "cal-chip-title";
    title.textContent = ev.title;

    var meta = document.createElement("span");
    meta.className = "cal-chip-meta";
    meta.textContent = ev.time + " · " + ev.className + (showStatus ? " (" + ev.statusLabel + ")" : "");

    a.appendChild(title);
    a.appendChild(meta);
    return a;
  }

  function openDayModal(ymd, dayEvents) {
    if (!dayModalEl || !dayModalTitle || !dayModalBody) return;
    dayModalTitle.textContent = "Deadlines — " + ymd;
    dayModalBody.innerHTML = "";
    var list = document.createElement("div");
    list.style.display = "flex";
    list.style.flexDirection = "column";
    list.style.gap = "8px";
    dayEvents.forEach(function (ev) {
      list.appendChild(buildEventChip(ev, true));
    });
    dayModalBody.appendChild(list);
    dayModalEl.classList.add("is-open");
  }

  document.querySelectorAll(".js-close-day-modal").forEach(function (btn) {
    btn.addEventListener("click", function () {
      if (dayModalEl) dayModalEl.classList.remove("is-open");
    });
  });
  if (dayModalEl) {
    dayModalEl.addEventListener("click", function (e) {
      if (e.target === dayModalEl) dayModalEl.classList.remove("is-open");
    });
  }

  var MONTH_NAMES = [
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
  ];
  var DAY_NAMES = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];

  function renderMonth() {
    if (!monthGridEl) return;
    var y = anchorDate.getUTCFullYear();
    var m = anchorDate.getUTCMonth();
    if (periodLabelEl) {
      periodLabelEl.textContent = MONTH_NAMES[m] + " " + y;
    }

    var firstDay = new Date(Date.UTC(y, m, 1));
    var startOffset = firstDay.getUTCDay();
    var startDate = new Date(Date.UTC(y, m, 1 - startOffset));

    monthGridEl.innerHTML = "";
    for (var i = 0; i < 42; i++) {
      var cellDate = new Date(Date.UTC(
        startDate.getUTCFullYear(),
        startDate.getUTCMonth(),
        startDate.getUTCDate() + i
      ));
      var cy = cellDate.getUTCFullYear();
      var cm = cellDate.getUTCMonth();
      var cd = cellDate.getUTCDate();
      var ymd = toYmd(cy, cm, cd);

      var cell = document.createElement("div");
      cell.className = "cal-day-cell";
      if (cm !== m) cell.classList.add("is-outside");
      if (ymd === todayYmd) cell.classList.add("is-today");

      var num = document.createElement("span");
      num.className = "cal-day-num";
      num.textContent = String(cd);
      cell.appendChild(num);

      var dayEvents = eventsByDate[ymd] || [];
      var maxShown = 3;
      dayEvents.slice(0, maxShown).forEach(function (ev) {
        cell.appendChild(buildEventChip(ev, false));
      });
      if (dayEvents.length > maxShown) {
        var moreBtn = document.createElement("button");
        moreBtn.type = "button";
        moreBtn.className = "cal-more-btn";
        moreBtn.textContent = "+" + (dayEvents.length - maxShown) + " more";
        (function (targetYmd, list) {
          moreBtn.addEventListener("click", function () {
            openDayModal(targetYmd, list);
          });
        })(ymd, dayEvents);
        cell.appendChild(moreBtn);
      }

      monthGridEl.appendChild(cell);
    }
  }

  function renderWeek() {
    if (!weekViewEl) return;
    var dayOfWeek = anchorDate.getUTCDay();
    var weekStart = new Date(Date.UTC(
      anchorDate.getUTCFullYear(),
      anchorDate.getUTCMonth(),
      anchorDate.getUTCDate() - dayOfWeek
    ));
    var weekEnd = new Date(Date.UTC(
      weekStart.getUTCFullYear(),
      weekStart.getUTCMonth(),
      weekStart.getUTCDate() + 6
    ));

    if (periodLabelEl) {
      periodLabelEl.textContent =
        MONTH_NAMES[weekStart.getUTCMonth()].slice(0, 3) + " " + weekStart.getUTCDate() +
        " – " +
        MONTH_NAMES[weekEnd.getUTCMonth()].slice(0, 3) + " " + weekEnd.getUTCDate() + ", " + weekEnd.getUTCFullYear();
    }

    weekViewEl.innerHTML = "";
    for (var i = 0; i < 7; i++) {
      var d = new Date(Date.UTC(
        weekStart.getUTCFullYear(),
        weekStart.getUTCMonth(),
        weekStart.getUTCDate() + i
      ));
      var ymd = toYmd(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate());

      var col = document.createElement("div");
      col.className = "cal-week-col" + (ymd === todayYmd ? " is-today" : "");

      var head = document.createElement("div");
      head.className = "cal-week-head";

      var dayLabel = document.createElement("span");
      dayLabel.className = "cal-week-day";
      dayLabel.textContent = DAY_NAMES[i];

      var num = document.createElement("span");
      num.className = "cal-day-num";
      num.textContent = String(d.getUTCDate());
      if (ymd === todayYmd) {
        num.style.background = "#2563eb";
        num.style.color = "#ffffff";
      }

      head.appendChild(dayLabel);
      head.appendChild(num);
      col.appendChild(head);

      var dayEvents = eventsByDate[ymd] || [];
      if (dayEvents.length === 0) {
        var empty = document.createElement("div");
        empty.className = "cal-week-empty";
        empty.textContent = "No deadlines";
        col.appendChild(empty);
      } else {
        dayEvents.forEach(function (ev) {
          col.appendChild(buildEventChip(ev, true));
        });
      }

      weekViewEl.appendChild(col);
    }
  }

  function render() {
    if (activeView === "month") {
      if (monthViewEl) monthViewEl.style.display = "block";
      if (weekViewEl) weekViewEl.style.display = "none";
      renderMonth();
    } else {
      if (monthViewEl) monthViewEl.style.display = "none";
      if (weekViewEl) weekViewEl.style.display = "grid";
      renderWeek();
    }
  }

  document.getElementById("cal-today-btn")?.addEventListener("click", function () {
    anchorDate = new Date(Date.UTC(
      parseInt(todayParts[0], 10),
      parseInt(todayParts[1], 10) - 1,
      parseInt(todayParts[2], 10)
    ));
    render();
  });

  document.getElementById("cal-prev-btn")?.addEventListener("click", function () {
    if (activeView === "month") {
      anchorDate = new Date(Date.UTC(anchorDate.getUTCFullYear(), anchorDate.getUTCMonth() - 1, 1));
    } else {
      anchorDate = new Date(Date.UTC(anchorDate.getUTCFullYear(), anchorDate.getUTCMonth(), anchorDate.getUTCDate() - 7));
    }
    render();
  });

  document.getElementById("cal-next-btn")?.addEventListener("click", function () {
    if (activeView === "month") {
      anchorDate = new Date(Date.UTC(anchorDate.getUTCFullYear(), anchorDate.getUTCMonth() + 1, 1));
    } else {
      anchorDate = new Date(Date.UTC(anchorDate.getUTCFullYear(), anchorDate.getUTCMonth(), anchorDate.getUTCDate() + 7));
    }
    render();
  });

  document.querySelectorAll("[data-cal-view]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      activeView = btn.dataset.calView || "month";
      document.querySelectorAll("[data-cal-view]").forEach(function (b) {
        b.classList.toggle("is-active", b === btn);
      });
      render();
    });
  });

  if (classFilterEl) {
    classFilterEl.addEventListener("change", function () {
      var cid = classFilterEl.value;
      window.location.href = (window.CONTEXT_PATH || "") + "/calendar" + (cid ? "?classroomId=" + encodeURIComponent(cid) : "");
    });
  }

  render();
})();
