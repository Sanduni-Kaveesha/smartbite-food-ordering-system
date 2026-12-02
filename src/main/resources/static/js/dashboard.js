// SmartBite Restaurant Operations Manager — Dashboard auto-refresh and updates
document.addEventListener('DOMContentLoaded', function() {

    // Only run restaurant operations manager polling if on the manager dashboard
    const isManagerDashboard = document.querySelector('.sb-wrapper') !== null || document.getElementById('activeOrderBadge') !== null;
    if (!isManagerDashboard) {
        return;
    }

    function pollDashboard() {
        fetch('/api/dashboard/stats')
            .then(res => {
                if (!res.ok) throw new Error('Network response not ok: ' + res.status);
                return res.json();
            })
            .then(data => {
                if(data) {
                    // Update Active Orders Badge
                    const badge = document.getElementById('activeOrderBadge');
                    if (badge && data.activeOrders !== undefined) {
                        badge.textContent = data.activeOrders;
                    }
                    
                    // Small "updated" ping animation on live indicator
                    const indicator = document.getElementById('liveIndicator');
                    if(indicator) {
                        indicator.style.opacity = '0.5';
                        setTimeout(() => indicator.style.opacity = '1', 300);
                    }
                }
            })
            .catch(err => console.debug("Dashboard poll check:", err));
    }
    
    // Poll every 30 seconds
    setInterval(pollDashboard, 30000);
});