// Operating Hours JS
document.addEventListener('DOMContentLoaded', function() {
    // Special hours form toggle
    const closedCheckbox = document.getElementById('isClosed');
    const timeFields = document.getElementById('timeFields');
    if (closedCheckbox && timeFields) {
        closedCheckbox.addEventListener('change', function() {
            timeFields.style.display = this.checked ? 'none' : 'block';
        });
    }

    // Weekly hours input change tracker
    document.querySelectorAll('.time-input').forEach(input => {
        input.addEventListener('change', function() {
            this.closest('tr').classList.add('table-warning');
        });
    });
});
