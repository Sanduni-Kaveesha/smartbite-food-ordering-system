// SmartBite Kitchen Frontend Application

const API_BASE = '/api';

// State
let allOrders = [];
let allStaffMembers = [];
let allKitchenTasks = [];
let activeTab = 'history'; // 'history' | 'live' | 'staff'
let searchTerm = '';
let statusFilter = 'ALL';
let typeFilter = 'ALL';
let historySearchTerm = '';
let historyPeriodFilter = 'ALL';
let historyTypeFilter = 'ALL';
let taskSearchTerm = '';
let taskCategoryFilter = 'ALL';
let taskStatusFilter = 'ALL';

let selectedOrder = null;
let editingOrder = null;
let editingTask = null;

// Menu items for auto-suggest
const DUMMY_MENU = [
  "Chicken Burger", "Cheese Burger", "Beef Burger",
  "Cheese Pizza", "Chicken Pizza", "Vegetable Pizza",
  "Chicken Kottu", "Cheese Kottu", "Mixed Kottu",
  "Fried Rice", "Nasi Goreng",
  "Coca Cola", "Sprite", "Fanta", "Iced Coffee"
];

// ── Tab Switching ─────────────────────────────────────────────
function switchKitchenTab(tab) {
  activeTab = tab;
  sessionStorage.setItem('kitchen_active_tab', tab);

  const tabLiveBtn = document.getElementById('tabLiveBtn');
  const tabHistoryBtn = document.getElementById('tabHistoryBtn');
  const tabStaffBtn = document.getElementById('tabStaffBtn');

  const viewLive = document.getElementById('viewLive');
  const viewHistory = document.getElementById('viewHistory');
  const viewStaff = document.getElementById('viewStaff');
  const headerSubtitle = document.getElementById('headerSubtitle');

  // Deactivate all tabs
  [tabLiveBtn, tabHistoryBtn, tabStaffBtn].forEach(btn => {
    if (btn) btn.classList.remove('active');
  });

  // Hide all views
  [viewLive, viewHistory, viewStaff].forEach(v => {
    if (v) v.style.display = 'none';
  });

  if (tab === 'history') {
    if (tabHistoryBtn) tabHistoryBtn.classList.add('active');
    if (viewHistory) viewHistory.style.display = 'block';
    if (headerSubtitle) headerSubtitle.textContent = 'Completed Orders History & Audits';
    renderHistoryTab();
  } else if (tab === 'staff') {
    if (tabStaffBtn) tabStaffBtn.classList.add('active');
    if (viewStaff) viewStaff.style.display = 'block';
    if (headerSubtitle) headerSubtitle.textContent = 'Staff Management & Preparation Tasks';
    renderStaffTab();
  } else {
    if (tabLiveBtn) tabLiveBtn.classList.add('active');
    if (viewLive) viewLive.style.display = 'block';
    if (headerSubtitle) headerSubtitle.textContent = 'Live Kitchen Board';
    renderDashboard();
  }

  if (window.lucide) {
    lucide.createIcons();
  }
}

// ── Time & Clock ─────────────────────────────────────────────
function initClock() {
  const dateEl = document.getElementById('clockDate');
  const timeEl = document.getElementById('clockTime');

  function update() {
    const now = new Date();
    if (dateEl) {
      dateEl.textContent = now.toLocaleDateString('en-US', {
        weekday: 'long',
        month: 'short',
        day: 'numeric'
      });
    }
    if (timeEl) {
      timeEl.textContent = now.toLocaleTimeString('en-US', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: true
      });
    }
  }

  update();
  setInterval(update, 1000);
}

// ── API Service: Orders ───────────────────────────────────────
async function fetchOrders() {
  try {
    const res = await fetch(`${API_BASE}/orders`, { cache: 'no-store' });
    if (!res.ok) {
      console.error('fetchOrders failed:', res.status);
      return;
    }
    const data = await res.json();
    allOrders = Array.isArray(data) ? data : [];
    
    if (activeTab === 'history') {
      renderHistoryTab();
    } else if (activeTab === 'live') {
      renderDashboard();
    }
  } catch (err) {
    console.error('Error fetching orders:', err);
  }
}

async function apiCreateOrder(payload) {
  const res = await fetch(`${API_BASE}/orders`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to create order');
  }
  return await res.json();
}

async function apiUpdateOrder(id, payload) {
  const res = await fetch(`${API_BASE}/orders/${id}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to update order');
  }
  return await res.json();
}

async function apiDeleteOrder(id) {
  const res = await fetch(`${API_BASE}/orders/${id}`, {
    method: 'DELETE'
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to delete order');
  }
}

// ── API Service: Staff Management (CRUD) ─────────────────────
async function fetchStaffMembers() {
  try {
    const res = await fetch(`${API_BASE}/kitchen/staff`, { cache: 'no-store' });
    if (res.ok) {
      const data = await res.json();
      allStaffMembers = Array.isArray(data) ? data : [];
      populateStaffDropdowns();
      if (activeTab === 'staff') {
        renderStaffMembersGrid();
      }
    }
  } catch (err) {
    console.error('Error fetching kitchen staff:', err);
  }
}

async function fetchKitchenTasks() {
  try {
    const res = await fetch(`${API_BASE}/kitchen/tasks`, { cache: 'no-store' });
    if (res.ok) {
      const data = await res.json();
      allKitchenTasks = Array.isArray(data) ? data : [];
      if (activeTab === 'staff') {
        renderTasksTable();
        fetchStaffManagementStats();
      }
    }
  } catch (err) {
    console.error('Error fetching kitchen tasks:', err);
  }
}

async function fetchStaffManagementStats() {
  try {
    const res = await fetch(`${API_BASE}/kitchen/staff/stats`, { cache: 'no-store' });
    if (res.ok) {
      const stats = await res.json();
      const totalEl = document.getElementById('statStaffTotal');
      const assignedEl = document.getElementById('statStaffAssigned');
      const inPrepEl = document.getElementById('statStaffInPrep');
      const completedEl = document.getElementById('statStaffCompletedToday');

      if (totalEl) totalEl.textContent = stats.totalStaff ?? (allStaffMembers.length || 5);
      if (assignedEl) assignedEl.textContent = stats.activeAssignments ?? 0;
      if (inPrepEl) inPrepEl.textContent = stats.inPreparation ?? 0;
      if (completedEl) completedEl.textContent = stats.completedToday ?? 0;
    }
  } catch (err) {
    console.error('Error fetching staff stats:', err);
  }
}

async function apiCreateKitchenTask(payload) {
  const res = await fetch(`${API_BASE}/kitchen/tasks`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to assign kitchen task');
  }
  return await res.json();
}

async function apiUpdateKitchenTask(id, payload) {
  const res = await fetch(`${API_BASE}/kitchen/tasks/${id}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to update task');
  }
  return await res.json();
}

