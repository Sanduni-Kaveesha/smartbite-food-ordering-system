let allRiders = [];
let allDeliveries = [];
let selectedDeliveryId = null;

// Load data when the page opens
document.addEventListener("DOMContentLoaded", function () {
    loadRiders().then(() => {
        loadDeliveries();
    });
});

// ==================== DASHBOARD REFRESH ====================

function refreshDashboard(btn) {
    if (!btn) {
        btn = document.getElementById("refreshBtn") || document.querySelector(".section-header .primary-btn");
    }
    const originalText = btn ? btn.innerHTML : "Refresh";
    if (btn) {
        btn.disabled = true;
        btn.innerHTML = `<span class="refresh-spin">↻</span> Refreshing...`;
    }

    return Promise.all([loadRiders(), loadDeliveries()])
        .then(() => {
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = `✓ Refreshed!`;
                setTimeout(() => {
                    btn.innerHTML = originalText;
                }, 1200);
            }
        })
        .catch(err => {
            console.error("Refresh error:", err);
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = originalText;
            }
        });
}

// ==================== RIDERS ====================

function loadRiders(trigger) {
    if (trigger && (trigger.tagName === 'BUTTON' || trigger instanceof HTMLElement)) {
        return refreshDashboard(trigger);
    }
    return fetch("/api/riders")
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to load riders");
            }
            return response.json();
        })
        .then(data => {
            allRiders = Array.isArray(data) ? data : (data.data || []);
            displayRiders(allRiders);
            return allRiders;
        })
        .catch(error => {
            console.error("Error loading riders:", error);
            const riderList = document.getElementById("riderList");
            if (riderList) {
                riderList.innerHTML = "<p>Unable to load riders.</p>";
            }
            return [];
        });
}

function displayRiders(riders) {
    const riderList = document.getElementById("riderList");
    if (!riderList) return;

    riderList.innerHTML = "";

    if (!riders || riders.length === 0) {
        riderList.innerHTML = "<p>No riders registered in the fleet.</p>";
        return;
    }

    riders.forEach(rider => {
        const riderCard = document.createElement("div");
        riderCard.className = "rider-card";

        const isAvailable = (rider.available === true || rider.available === 1 || rider.available === "true");
        const availabilityClass = isAvailable ? "available" : "unavailable";
        const availabilityText = isAvailable ? "Available" : "Unavailable";

        riderCard.innerHTML = `
            <h3>${rider.name}</h3>
            <p>Phone: ${rider.phone || 'N/A'}</p>
            <p class="${availabilityClass}" style="font-weight: 700;">
                ${availabilityText}
            </p>
        `;

        riderList.appendChild(riderCard);
    });
}

// ==================== DELIVERIES ====================

function loadDeliveries() {
    fetch("/api/deliveries")
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to load deliveries");
            }
            return response.json();
        })
        .then(data => {
            allDeliveries = Array.isArray(data) ? data : (data.data || []);
            displayDeliveries(allDeliveries);
            updateStatistics(allDeliveries);
        })
        .catch(error => {
            console.error("Error loading deliveries:", error);
            const table = document.getElementById("deliveryTable");
            if (table) {
                table.innerHTML = `
                    <tr>
                        <td colspan="6" class="empty-message">
                            Unable to load deliveries.
                        </td>
                    </tr>
                `;
            }
        });
}

function normalizeStatus(raw) {
    if (!raw) return "Pending";
    const s = String(raw).trim().toUpperCase().replace(/[\s_-]+/g, "");
    if (s === "DELIVERED") return "Delivered";
    if (s === "PICKEDUP") return "Picked Up";
    if (s === "ONTHEWAY" || s === "OUTFORDELIVERY") return "On the Way";
    if (s === "ASSIGNED") return "Assigned";
    if (s === "CANCELLED" || s === "CANCELED") return "Cancelled";
    return "Pending";
}

