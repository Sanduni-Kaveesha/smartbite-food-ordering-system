// Staff and Shift Management
document.addEventListener('DOMContentLoaded', function() {
    // End time validation
    const shiftForm = document.getElementById('shiftForm');
    if (shiftForm) {
        shiftForm.addEventListener('submit', function(e) {
            const start = document.getElementById('startTime').value;
            const end = document.getElementById('endTime').value;
            if (start && end && start >= end) {
                e.preventDefault();
                alert("End time must be after start time!");
            }
        });
    }

    // Delete/Cancel modals
    document.querySelectorAll('.cancel-shift-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.getElementById('cancelShiftForm').action = '/staff/' + this.dataset.id + '/cancel';
            new bootstrap.Modal(document.getElementById('cancelModal')).show();
        });
    });

    // Date picker nav
    const dateInput = document.getElementById('datePicker');
    if(dateInput) {
        dateInput.addEventListener('change', () => {
            window.location.href = '/staff?date=' + dateInput.value;
        });
    }
});