async function apiDeleteKitchenTask(id) {
  const res = await fetch(`${API_BASE}/kitchen/tasks/${id}`, {
    method: 'DELETE'
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to remove task');
  }
}

// ── Helpers ──────────────────────────────────────────────────
function formatElapsed(order) {
  const start = order.preparing_at || order.preparingAt || order.created_at || order.createdAt;
  if (!start) return '0m';

  const startTime = new Date(start).getTime();
  const status = order.status;
  if (status === 'COMPLETED' || status === 'CANCELLED') {
    const end = order.completed_at || order.completedAt || order.cancelled_at || order.cancelledAt || new Date().toISOString();
    const diffMs = Math.max(0, new Date(end).getTime() - startTime);
    return `${Math.floor(diffMs / 60000)}m`;
  }

  const now = new Date().getTime();
  const diffMs = Math.max(0, now - startTime);
  const mins = Math.floor(diffMs / 60000);
  if (mins < 60) return `${mins}m`;
  const hours = Math.floor(mins / 60);
  return `${hours}h ${mins % 60}m`;
}

function formatDateDisplay(isoString) {
  if (!isoString) return '--';
  const d = new Date(isoString);
  return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: true });
}

function formatFullDateTime(isoString) {
  if (!isoString) return '--';
  const d = new Date(isoString);
  return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }) + ', ' +
         d.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit', hour12: true });
}

function calculatePrepMinutes(order) {
  if (order.prep_duration_minutes !== undefined && order.prep_duration_minutes !== null) {
    return order.prep_duration_minutes;
  }
  if (order.prepDurationMinutes !== undefined && order.prepDurationMinutes !== null) {
    return order.prepDurationMinutes;
  }
  const start = order.preparing_at || order.preparingAt || order.created_at || order.createdAt;
  const end = order.completed_at || order.completedAt || order.updated_at || order.updatedAt;
  if (!start || !end) return 0;
  const diffMs = Math.max(0, new Date(end).getTime() - new Date(start).getTime());
  return Math.round(diffMs / 60000);
}

// ── Tab 1: Completed Orders History ──────────────────────────
function renderHistoryTab() {
  renderHistoryStats();
  renderHistoryTable();
}

async function renderHistoryStats() {
  try {
    const res = await fetch(`${API_BASE}/orders/stats`, { cache: 'no-store' });
    if (res.ok) {
      const stats = await res.json();
      const totalComp = stats.total_completed ?? stats.totalCompleted ?? 0;
      const compToday = stats.completed_today ?? stats.completedToday ?? 0;
      const avgPrep = stats.avg_prep_time_minutes ?? stats.avgPrepTimeMinutes ?? 0;

      const totalEl = document.getElementById('historyStatTotalCompleted');
      const todayEl = document.getElementById('historyStatCompletedToday');
      const avgEl = document.getElementById('historyStatAvgPrep');

      if (totalEl) totalEl.textContent = totalComp;
      if (todayEl) todayEl.textContent = compToday;
      if (avgEl) avgEl.textContent = avgPrep > 0 ? `${avgPrep} min` : '--';
      return;
    }
  } catch (err) {
    console.debug('Failed to fetch server stats for history, calculating locally:', err);
  }

  // Local fallback
  const completedOrders = allOrders.filter(o => o.status === 'COMPLETED');
  const todayStr = new Date().toISOString().split('T')[0];
  const completedToday = completedOrders.filter(o => {
    const comp = o.completed_at || o.completedAt || o.updated_at || o.updatedAt;
    return comp && comp.startsWith(todayStr);
  }).length;

  const prepMinsList = completedOrders.map(o => calculatePrepMinutes(o)).filter(m => m >= 0);
  const avgPrep = prepMinsList.length > 0 ? Math.round(prepMinsList.reduce((a, b) => a + b, 0) / prepMinsList.length) : 0;

  const totalEl = document.getElementById('historyStatTotalCompleted');
  const todayEl = document.getElementById('historyStatCompletedToday');
  const avgEl = document.getElementById('historyStatAvgPrep');

  if (totalEl) totalEl.textContent = completedOrders.length;
  if (todayEl) todayEl.textContent = completedToday;
  if (avgEl) avgEl.textContent = avgPrep > 0 ? `${avgPrep} min` : '--';
}

function renderHistoryTable() {
  const tbody = document.getElementById('historyTableBody');
  if (!tbody) return;

  const completedOrders = allOrders.filter(o => o.status === 'COMPLETED');

  const filtered = completedOrders.filter(order => {
    const sTerm = historySearchTerm.trim().toLowerCase();
    const orderNum = (order.order_number || order.orderNumber || '').toLowerCase();
    const custName = (order.customer_name || order.customerName || '').toLowerCase();
    const matchesSearch = !sTerm || orderNum.includes(sTerm) || custName.includes(sTerm);

    const orderType = order.order_type || order.orderType || '';
    const matchesType = historyTypeFilter === 'ALL' || orderType.toLowerCase() === historyTypeFilter.toLowerCase();

    let matchesPeriod = true;
    const compTime = order.completed_at || order.completedAt || order.updated_at || order.updatedAt;
    if (compTime && historyPeriodFilter !== 'ALL') {
      const compDate = new Date(compTime);
      const now = new Date();
      if (historyPeriodFilter === 'TODAY') {
        matchesPeriod = compDate.toDateString() === now.toDateString();
      } else if (historyPeriodFilter === 'WEEK') {
        const weekAgo = new Date();
        weekAgo.setDate(now.getDate() - 7);
        matchesPeriod = compDate >= weekAgo;
      } else if (historyPeriodFilter === 'MONTH') {
        const monthAgo = new Date();
        monthAgo.setDate(now.getDate() - 30);
        matchesPeriod = compDate >= monthAgo;
      }
    }

    return matchesSearch && matchesType && matchesPeriod;
  }).sort((a, b) => {
    const timeA = new Date(a.completed_at || a.completedAt || a.updated_at || a.updatedAt || a.created_at).getTime();
    const timeB = new Date(b.completed_at || b.completedAt || b.updated_at || b.updatedAt || b.created_at).getTime();
    return timeB - timeA;
  });

  if (filtered.length === 0) {
    tbody.innerHTML = `
      <tr>
        <td colspan="8" style="text-align: center; color: #9ca3af; padding: 2.5rem;">
          No completed orders found matching current filters.
        </td>
      </tr>
    `;
    if (window.lucide) lucide.createIcons();
    return;
  }

  tbody.innerHTML = filtered.map(order => {
    const orderNum = escapeHtml(order.order_number || order.orderNumber || '');
    const orderType = order.order_type || order.orderType || 'Dine-in';
    const tableNum = order.table_number || order.tableNumber;
    const custName = order.customer_name || order.customerName || '-';

    let typeBadgeClass = 'badge-dinein';
    if (orderType === 'Takeaway') typeBadgeClass = 'badge-takeaway';
    if (orderType === 'Delivery') typeBadgeClass = 'badge-delivery';

    const tableLabel = (orderType === 'Dine-in' && tableNum) ? ` (Table ${escapeHtml(tableNum)})` : '';
    
    const items = order.items || [];
    let itemsSummary = items.map(i => `${i.quantity}× ${escapeHtml(i.item_name || i.itemName || '')}`).join(', ');
    if (itemsSummary.length > 55) {
      itemsSummary = itemsSummary.substring(0, 52) + '...';
    }
    if (!itemsSummary) itemsSummary = '-';

    const placedAt = formatDateDisplay(order.created_at || order.createdAt);
    const completedAt = formatDateDisplay(order.completed_at || order.completedAt || order.updated_at || order.updatedAt);
    const prepDuration = calculatePrepMinutes(order);

    return `
      <tr>
        <td><strong class="history-order-num">${orderNum}</strong></td>
        <td>
          <span class="order-type-badge ${typeBadgeClass}">
            ${escapeHtml(orderType)}${tableLabel}
          </span>
        </td>
        <td>${escapeHtml(custName)}</td>
        <td title="${items.map(i => `${i.quantity}× ${escapeHtml(i.item_name || i.itemName || '')}`).join(', ')}">
          ${itemsSummary}
        </td>
        <td>${placedAt}</td>
        <td>${completedAt}</td>
        <td>
          <span class="history-prep-duration">
            <i data-lucide="timer" style="width: 14px; height: 14px;"></i>
            ${prepDuration} min
          </span>
        </td>
        <td>
          <button class="btn-view-details" onclick="openDetailsModal('${order.id}')">
            <i data-lucide="eye" style="width: 14px; height: 14px;"></i>
            View Details
          </button>
        </td>
      </tr>
    `;
  }).join('');

  if (window.lucide) {
    lucide.createIcons();
  }
}

