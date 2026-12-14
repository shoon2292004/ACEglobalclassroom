<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<footer class="app-footer">
  <div class="footer-links">
    <span>© 2026 Global Classroom</span>
    <span>•</span>
    <a href="#">Privacy</a>
    <span>•</span>
    <a href="#">Help</a>
  </div>

  <div class="timezone-pill">
    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="color: var(--primary);" aria-hidden="true">
      <circle cx="12" cy="12" r="10" />
      <polyline points="12 6 12 12 16 14" />
    </svg>
    <span>${not empty sessionScope.userTimezone ? sessionScope.userTimezone : 'Asia/Yangon (UTC+06:30)'}</span>
  </div>
</footer>
