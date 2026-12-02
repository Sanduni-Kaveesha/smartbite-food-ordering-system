// Menu management JS
document.addEventListener('DOMContentLoaded', function() {
    // Delete Confirmation
    const deleteBtns = document.querySelectorAll('.delete-menu-btn');
    const deleteForm = document.getElementById('deleteMenuForm');
    const itemNameSpan = document.getElementById('deleteItemName');
    
    if (deleteBtns && deleteForm) {
        deleteBtns.forEach(btn => {
            btn.addEventListener('click', function(e) {
                e.preventDefault();
                const id = this.dataset.id;
                const name = this.dataset.name;
                itemNameSpan.textContent = name;
                deleteForm.action = '/menu/' + id + '/delete';
                new bootstrap.Modal(document.getElementById('deleteModal')).show();
            });
        });
    }

    // Image URL Preview
    const imgInput = document.getElementById('imageUrl');
    const imgPreview = document.getElementById('imgPreview');
    if (imgInput && imgPreview) {
        imgInput.addEventListener('input', function() {
            imgPreview.src = this.value || '/img/placeholder.jpg';
        });
    }
    
    // Auto-submit filter form
    const filterSelects = document.querySelectorAll('.menu-filter-select');
    const filterForm = document.getElementById('menuFilterForm');
    if (filterSelects && filterForm) {
        filterSelects.forEach(sel => {
            sel.addEventListener('change', () => filterForm.submit());
        });
    }
});