// ── Tab 2: Live Kitchen Board ─────────────────────────────────
function renderDashboard() {
  renderStats();
  renderKanban();
}

async function renderStats() {
  try {
    const res = await fetch(`${API_BASE}/orders/stats`, { cache: 'no-store' });
    if (res.ok) {
      const stats = await res.json();
      const activeEl = document.getElementById('statActiveOrders');
      const compEl = document.getElementById('statCompletedToday');
      const avgEl = document.getElementById('statAvgPrep');

      if (activeEl) activeEl.textContent = stats.active_orders ?? stats.activeOrders ?? 0;
      if (compEl) compEl.textContent = stats.completed_today ?? stats.completedToday ?? 0;
      const avg = stats.avg_prep_time_minutes ?? stats.avgPrepTimeMinutes ?? 0;
      if (avgEl) avgEl.textContent = avg > 0 ? `${avg} min` : '--';

      const recentContainer = document.getElementById('recentActivityList');
      const activityList = stats.recent_activity || stats.recentActivity || [];
      if (recentContainer && activityList.length > 0) {
        recentContainer.innerHTML = activityList.map(r => {
          let statusLabel = 'Created';
          const st = r.status || '';
          if (st === 'PREPARING') statusLabel = 'Preparing';
          else if (st === 'READY') statusLabel = 'Ready';
          else if (st === 'COMPLETED') statusLabel = 'Completed';
          else if (st === 'CANCELLED') statusLabel = 'Cancelled';

          return `
            <div class="activity-item">
              <span class="activity-item-number">${escapeHtml(r.order_number || r.orderNumber || '')}</span>
              <span class="activity-item-badge">${statusLabel}</span>
            </div>
          `;
        }).join('');
        return;
      }
    }
  } catch (err) {
    console.debug('Fetching server stats failed, using fallback:', err);
  }

  // Local fallback
  const activeOrders = allOrders.filter(o => ['NEW', 'PREPARING', 'READY'].includes(o.status)).length;
  const todayStr = new Date().toISOString().split('T')[0];
  const completedTodayOrders = allOrders.filter(o => 
    o.status === 'COMPLETED' && (o.completed_at || o.completedAt || o.updated_at || o.updatedAt || '').startsWith(todayStr)
  );
  const completedToday = completedTodayOrders.length;
  const prepMins = completedTodayOrders.map(o => calculatePrepMinutes(o)).filter(m => m >= 0);
  const avgPrep = prepMins.length > 0 ? Math.round(prepMins.reduce((a, b) => a + b, 0) / prepMins.length) : 0;

  const activeEl = document.getElementById('statActiveOrders');
  const compEl = document.getElementById('statCompletedToday');
  const avgEl = document.getElementById('statAvgPrep');

  if (activeEl) activeEl.textContent = activeOrders;
  if (compEl) compEl.textContent = completedToday;
  if (avgEl) avgEl.textContent = avgPrep > 0 ? `${avgPrep} min` : '--';

  const recentList = [...allOrders]
    .sort((a, b) => new Date(b.updated_at || b.updatedAt || b.created_at).getTime() - new Date(a.updated_at || a.updatedAt || a.created_at).getTime())
    .slice(0, 3);

  const recentContainer = document.getElementById('recentActivityList');
  if (recentContainer) {
    if (recentList.length === 0) {
      recentContainer.innerHTML = '<p style="color: #9ca3af; font-style: italic;">No recent activity</p>';
    } else {
      recentContainer.innerHTML = recentList.map(r => {
        let statusLabel = 'Created';
        if (r.status === 'PREPARING') statusLabel = 'Preparing';
        else if (r.status === 'READY') statusLabel = 'Ready';
        else if (r.status === 'COMPLETED') statusLabel = 'Completed';
        else if (r.status === 'CANCELLED') statusLabel = 'Cancelled';

        return `
          <div class="activity-item">
            <span class="activity-item-number">${escapeHtml(r.order_number || r.orderNumber || '')}</span>
            <span class="activity-item-badge">${statusLabel}</span>
          </div>
        `;
      }).join('');
    }
  }
}

function renderKanban() {
  const filtered = allOrders.filter(order => {
    const sTerm = searchTerm.toLowerCase();
    const orderNum = (order.order_number || order.orderNumber || '').toLowerCase();
    const custName = (order.customer_name || order.customerName || '').toLowerCase();
    const matchesSearch = !sTerm || orderNum.includes(sTerm) || custName.includes(sTerm);

    const matchesStatus = statusFilter === 'ALL' || order.status === statusFilter;
    const orderType = order.order_type || order.orderType || '';
    const matchesType = typeFilter === 'ALL' || orderType.toLowerCase() === typeFilter.toLowerCase();

    return matchesSearch && matchesStatus && matchesType;
  }).sort((a, b) => new Date(a.created_at || a.createdAt).getTime() - new Date(b.created_at || b.createdAt).getTime());

  const newOrders = filtered.filter(o => o.status === 'NEW');
  const preparingOrders = filtered.filter(o => o.status === 'PREPARING');
  const readyOrders = filtered.filter(o => o.status === 'READY');
  const completedOrders = filtered.filter(o => o.status === 'COMPLETED');

  renderColumn('colNewCards', 'countNew', newOrders);
  renderColumn('colPrepCards', 'countPrep', preparingOrders);
  renderColumn('colReadyCards', 'countReady', readyOrders);
  renderColumn('colCompCards', 'countComp', completedOrders);

  if (window.lucide) {
    lucide.createIcons();
  }
}

function renderColumn(containerId, countId, orders) {
  const countEl = document.getElementById(countId);
  const container = document.getElementById(containerId);
  if (countEl) countEl.textContent = orders.length;
  if (!container) return;

  if (orders.length === 0) {
    container.innerHTML = '<div class="empty-column-msg">No orders in this status</div>';
    return;
  }

  container.innerHTML = orders.map(order => createOrderCardHtml(order)).join('');
}

