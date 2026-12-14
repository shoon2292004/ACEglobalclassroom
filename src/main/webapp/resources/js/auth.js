document.addEventListener('DOMContentLoaded', function () {
    const toggleButtons = document.querySelectorAll('[data-toggle-password]');

    const eyeOpenSvg = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>';
    const eyeClosedSvg = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>';

    toggleButtons.forEach(function (button) {
        button.addEventListener('click', function () {
            const targetId = button.getAttribute('data-toggle-password');
            const input = document.getElementById(targetId);

            if (!input) {
                return;
            }

            const icon = button.querySelector('.material-symbols-outlined');
            if (input.type === 'password') {
                input.type = 'text';
                if (icon) {
                    icon.textContent = 'visibility_off';
                } else {
                    button.innerHTML = eyeClosedSvg;
                }
                button.setAttribute('aria-label', 'Hide password');
                button.setAttribute('aria-pressed', 'true');
            } else {
                input.type = 'password';
                if (icon) {
                    icon.textContent = 'visibility';
                } else {
                    button.innerHTML = eyeOpenSvg;
                }
                button.setAttribute('aria-label', 'Show password');
                button.setAttribute('aria-pressed', 'false');
            }
        });
    });

    const tzInput = document.getElementById('register-timezone') || document.getElementById('browser-timezone');
    if (tzInput) {
        let detectedTz = 'UTC';
        if (typeof Intl !== 'undefined' && Intl.DateTimeFormat) {
            try {
                const resolvedTz = Intl.DateTimeFormat().resolvedOptions().timeZone;
                if (resolvedTz && resolvedTz.trim()) {
                    detectedTz = resolvedTz.trim();
                }
            } catch (e) {
                detectedTz = 'UTC';
            }
        }
        tzInput.value = detectedTz;
    }

    // Forgot-password 60s resend cooldown
    const resendBtn = document.getElementById('resend-reset-btn');
    if (resendBtn) {
        let remaining = parseInt(resendBtn.getAttribute('data-cooldown') || '60', 10);
        const renderCooldown = () => {
            if (remaining <= 0) {
                resendBtn.disabled = false;
                resendBtn.textContent = 'Resend link';
                return false;
            }
            resendBtn.disabled = true;
            resendBtn.textContent = `Resend in ${remaining}s`;
            return true;
        };
        if (renderCooldown()) {
            const timer = setInterval(() => {
                remaining -= 1;
                if (!renderCooldown()) {
                    clearInterval(timer);
                }
            }, 1000);
        }
    }

    // Reset-password MM:SS remaining validity timer
    const expiryPill = document.getElementById('reset-expiry-pill');
    const expiryTimeEl = document.getElementById('reset-expiry-time');
    const resetForm = document.getElementById('reset-password-form');
    const expiredCard = document.getElementById('reset-expired-card');
    if (expiryPill && expiryTimeEl) {
        let secLeft = parseInt(expiryPill.getAttribute('data-remaining-seconds') || '0', 10);
        const renderRemaining = () => {
            if (secLeft <= 0) {
                expiryTimeEl.textContent = '00:00';
                expiryPill.classList.add('hidden');
                if (resetForm) {
                    resetForm.querySelectorAll('input, button').forEach(function (el) {
                        el.disabled = true;
                    });
                    resetForm.classList.add('hidden');
                }
                if (expiredCard) expiredCard.classList.remove('hidden');
                return false;
            }
            const mins = String(Math.floor(secLeft / 60)).padStart(2, '0');
            const secs = String(secLeft % 60).padStart(2, '0');
            expiryTimeEl.textContent = `${mins}:${secs}`;
            if (secLeft <= 120) {
                expiryPill.classList.add('is-urgent');
            }
            return true;
        };
        if (renderRemaining()) {
            const timer = setInterval(() => {
                secLeft -= 1;
                if (!renderRemaining()) {
                    clearInterval(timer);
                }
            }, 1000);
        }
    }
});
