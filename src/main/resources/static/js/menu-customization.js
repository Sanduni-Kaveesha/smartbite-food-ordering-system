/**
 * menu-customization.js
 * Handles the customization preview interactions on /menu/{id}/customize
 *
 * - Collects selected option IDs (radio for SINGLE groups, checkbox for MULTIPLE)
 * - POSTs to /api/customization/calculate — backend calculates price
 * - Updates the Order Summary panel with live results
 *
 * Price source of truth: always the backend. This file never calculates prices.
 */

document.addEventListener('DOMContentLoaded', function () {

    const jsData  = document.getElementById('jsData');
    const calcBtn = document.getElementById('calcBtn');
    if (!jsData || !calcBtn) return;

    const menuItemId = jsData.dataset.itemId;

    // Calculate on button click
    calcBtn.addEventListener('click', function () {
        calcBtn.disabled = true;
        calcBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Calculating...';
        calculate();
    });

    // Auto-recalculate on any selection change (debounced)
    document.querySelectorAll('.cust-radio, .cust-check').forEach(input => {
        input.addEventListener('change', function () {
            clearTimeout(window._custTimer);
            window._custTimer = setTimeout(calculate, 400);
        });
    });

    // ── Core calculate function ──────────────────────────────────────
    function calculate() {
        const optionIds = collectSelectedIds();
        hideError();

        fetch('/api/customization/calculate', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ menuItemId: parseInt(menuItemId), optionIds: optionIds })
        })
        .then(res => {
            if (!res.ok && res.status !== 400) throw new Error('Server error ' + res.status);
            return res.json();
        })
        .then(data => {
            if (!data.valid) {
                showError(data.errorMessage || 'Validation error. Please check your selections.');
            } else {
                updateSummary(data);
            }
        })
        .catch(() => {
            showError('Could not calculate price. Please try again.');
        })
        .finally(() => {
            if (calcBtn) {
                calcBtn.disabled = false;
                calcBtn.innerHTML = '<i class="bi bi-calculator me-2"></i>Calculate Price';
            }
        });
    }

    // ── Collect selected IDs ─────────────────────────────────────────
    function collectSelectedIds() {
        const ids = [];
        document.querySelectorAll('.cust-radio:checked').forEach(r => ids.push(parseInt(r.value)));
        document.querySelectorAll('.cust-check:checked').forEach(c => ids.push(parseInt(c.value)));
        return ids;
    }

    // ── Update summary panel ─────────────────────────────────────────
    function updateSummary(data) {
        const fmt = val => 'Rs. ' + parseFloat(val).toLocaleString('en-LK', { maximumFractionDigits: 0 });

        const custTotal  = document.getElementById('customizationTotal');
        const finalEl    = document.getElementById('finalPrice');
        const summaryBox = document.getElementById('selectedSummaryBox');
        const listEl     = document.getElementById('selectedList');

        // Update prices
        if (custTotal) {
            const ct = parseFloat(data.customizationTotal) || 0;
            custTotal.textContent = ct > 0 ? '+ ' + fmt(ct) : 'Rs. 0';
            custTotal.style.color = ct > 0 ? 'var(--brand)' : '';
        }
        if (finalEl) finalEl.textContent = fmt(data.finalPrice);

        // Show selected options list
        if (summaryBox && listEl) {
            if (data.selectedOptions && data.selectedOptions.length > 0) {
                summaryBox.style.display = '';
                listEl.innerHTML = data.selectedOptions.map(opt => {
                    const price = parseFloat(opt.additionalPrice) > 0
                        ? `<span style="color:var(--brand);">+ Rs.${parseFloat(opt.additionalPrice).toLocaleString('en-LK',{maximumFractionDigits:0})}</span>`
                        : '<span class="text-muted">Included</span>';
                    return `<div class="d-flex justify-content-between py-1 border-bottom" style="border-color:#F0F0EE!important;">
                                <span class="text-muted">${escHtml(opt.name)}</span>
                                ${price}
                            </div>`;
                }).join('');
            } else {
                summaryBox.style.display = 'none';
            }
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────
    function showError(msg) {
        const el = document.getElementById('calcError');
        if (el) { el.textContent = msg; el.style.display = ''; }
    }
    function hideError() {
        const el = document.getElementById('calcError');
        if (el) el.style.display = 'none';
    }
    function escHtml(str) {
        return String(str).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
    }
});