function createOrderCardHtml(order) {
  const orderType = order.order_type || order.orderType || 'Dine-in';
  let typeBadgeClass = 'badge-dinein';
  if (orderType === 'Takeaway') typeBadgeClass = 'badge-takeaway';
  if (orderType === 'Delivery') typeBadgeClass = 'badge-delivery';

  const tableNum = order.table_number || order.tableNumber;
  const tableInfo = (orderType === 'Dine-in' && tableNum) 
    ? `<span>• T${escapeHtml(tableNum)}</span>` 
    : '';

  const custName = order.customer_name || order.customerName;
  const customerHtml = custName ? `
    <div class="customer-tag">
      <i data-lucide="user" style="width: 14px; height: 14px;"></i>
      <span style="max-width: 150px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
        ${escapeHtml(custName)}
      </span>
    </div>
  ` : '';

  const items = order.items || [];
  const itemsHtml = items.map(item => `
    <div class="card-item-row">
      <div class="card-item-header">
        <span class="card-item-qty">${item.quantity}×</span>
        <span class="card-item-name">${escapeHtml(item.item_name || item.itemName || '')}</span>
      </div>
      ${item.customization ? `<span class="card-item-custom">${escapeHtml(item.customization)}</span>` : ''}
    </div>
  `).join('');

  const specialInstructions = order.special_instructions || order.specialInstructions;
  const specialInstructionsHtml = specialInstructions ? `
    <div class="special-instruction-box">
      <i data-lucide="alert-triangle" style="width: 16px; height: 16px;"></i>
      <div>
        <div class="special-instruction-title">Special Instruction</div>
        <div class="special-instruction-text">&quot;${escapeHtml(specialInstructions)}&quot;</div>
      </div>
    </div>
  ` : '';

  let actionButtonHtml = '';
  if (order.status === 'NEW') {
    actionButtonHtml = `<button class="btn-card-action" onclick="event.stopPropagation(); quickUpdateStatus('${order.id}', 'PREPARING')">Accept Order</button>`;
  } else if (order.status === 'PREPARING') {
    actionButtonHtml = `<button class="btn-card-action" onclick="event.stopPropagation(); quickUpdateStatus('${order.id}', 'READY')">Mark Ready</button>`;
  } else if (order.status === 'READY') {
    actionButtonHtml = `<button class="btn-card-action" onclick="event.stopPropagation(); quickUpdateStatus('${order.id}', 'COMPLETED')">Complete Order</button>`;
  } else if (order.status === 'COMPLETED') {
    actionButtonHtml = `<span class="status-tag-done">Done</span>`;
  } else if (order.status === 'CANCELLED') {
    actionButtonHtml = `<span class="status-tag-cancelled">Cancelled</span>`;
  }

  const elapsed = formatElapsed(order);
  const isPreparing = order.status === 'PREPARING';

  return `
    <div class="order-card ${order.status === 'CANCELLED' ? 'cancelled' : ''}" onclick="openDetailsModal('${order.id}')">
      <div class="card-top">
        <div>
          <div class="card-order-num">${escapeHtml(order.order_number || order.orderNumber || '')}</div>
          <div class="card-time">
            <i data-lucide="clock" style="width: 14px; height: 14px;"></i>
            <span>${formatDateDisplay(order.created_at || order.createdAt)}</span>
          </div>
        </div>
        <div class="order-type-badge ${typeBadgeClass}">
          ${escapeHtml(orderType)} ${tableInfo}
        </div>
      </div>

      ${customerHtml}

      <div class="card-items-box">
        ${itemsHtml}
      </div>

      ${specialInstructionsHtml}

      <div class="card-footer">
        <div class="elapsed-time ${isPreparing ? 'preparing' : ''}">
          <i data-lucide="clock" style="width: 16px; height: 16px;"></i>
          <span>${elapsed}</span>
        </div>
        ${actionButtonHtml}
      </div>
    </div>
  `;
}

async function quickUpdateStatus(orderId, newStatus) {
  try {
    await apiUpdateOrder(orderId, { status: newStatus });
    await fetchOrders();
  } catch (err) {
    alert('Failed to update status: ' + err.message);
  }
}

// ── Tab 3: Staff Management & Preparation Tasks (CRUD) ────────
function renderStaffTab() {
  fetchStaffMembers();
  fetchKitchenTasks();
  fetchStaffManagementStats();
}

function populateStaffDropdowns() {
  const staffSelect = document.getElementById('taskStaffSelect');
  const editStaffSelect = document.getElementById('editTaskStaffSelect');

  const optionsHtml = allStaffMembers.map(s => `
    <option value="${s.id}">${escapeHtml(s.fullName || s.full_name)} (${escapeHtml(s.primaryCategory || s.primary_category || 'Line Chef')})</option>
  `).join('');

  if (staffSelect) staffSelect.innerHTML = optionsHtml;
  if (editStaffSelect) editStaffSelect.innerHTML = optionsHtml;
}

function populateOrderDropdown() {
  const orderSelect = document.getElementById('taskOrderSelect');
  if (!orderSelect) return;

  const activeOrders = allOrders.filter(o => o.status !== 'COMPLETED' && o.status !== 'CANCELLED');
  let html = '<option value="">General Kitchen Preparation (No specific order)</option>';
  html += activeOrders.map(o => {
    const oNum = o.order_number || o.orderNumber;
    const oType = o.order_type || o.orderType;
    const table = o.table_number || o.tableNumber ? ` - Table ${o.table_number || o.tableNumber}` : '';
    return `<option value="${o.id}">${escapeHtml(oNum)} (${escapeHtml(oType)}${table})</option>`;
  }).join('');

  orderSelect.innerHTML = html;
}

// READ: Render the 5 line staff members
function renderStaffMembersGrid() {
  const container = document.getElementById('staffMembersGrid');
  if (!container) return;

  if (allStaffMembers.length === 0) {
    container.innerHTML = '<p style="color: #9ca3af; font-style: italic;">Loading kitchen staff members...</p>';
    return;
  }

  container.innerHTML = allStaffMembers.map(staff => {
    const name = staff.fullName || staff.full_name || 'Chef';
    const category = staff.primaryCategory || staff.primary_category || 'General Prep';
    const activeTasks = staff.activeTaskCount || staff.active_task_count || 0;
    const initials = name.split(' ').map(n => n[0]).join('').substring(0, 2);

    return `
      <div class="staff-card">
        <div class="staff-card-top">
          <div class="staff-card-avatar">${escapeHtml(initials)}</div>
          <div class="staff-card-info">
            <h4>${escapeHtml(name)}</h4>
            <span>${escapeHtml(staff.role || 'Kitchen Staff')}</span>
          </div>
        </div>

        <div>
          <span class="category-tag">${escapeHtml(category)}</span>
        </div>

        <div class="staff-card-stats">
          <span style="color: #6b7280;">Active Tasks:</span>
          <span class="task-count-badge ${activeTasks > 0 ? 'active' : ''}">${activeTasks} Tasks</span>
        </div>

        <button type="button" class="btn-assign-staff" onclick="openCreateTaskModal(${staff.id}, '${escapeHtml(category)}')">
          <i data-lucide="plus" style="width: 14px; height: 14px;"></i>
          Assign Task
        </button>
      </div>
    `;
  }).join('');

  if (window.lucide) {
    lucide.createIcons();
  }
}

