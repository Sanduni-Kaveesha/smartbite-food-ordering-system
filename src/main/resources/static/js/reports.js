// SmartBite – Sales Reports Chart Initializer
document.addEventListener('DOMContentLoaded', function () {

    if (typeof window.reportData === 'undefined') return;
    const d = window.reportData;

    // ─── Chart defaults ───────────────────────────────────────────────────────
    Chart.defaults.font.family = "'Inter', sans-serif";
    Chart.defaults.color = '#6c757d';

    // ─── 1. Revenue Trend (Line Chart) ───────────────────────────────────────
    const revEl = document.getElementById('revenueChart');
    if (revEl && d.revenueLabels && d.revenueLabels.length) {
        new Chart(revEl, {
            type: 'line',
            data: {
                labels: d.revenueLabels,
                datasets: [{
                    label: 'Revenue (Rs.)',
                    data: d.revenueData,
                    borderColor: '#E8470A',
                    backgroundColor: 'rgba(232,71,10,0.08)',
                    borderWidth: 2.5,
                    pointBackgroundColor: '#E8470A',
                    pointRadius: 4,
                    fill: true,
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        callbacks: {
                            label: ctx => 'Rs. ' + Math.round(ctx.parsed.y).toLocaleString()
                        }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            callback: val => 'Rs. ' + val.toLocaleString()
                        },
                        grid: { color: '#f0f0f0' }
                    },
                    x: { grid: { display: false } }
                }
            }
        });
    } else if (revEl) {
        revEl.parentElement.innerHTML = '<div class="sb-empty-state"><i class="bi bi-graph-up"></i><p>No revenue data for this period.</p></div>';
    }

    // ─── 2. Orders by Hour (Bar Chart) ───────────────────────────────────────
    const hrEl = document.getElementById('hourlyChart');
    if (hrEl && d.hourlyLabels && d.hourlyLabels.length) {
        new Chart(hrEl, {
            type: 'bar',
            data: {
                labels: d.hourlyLabels,
                datasets: [{
                    label: 'Orders',
                    data: d.hourlyData,
                    backgroundColor: 'rgba(23,162,184,0.75)',
                    borderColor: '#17a2b8',
                    borderWidth: 1,
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: { precision: 0 },
                        grid: { color: '#f0f0f0' }
                    },
                    x: { grid: { display: false } }
                }
            }
        });
    }

    // ─── 3. Order Type Doughnut ───────────────────────────────────────────────
    const typeEl = document.getElementById('typeChart');
    if (typeEl) {
        const dineIn   = Number(d.dineIn)   || 0;
        const takeaway = Number(d.takeaway) || 0;
        const delivery = Number(d.delivery) || 0;
        const total    = dineIn + takeaway + delivery;

        if (total > 0) {
            new Chart(typeEl, {
                type: 'doughnut',
                data: {
                    labels: ['Dine-In', 'Takeaway', 'Delivery'],
                    datasets: [{
                        data: [dineIn, takeaway, delivery],
                        backgroundColor: ['#0d6efd', '#fd7e14', '#17a2b8'],
                        hoverOffset: 6,
                        borderWidth: 2,
                        borderColor: '#fff'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '65%',
                    plugins: {
                        legend: {
                            position: 'bottom',
                            labels: { padding: 12, usePointStyle: true }
                        },
                        tooltip: {
                            callbacks: {
                                label: ctx => ctx.label + ': ' + ctx.parsed + ' orders'
                            }
                        }
                    }
                }
            });
        } else {
            typeEl.parentElement.innerHTML = '<div class="sb-empty-state"><i class="bi bi-pie-chart"></i><p>No orders for this period.</p></div>';
        }
    }
});