function displayDeliveries(deliveries) {
    const table = document.getElementById("deliveryTable");
    if (!table) return;

    table.innerHTML = "";

    if (!deliveries || deliveries.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="6" class="empty-message">
                    No delivery assignments found.
                </td>
            </tr>
        `;
        return;
    }

    deliveries.forEach(delivery => {
        const row = document.createElement("tr");

        const normalized = normalizeStatus(delivery.status);

        const statuses = [
            "Pending",
            "Picked Up",
            "On the Way",
            "Delivered"
        ];

        const statusOptions = statuses.map(st => `
            <option value="${st}" ${normalized === st ? "selected" : ""}>
                ${st}
            </option>
        `).join("");

        // Find assigned rider name
        let riderDisplay = "Not Assigned";
        const rId = delivery.riderId != null ? delivery.riderId : (delivery.rider ? delivery.rider.id : null);
        if (delivery.riderName) {
            riderDisplay = delivery.riderName;
        } else if (rId != null) {
            const found = allRiders.find(r => Number(r.id) === Number(rId));
            if (found) {
                riderDisplay = found.name;
            } else if (delivery.rider && delivery.rider.name) {
                riderDisplay = delivery.rider.name;
            }
        }

        // Determine action buttons according to status and assignment
        let assignmentButton = "";
        if (normalized === "Delivered") {
            assignmentButton = `
                <button class="cancel-btn" disabled style="opacity: 0.6; cursor: not-allowed; background: #e2e8f0; color: #475569; border: 1px solid #cbd5e1; padding: 10px 15px; border-radius: 7px; font-size: 13px; font-weight: 600;">
                    Completed
                </button>
            `;
        } else if (rId == null) {
            assignmentButton = `
                <button class="primary-btn" onclick="assignRider(${delivery.id})">
                    Assign Rider
                </button>
            `;
        } else {
            assignmentButton = `
                <button class="primary-btn" onclick="assignRider(${delivery.id})">
                    Reassign Rider
                </button>
            `;
        }

        const orderDisplay = delivery.orderId != null ? delivery.orderId : (delivery.order ? delivery.order.id : (delivery.id + 99));

        row.innerHTML = `
            <td><strong>${delivery.id}</strong></td>
            <td>${orderDisplay}</td>
            <td>${delivery.deliveryAddress || 'N/A'}</td>
            <td><strong>${riderDisplay}</strong></td>
            <td>
                <select id="status-${delivery.id}">
                    ${statusOptions}
                </select>
            </td>
            <td>
                ${assignmentButton}
                <button class="primary-btn" onclick="updateDeliveryStatus(${delivery.id})">
                    Update Status
                </button>
            </td>
        `;

        table.appendChild(row);
    });
}

// ==================== STATISTICS ====================

function updateStatistics(deliveries) {
    if (!deliveries) return;

    const total = deliveries.length;

    const pending = deliveries.filter(delivery => {
        const s = normalizeStatus(delivery.status);
        return s === "Pending";
    }).length;

    const assigned = deliveries.filter(delivery => {
        const rId = delivery.riderId != null ? delivery.riderId : (delivery.rider ? delivery.rider.id : null);
        return rId != null;
    }).length;

    const delivered = deliveries.filter(delivery => {
        const s = normalizeStatus(delivery.status);
        return s === "Delivered";
    }).length;

    const totalEl = document.getElementById("totalDeliveries");
    const pendingEl = document.getElementById("pendingDeliveries");
    const assignedEl = document.getElementById("assignedDeliveries");
    const deliveredEl = document.getElementById("deliveredDeliveries");

    if (totalEl) totalEl.textContent = total;
    if (pendingEl) pendingEl.textContent = pending;
    if (assignedEl) assignedEl.textContent = assigned;
    if (deliveredEl) deliveredEl.textContent = delivered;
}

// ==================== RIDER ASSIGNMENT MODAL ====================

function assignRider(deliveryId) {
    selectedDeliveryId = deliveryId;

    const textEl = document.getElementById("selectedDeliveryText");
    if (textEl) {
        textEl.textContent = "Select a rider for Delivery ID: #" + deliveryId;
    }

    loadRidersIntoDropdown();

    const modal = document.getElementById("assignModal");
    if (modal) {
        modal.style.display = "flex";
    }
}

function loadRidersIntoDropdown() {
    const riderSelect = document.getElementById("riderSelect");
    if (!riderSelect) return;

    riderSelect.innerHTML = `<option value="">Select a rider</option>`;

    // Find current delivery in memory or fetch
    const currentDelivery = allDeliveries.find(d => Number(d.id) === Number(selectedDeliveryId));
    const currentRiderId = currentDelivery ? (currentDelivery.riderId != null ? currentDelivery.riderId : (currentDelivery.rider ? currentDelivery.rider.id : null)) : null;

    fetch("/api/riders")
        .then(response => response.json())
        .then(data => {
            const riders = Array.isArray(data) ? data : (data.data || []);
            allRiders = riders;

            riders.forEach(rider => {
                const isAvailable = (rider.available === true || rider.available === 1 || rider.available === "true");
                const isCurrent = (currentRiderId != null && Number(rider.id) === Number(currentRiderId));

                // Show available riders OR currently assigned rider
                if (isAvailable || isCurrent) {
                    const option = document.createElement("option");
                    option.value = rider.id;
                    option.textContent = rider.name + " - " + (rider.phone || 'No phone') + (isCurrent ? " (Currently Assigned)" : "");
                    if (isCurrent) {
                        option.selected = true;
                    }
                    riderSelect.appendChild(option);
                }
            });
        })
        .catch(error => {
            console.error("Error populating rider dropdown:", error);
            alert("Unable to load riders.");
        });
}

function closeAssignModal() {
    const modal = document.getElementById("assignModal");
    if (modal) {
        modal.style.display = "none";
    }
    selectedDeliveryId = null;
}

function confirmAssignment() {
    const riderSelect = document.getElementById("riderSelect");
    const riderId = riderSelect ? riderSelect.value : null;

    if (!riderId) {
        alert("Please select a rider from the list.");
        return;
    }

    if (!selectedDeliveryId) {
        alert("No delivery selected.");
        return;
    }

    // Call POST assign endpoint with fallback to PUT
    fetch(`/api/deliveries/${selectedDeliveryId}/assign?riderId=${Number(riderId)}`, {
        method: "POST"
    })
    .then(response => {
        if (!response.ok) {
            return fetch(`/api/deliveries/${selectedDeliveryId}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ riderId: Number(riderId), status: "ASSIGNED" })
            });
        }
        return response.json();
    })
    .then(() => {
        alert("Rider assigned successfully!");
        closeAssignModal();
        return loadRiders();
    })
    .then(() => {
        loadDeliveries();
    })
    .catch(error => {
        console.error("Assignment error:", error);
        alert("Failed to assign rider. Please try again.");
    });
}

// ==================== STATUS UPDATE ====================

function updateDeliveryStatus(deliveryId) {
    const statusSelect = document.getElementById("status-" + deliveryId);
    if (!statusSelect) return;

    const newStatus = statusSelect.value;

    fetch(`/api/deliveries/${deliveryId}/status?status=${encodeURIComponent(newStatus)}`, {
        method: "PATCH"
    })
    .then(response => {
        if (!response.ok) {
            return fetch(`/api/deliveries/${deliveryId}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ status: newStatus })
            });
        }
        return response.json();
    })
    .then(() => {
        alert("Delivery status updated to '" + newStatus + "' successfully!");
        return loadRiders();
    })
    .then(() => {
        loadDeliveries();
    })
    .catch(error => {
        console.error("Error updating status:", error);
        alert("Failed to update delivery status: " + error.message);
    });
}