// READ: Render preparation tasks table
function renderTasksTable() {
  const tbody = document.getElementById('tasksTableBody');
  if (!tbody) return;

  const filtered = allKitchenTasks.filter(task => {
    const sTerm = taskSearchTerm.trim().toLowerCase();
    const taskNum = (task.taskNumber || task.task_number || '').toLowerCase();
    const taskTitle = (task.taskTitle || task.task_title || '').toLowerCase();
    const staffName = (task.staffName || task.staff_name || '').toLowerCase();
    const category = (task.foodCategory || task.food_category || '').toLowerCase();

    const matchesSearch = !sTerm 
      || taskNum.includes(sTerm) 
      || taskTitle.includes(sTerm) 
      || staffName.includes(sTerm)
      || category.includes(sTerm);

    const matchesCategory = taskCategoryFilter === 'ALL' 
      || (task.foodCategory || task.food_category || '').toLowerCase().includes(taskCategoryFilter.toLowerCase());

    const matchesStatus = taskStatusFilter === 'ALL' 
      || (task.status || '').toUpperCase() === taskStatusFilter.toUpperCase();

    return matchesSearch && matchesCategory && matchesStatus;
  });

  if (filtered.length === 0) {
    tbody.innerHTML = `
      <tr>
        <td colspan="9" style="text-align: center; color: #9ca3af; padding: 2.5rem;">
          No kitchen preparation tasks found matching current filters.
        </td>
      </tr>
    `;
    if (window.lucide) lucide.createIcons();
    return;
  }

  tbody.innerHTML = filtered.map(task => {
    const taskNum = escapeHtml(task.taskNumber || task.task_number || '');
    const title = escapeHtml(task.taskTitle || task.task_title || '');
    const category = escapeHtml(task.foodCategory || task.food_category || 'General');
    const orderNum = escapeHtml(task.orderNumber || task.order_number || 'General Prep');
    const chefName = escapeHtml(task.staffName || task.staff_name || 'Unassigned');
    const priority = task.priority || 'NORMAL';
    const status = task.status || 'ASSIGNED';
    const estMinutes = task.estimatedMinutes || task.estimated_minutes || 15;
    const instructions = task.instructions ? `<div style="font-size: 0.75rem; color: #6b7280; margin-top: 0.2rem; font-style: italic;">"${escapeHtml(task.instructions)}"</div>` : '';

    let priorityBadgeClass = 'badge-priority-normal';
    if (priority === 'HIGH') priorityBadgeClass = 'badge-priority-high';
    if (priority === 'URGENT') priorityBadgeClass = 'badge-priority-urgent';

    let statusBadgeClass = 'task-status-assigned';
    let statusLabel = 'Assigned';
    let nextStatusAction = '';

    if (status === 'ASSIGNED') {
      statusBadgeClass = 'task-status-assigned';
      statusLabel = 'Assigned';
      nextStatusAction = `
        <button class="btn-task-action" onclick="quickUpdateTaskStatus(${task.id}, 'IN_PREPARATION')" title="Start cooking">
          <i data-lucide="play" style="width: 12px; height: 12px;"></i> Start Prep
        </button>
      `;
    } else if (status === 'IN_PREPARATION') {
      statusBadgeClass = 'task-status-prep';
      statusLabel = 'In Prep';
      nextStatusAction = `
        <button class="btn-task-action ready" onclick="quickUpdateTaskStatus(${task.id}, 'READY')" title="Mark ready">
          <i data-lucide="check" style="width: 12px; height: 12px;"></i> Mark Ready
        </button>
      `;
    } else if (status === 'READY') {
      statusBadgeClass = 'task-status-ready';
      statusLabel = 'Ready';
      nextStatusAction = `
        <button class="btn-task-action complete" onclick="quickUpdateTaskStatus(${task.id}, 'COMPLETED')" title="Complete task">
          <i data-lucide="check-check" style="width: 12px; height: 12px;"></i> Complete
        </button>
      `;
    } else if (status === 'COMPLETED') {
      statusBadgeClass = 'task-status-completed';
      statusLabel = 'Completed';
    }

    return `
      <tr>
        <td><strong>${taskNum}</strong></td>
        <td><span class="category-tag">${category}</span></td>
        <td>
          <div style="font-weight: 600; color: #111827;">${title}</div>
          ${instructions}
        </td>
        <td><span style="font-weight: 600; color: #4b5563;">${orderNum}</span></td>
        <td><span style="font-weight: 600; color: #1f2937;">${chefName}</span></td>
        <td><span class="${priorityBadgeClass}">${priority}</span></td>
        <td><span class="${statusBadgeClass}">${statusLabel}</span></td>
        <td>⏱ ${estMinutes}m</td>
        <td>
          <div style="display: flex; align-items: center; gap: 0.35rem; flex-wrap: wrap;">
            ${nextStatusAction}
            <button class="btn-view-details" onclick="openEditTaskModal(${task.id})" title="Edit Task & Reassign">
              <i data-lucide="edit-3" style="width: 13px; height: 13px;"></i>
            </button>
            <button class="btn-task-delete" onclick="handleDeleteTask(${task.id}, '${taskNum}')" title="Remove Assignment">
              <i data-lucide="trash-2" style="width: 13px; height: 13px;"></i>
            </button>
          </div>
        </td>
      </tr>
    `;
  }).join('');

  if (window.lucide) {
    lucide.createIcons();
  }
}

// CREATE: Open Create Task Modal
function openCreateTaskModal(preselectStaffId, preselectCategory) {
  populateOrderDropdown();
  populateStaffDropdowns();

  document.getElementById('taskTitleInput').value = '';
  document.getElementById('taskInstructionsTextarea').value = '';
  document.getElementById('taskMinutesInput').value = 15;
  document.getElementById('taskPrioritySelect').value = 'NORMAL';
  document.getElementById('taskErrorAlert').style.display = 'none';

  if (preselectStaffId) {
    document.getElementById('taskStaffSelect').value = preselectStaffId;
  }
  if (preselectCategory) {
    // Map category
    const catSelect = document.getElementById('taskCategorySelect');
    for (let i = 0; i < catSelect.options.length; i++) {
      if (preselectCategory.toLowerCase().includes(catSelect.options[i].value.toLowerCase())) {
        catSelect.selectedIndex = i;
        break;
      }
    }
  }

  document.getElementById('createTaskModal').classList.remove('hidden');
  if (window.lucide) lucide.createIcons();
}

function closeCreateTaskModal() {
  document.getElementById('createTaskModal').classList.add('hidden');
}

function handleTaskCategoryChange() {
  const cat = document.getElementById('taskCategorySelect').value;
  // Recommend staff matching category
  const matchingChef = allStaffMembers.find(s => {
    const pCat = (s.primaryCategory || s.primary_category || '').toLowerCase();
    return pCat.includes(cat.toLowerCase());
  });
  if (matchingChef) {
    document.getElementById('taskStaffSelect').value = matchingChef.id;
  }
}

// CREATE: Submit handler
async function handleCreateTaskSubmit(e) {
  e.preventDefault();
  const errorAlert = document.getElementById('taskErrorAlert');
  const errorMsg = document.getElementById('taskErrorMessage');
  errorAlert.style.display = 'none';

  const title = document.getElementById('taskTitleInput').value.trim();
  const category = document.getElementById('taskCategorySelect').value;
  const staffId = parseInt(document.getElementById('taskStaffSelect').value, 10);
  const orderIdVal = document.getElementById('taskOrderSelect').value;
  const priority = document.getElementById('taskPrioritySelect').value;
  const minutes = parseInt(document.getElementById('taskMinutesInput').value, 10) || 15;
  const instructions = document.getElementById('taskInstructionsTextarea').value.trim();

  if (!title) {
    errorMsg.textContent = 'Task description is required.';
    errorAlert.style.display = 'flex';
    return;
  }

  const payload = {
    task_title: title,
    food_category: category,
    staff_id: staffId,
    order_id: orderIdVal ? parseInt(orderIdVal, 10) : null,
    priority: priority,
    estimated_minutes: minutes,
    instructions: instructions
  };

  try {
    await apiCreateKitchenTask(payload);
    closeCreateTaskModal();
    await fetchKitchenTasks();
    await fetchStaffMembers();
  } catch (err) {
    errorMsg.textContent = err.message;
    errorAlert.style.display = 'flex';
  }
}

// UPDATE: Quick status progression
async function quickUpdateTaskStatus(taskId, nextStatus) {
  try {
    await apiUpdateKitchenTask(taskId, { status: nextStatus });
    await fetchKitchenTasks();
    await fetchStaffMembers();
  } catch (err) {
    alert('Failed to update task status: ' + err.message);
  }
}

// UPDATE: Open Edit Task Modal
function openEditTaskModal(taskId) {
  const task = allKitchenTasks.find(t => t.id === taskId);
  if (!task) return;
  editingTask = task;

  populateStaffDropdowns();
  document.getElementById('editTaskId').value = task.id;
  document.getElementById('editTaskModalTitle').textContent = `Update Task (${task.taskNumber || task.task_number})`;
  document.getElementById('editTaskStatusSelect').value = task.status || 'ASSIGNED';
  document.getElementById('editTaskStaffSelect').value = task.staffId || task.staff_id;
  document.getElementById('editTaskPrioritySelect').value = task.priority || 'NORMAL';
  document.getElementById('editTaskMinutesInput').value = task.estimatedMinutes || task.estimated_minutes || 15;
  document.getElementById('editTaskInstructionsTextarea').value = task.instructions || '';

  document.getElementById('editTaskModal').classList.remove('hidden');
  if (window.lucide) lucide.createIcons();
}

function closeEditTaskModal() {
  document.getElementById('editTaskModal').classList.add('hidden');
  editingTask = null;
}

// UPDATE: Submit handler
async function handleEditTaskSubmit(e) {
  e.preventDefault();
  if (!editingTask) return;

  const payload = {
    status: document.getElementById('editTaskStatusSelect').value,
    staff_id: parseInt(document.getElementById('editTaskStaffSelect').value, 10),
    priority: document.getElementById('editTaskPrioritySelect').value,
    estimated_minutes: parseInt(document.getElementById('editTaskMinutesInput').value, 10) || 15,
    instructions: document.getElementById('editTaskInstructionsTextarea').value.trim()
  };

  try {
    await apiUpdateKitchenTask(editingTask.id, payload);
    closeEditTaskModal();
    await fetchKitchenTasks();
    await fetchStaffMembers();
  } catch (err) {
    alert('Failed to update task: ' + err.message);
  }
}

// DELETE: Cancel or remove task assignment (safe from customer orders)
async function handleDeleteTask(taskId, taskNum) {
  const msg = `Are you sure you want to cancel and remove task ${taskNum}?

NOTE: Only this internal kitchen staff assignment will be removed. The customer order will NOT be affected.`;

  if (confirm(msg)) {
    try {
      await apiDeleteKitchenTask(taskId);
      await fetchKitchenTasks();
      await fetchStaffMembers();
    } catch (err) {
      alert('Failed to remove assignment: ' + err.message);
    }
  }
}

// ── Modals: Order Details ─────────────────────────────────────
function openDetailsModal(orderId) {
  const order = allOrders.find(o => String(o.id) === String(orderId) || String(o.order_number) === String(orderId) || String(o.orderNumber) === String(orderId));
  if (!order) return;
  selectedOrder = order;

  document.getElementById('detailsOrderNum').textContent = order.order_number || order.orderNumber || '';
  
  const statusBadge = document.getElementById('detailsStatusBadge');
  statusBadge.textContent = order.status;
  statusBadge.className = 'order-type-badge';
  if (order.status === 'NEW') statusBadge.classList.add('badge-dinein');
  else if (order.status === 'PREPARING') statusBadge.classList.add('col-header-prep');
  else if (order.status === 'READY') statusBadge.classList.add('badge-delivery');
  else if (order.status === 'COMPLETED') statusBadge.classList.add('col-header-comp');

  document.getElementById('detailsCreatedAt').textContent = formatFullDateTime(order.created_at || order.createdAt);
  
  const orderType = order.order_type || order.orderType || 'Dine-in';
  const tableNum = order.table_number || order.tableNumber;
  let typeText = orderType;
  if (tableNum) typeText += ` (Table ${tableNum})`;
  document.getElementById('detailsOrderType').textContent = typeText;

  const custName = order.customer_name || order.customerName;
  const custEl = document.getElementById('detailsCustomerNameWrapper');
  if (custName) {
    custEl.style.display = 'inline-flex';
    document.getElementById('detailsCustomerName').textContent = custName;
  } else {
    custEl.style.display = 'none';
  }

  const specialInstructions = order.special_instructions || order.specialInstructions;
  const spBox = document.getElementById('detailsSpecialBox');
  if (specialInstructions) {
    spBox.style.display = 'flex';
    document.getElementById('detailsSpecialText').textContent = specialInstructions;
  } else {
    spBox.style.display = 'none';
  }

  const items = order.items || [];
  document.getElementById('detailsItemCount').textContent = items.length;
  const itemsContainer = document.getElementById('detailsItemsList');
  itemsContainer.innerHTML = items.map(item => `
    <div class="detail-item-box">
      <div class="detail-qty-badge">${item.quantity}</div>
      <div>
        <h4 style="font-weight: 600; font-size: 1.125rem; color: #111827;">${escapeHtml(item.item_name || item.itemName || '')}</h4>
        ${item.customization ? `
          <p style="font-size: 0.875rem; color: #6b7280; margin-top: 0.25rem; font-style: italic;">
            • ${escapeHtml(item.customization)}
          </p>
        ` : ''}
      </div>
    </div>
  `).join('');

  renderTimeline(order);
  renderDetailsFooter(order);

  document.getElementById('orderDetailsModal').classList.remove('hidden');
  if (window.lucide) lucide.createIcons();
}

function renderTimeline(order) {
  const events = [
    { label: 'Created', time: order.created_at || order.createdAt, active: true },
    { label: 'Accepted', time: order.preparing_at || order.preparingAt || order.accepted_at || order.acceptedAt, active: !!(order.preparing_at || order.preparingAt) },
    { label: 'Ready', time: order.ready_at || order.readyAt, active: !!(order.ready_at || order.readyAt) },
    { label: 'Completed', time: order.completed_at || order.completedAt, active: !!(order.completed_at || order.completedAt) }
  ];

  if (order.status === 'CANCELLED') {
    events.push({ label: 'Cancelled', time: order.cancelled_at || order.cancelledAt || order.updated_at || order.updatedAt, active: true });
  }

  const container = document.getElementById('detailsTimeline');
  container.innerHTML = events.filter(e => e.active || e.time).map(evt => `
    <div class="timeline-event">
      <div class="timeline-dot ${evt.active ? 'active' : ''}"></div>
      <div>
        <div class="timeline-label ${evt.active ? 'active' : ''}">${evt.label}</div>
        ${evt.time ? `<div class="timeline-time">${formatDateDisplay(evt.time)}</div>` : ''}
      </div>
    </div>
  `).join('');
}

function renderDetailsFooter(order) {
  const footerRight = document.getElementById('detailsActionButtonsRight');
  const cancelBtn = document.getElementById('detailsBtnCancel');
  const deleteBtn = document.getElementById('detailsBtnDelete');

  if (order.status === 'CANCELLED' || order.status === 'COMPLETED') {
    cancelBtn.style.display = 'none';
    if (deleteBtn) deleteBtn.style.display = 'inline-flex';
  } else {
    cancelBtn.style.display = 'inline-flex';
    if (deleteBtn) deleteBtn.style.display = 'none';
  }

  let actionHtml = '';
  if (order.status === 'NEW') {
    actionHtml = `
      <button class="btn-submit" style="background: #eab308; display: inline-flex; align-items: center; gap: 0.5rem;" onclick="handleDetailsAction('${order.id}', 'PREPARING')">
        Accept & Start Preparing <i data-lucide="chevron-right" style="width: 18px; height: 18px;"></i>
      </button>
    `;
  } else if (order.status === 'PREPARING') {
    actionHtml = `
      <button class="btn-submit" style="background: #22c55e; display: inline-flex; align-items: center; gap: 0.5rem;" onclick="handleDetailsAction('${order.id}', 'READY')">
        Mark as Ready <i data-lucide="chevron-right" style="width: 18px; height: 18px;"></i>
      </button>
    `;
  } else if (order.status === 'READY') {
    actionHtml = `
      <button class="btn-submit" style="background: #1f2937; display: inline-flex; align-items: center; gap: 0.5rem;" onclick="handleDetailsAction('${order.id}', 'COMPLETED')">
        Complete Order <i data-lucide="check-circle-2" style="width: 18px; height: 18px;"></i>
      </button>
    `;
  }

  footerRight.innerHTML = actionHtml;
}

async function handleDetailsAction(orderId, newStatus) {
  await quickUpdateStatus(orderId, newStatus);
  closeDetailsModal();
}

async function handleCancelOrder() {
  if (!selectedOrder) return;
  const orderNum = selectedOrder.order_number || selectedOrder.orderNumber;
  if (confirm(`Are you sure you want to cancel order ${orderNum}?`)) {
    await quickUpdateStatus(selectedOrder.id, 'CANCELLED');
    closeDetailsModal();
  }
}

async function handleDeleteOrder() {
  if (!selectedOrder) return;
  const orderNum = selectedOrder.order_number || selectedOrder.orderNumber;
  if (confirm(`Are you sure you want to delete order ${orderNum}?`)) {
    try {
      await apiDeleteOrder(selectedOrder.id);
      closeDetailsModal();
      await fetchOrders();
    } catch (err) {
      alert('Failed to delete order: ' + err.message);
    }
  }
}

function closeDetailsModal() {
  document.getElementById('orderDetailsModal').classList.add('hidden');
  selectedOrder = null;
}

// ── Modals: Create / Edit Order ──────────────────────────────
function openAddOrderModal() {
  editingOrder = null;
  document.getElementById('orderFormTitle').textContent = 'Create New Order';
  document.getElementById('orderFormSubmitBtn').textContent = 'Create Order';
  document.getElementById('formOrderNumber').value = `ORD-${Math.floor(1000 + Math.random() * 9000)}`;
  document.getElementById('formOrderType').value = 'Dine-in';
  document.getElementById('formTableNumber').value = '';
  document.getElementById('formCustomerName').value = '';
  document.getElementById('formSpecialInstructions').value = '';
  document.getElementById('charCountDisplay').textContent = '0/500';
  document.getElementById('formErrorAlert').style.display = 'none';

  toggleTableField('Dine-in');
  renderFormItems([{ item_name: '', quantity: 1, customization: '' }]);

  document.getElementById('orderFormModal').classList.remove('hidden');
  if (window.lucide) lucide.createIcons();
}

function openEditOrderModal() {
  if (!selectedOrder) return;
  editingOrder = selectedOrder;
  closeDetailsModal();

  document.getElementById('orderFormTitle').textContent = 'Edit Order';
  document.getElementById('orderFormSubmitBtn').textContent = 'Save Changes';
  document.getElementById('formOrderNumber').value = editingOrder.order_number || editingOrder.orderNumber || '';
  document.getElementById('formOrderType').value = editingOrder.order_type || editingOrder.orderType || 'Dine-in';
  document.getElementById('formTableNumber').value = editingOrder.table_number || editingOrder.tableNumber || '';
  document.getElementById('formCustomerName').value = editingOrder.customer_name || editingOrder.customerName || '';
  document.getElementById('formSpecialInstructions').value = editingOrder.special_instructions || editingOrder.specialInstructions || '';
  
  const spLen = (editingOrder.special_instructions || editingOrder.specialInstructions || '').length;
  document.getElementById('charCountDisplay').textContent = `${spLen}/500`;
  document.getElementById('formErrorAlert').style.display = 'none';

  toggleTableField(editingOrder.order_type || editingOrder.orderType || 'Dine-in');
  const items = (editingOrder.items && editingOrder.items.length > 0) 
    ? editingOrder.items.map(i => ({ item_name: i.item_name || i.itemName, quantity: i.quantity, customization: i.customization || '' }))
    : [{ item_name: '', quantity: 1, customization: '' }];
  renderFormItems(items);

  document.getElementById('orderFormModal').classList.remove('hidden');
  if (window.lucide) lucide.createIcons();
}

function closeOrderFormModal() {
  document.getElementById('orderFormModal').classList.add('hidden');
  editingOrder = null;
}

function toggleTableField(type) {
  const tableGroup = document.getElementById('formTableNumberGroup');
  if (!tableGroup) return;
  if (type === 'Dine-in') {
    tableGroup.style.display = 'flex';
  } else {
    tableGroup.style.display = 'none';
  }
}

function renderFormItems(items) {
  const container = document.getElementById('formItemsContainer');
  if (!container) return;

  container.innerHTML = items.map((item, idx) => `
    <div class="item-row" data-index="${idx}">
      <div class="item-row-fields">
        <div class="item-row-top">
          <input 
            type="text" 
            list="menuItemsDatalist" 
            class="form-input item-input-name" 
            placeholder="Item name (e.g. Chicken Burger)" 
            value="${escapeHtml(item.item_name || item.itemName || '')}"
            required
          />
          <input 
            type="number" 
            min="1" 
            class="form-input item-input-qty" 
            style="width: 6rem;" 
            placeholder="Qty" 
            value="${item.quantity || 1}" 
            required
          />
        </div>
        <input 
          type="text" 
          class="form-input item-input-custom" 
          placeholder="Customization (e.g. No onions)" 
          value="${escapeHtml(item.customization || '')}"
        />
      </div>
      ${items.length > 1 ? `
        <button type="button" class="btn-remove-item" onclick="removeFormItemRow(${idx})">
          <i data-lucide="trash-2" style="width: 18px; height: 18px;"></i>
        </button>
      ` : ''}
    </div>
  `).join('');

  if (window.lucide) lucide.createIcons();
}

function addFormItemRow() {
  const items = getFormItemsData();
  items.push({ item_name: '', quantity: 1, customization: '' });
  renderFormItems(items);
}

function removeFormItemRow(index) {
  const items = getFormItemsData();
  items.splice(index, 1);
  renderFormItems(items);
}

function getFormItemsData() {
  const rows = document.querySelectorAll('#formItemsContainer .item-row');
  const items = [];
  rows.forEach(row => {
    const name = row.querySelector('.item-input-name').value;
    const qty = parseInt(row.querySelector('.item-input-qty').value, 10) || 1;
    const custom = row.querySelector('.item-input-custom').value;
    items.push({ item_name: name, quantity: qty, customization: custom });
  });
  return items;
}

async function handleOrderFormSubmit(e) {
  e.preventDefault();
  const errorAlert = document.getElementById('formErrorAlert');
  const errorMsg = document.getElementById('formErrorMessage');
  errorAlert.style.display = 'none';

  const orderNum = document.getElementById('formOrderNumber').value.trim();
  const orderType = document.getElementById('formOrderType').value;
  const tableNum = document.getElementById('formTableNumber').value.trim();
  const custName = document.getElementById('formCustomerName').value.trim();
  const specialInst = document.getElementById('formSpecialInstructions').value.trim();

  if (!orderNum) {
    showFormError('Order ID is required');
    return;
  }

  if (orderType === 'Dine-in' && tableNum) {
    if (!/^\d+$/.test(tableNum)) {
      showFormError('Table number must contain only numbers.');
      return;
    }
    if (tableNum.length > 10) {
      showFormError('Table number cannot exceed 10 digits.');
      return;
    }
  }

  if (custName.length > 100) {
    showFormError('Customer name cannot exceed 100 characters.');
    return;
  }

  if (specialInst.length > 500) {
    showFormError('Special instructions cannot exceed 500 characters.');
    return;
  }

  const items = getFormItemsData().filter(i => i.item_name && i.item_name.trim());
  if (items.length === 0) {
    showFormError('At least one food item is required.');
    return;
  }

  if (items.some(i => i.quantity <= 0)) {
    showFormError('Quantity must be greater than 0.');
    return;
  }

  const payload = {
    order_number: orderNum,
    order_type: orderType,
    table_number: orderType === 'Dine-in' ? (tableNum || "") : "",
    customer_name: custName,
    special_instructions: specialInst,
    items: items,
    status: editingOrder ? editingOrder.status : 'NEW'
  };

  try {
    if (editingOrder) {
      await apiUpdateOrder(editingOrder.id, payload);
    } else {
      await apiCreateOrder(payload);
    }
    closeOrderFormModal();
    await fetchOrders();
  } catch (err) {
    showFormError(err.message);
  }
}

function showFormError(msg) {
  const errorAlert = document.getElementById('formErrorAlert');
  const errorMsg = document.getElementById('formErrorMessage');
  errorMsg.textContent = msg;
  errorAlert.style.display = 'flex';
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

// ── Initialization ───────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  initClock();

  // Restore saved tab or default to history
  const savedTab = sessionStorage.getItem('kitchen_active_tab') || 'history';
  switchKitchenTab(savedTab);

  // Populate datalist
  const datalist = document.getElementById('menuItemsDatalist');
  if (datalist) {
    datalist.innerHTML = DUMMY_MENU.map(m => `<option value="${escapeHtml(m)}"></option>`).join('');
  }

  // History Tab Filters
  const historySearchInput = document.getElementById('historySearchInput');
  if (historySearchInput) {
    historySearchInput.addEventListener('input', (e) => {
      historySearchTerm = e.target.value;
      renderHistoryTable();
    });
  }

  const historyPeriodFilterSelect = document.getElementById('historyPeriodFilter');
  if (historyPeriodFilterSelect) {
    historyPeriodFilterSelect.addEventListener('change', (e) => {
      historyPeriodFilter = e.target.value;
      renderHistoryTable();
    });
  }

  const historyTypeFilterSelect = document.getElementById('historyTypeFilter');
  if (historyTypeFilterSelect) {
    historyTypeFilterSelect.addEventListener('change', (e) => {
      historyTypeFilter = e.target.value;
      renderHistoryTable();
    });
  }

  // Live Board Filters
  const searchInput = document.getElementById('searchInput');
  if (searchInput) {
    searchInput.addEventListener('input', (e) => {
      searchTerm = e.target.value;
      renderKanban();
    });
  }

  const statusFilterSelect = document.getElementById('statusFilterSelect');
  if (statusFilterSelect) {
    statusFilterSelect.addEventListener('change', (e) => {
      statusFilter = e.target.value;
      renderKanban();
    });
  }

  const typeFilterSelect = document.getElementById('typeFilterSelect');
  if (typeFilterSelect) {
    typeFilterSelect.addEventListener('change', (e) => {
      typeFilter = e.target.value;
      renderKanban();
    });
  }

  // Staff Management Filters
  const taskSearchInput = document.getElementById('taskSearchInput');
  if (taskSearchInput) {
    taskSearchInput.addEventListener('input', (e) => {
      taskSearchTerm = e.target.value;
      renderTasksTable();
    });
  }

  const taskCategoryFilterSelect = document.getElementById('taskCategoryFilter');
  if (taskCategoryFilterSelect) {
    taskCategoryFilterSelect.addEventListener('change', (e) => {
      taskCategoryFilter = e.target.value;
      renderTasksTable();
    });
  }

  const taskStatusFilterSelect = document.getElementById('taskStatusFilter');
  if (taskStatusFilterSelect) {
    taskStatusFilterSelect.addEventListener('change', (e) => {
      taskStatusFilter = e.target.value;
      renderTasksTable();
    });
  }

  // Add Order button
  const btnAddNew = document.getElementById('btnAddNewOrder');
  if (btnAddNew) {
    btnAddNew.addEventListener('click', openAddOrderModal);
  }

  const formOrderType = document.getElementById('formOrderType');
  if (formOrderType) {
    formOrderType.addEventListener('change', (e) => {
      toggleTableField(e.target.value);
    });
  }

  const specialTextarea = document.getElementById('formSpecialInstructions');
  if (specialTextarea) {
    specialTextarea.addEventListener('input', (e) => {
      document.getElementById('charCountDisplay').textContent = `${e.target.value.length}/500`;
    });
  }

  const orderForm = document.getElementById('orderForm');
  if (orderForm) {
    orderForm.addEventListener('submit', handleOrderFormSubmit);
  }

  const createTaskForm = document.getElementById('createTaskForm');
  if (createTaskForm) {
    createTaskForm.addEventListener('submit', handleCreateTaskSubmit);
  }

  const editTaskForm = document.getElementById('editTaskForm');
  if (editTaskForm) {
    editTaskForm.addEventListener('submit', handleEditTaskSubmit);
  }

  // Initial fetches
  fetchOrders();
  fetchStaffMembers();
  fetchKitchenTasks();

  // Periodic polling
  setInterval(() => {
    fetchOrders();
    if (activeTab === 'staff') {
      fetchKitchenTasks();
    }
  }, 5000);

  if (window.lucide) {
    lucide.createIcons();
  }
});
