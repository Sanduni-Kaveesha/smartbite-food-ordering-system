package com.smartbite.menu.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.menu.entity.MenuCategory;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.repository.MenuCategoryRepository;
import com.smartbite.menu.repository.MenuItemRepository;
import com.smartbite.menu.repository.MenuItemSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final MenuCategoryRepository categoryRepository;

    public MenuService(MenuItemRepository menuItemRepository,
                       MenuCategoryRepository categoryRepository) {
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<MenuCategory> getAllActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    public List<MenuCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<MenuItem> getAllAvailableItems() {
        return menuItemRepository.findByAvailableTrue();
    }

    public List<MenuItem> getAllItems() {
        return menuItemRepository.findAll();
    }

    public MenuItem getItemById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + id));
    }

    public List<MenuItem> searchAndFilter(Long categoryId, String search, boolean customerOnly) {
        Specification<MenuItem> spec = Specification.where(null);
        if (customerOnly) {
            spec = spec.and(MenuItemSpecifications.isAvailable());
        }
        if (categoryId != null && categoryId > 0) {
            spec = spec.and(MenuItemSpecifications.inCategory(categoryId));
        }
        if (search != null && !search.trim().isEmpty()) {
            spec = spec.and(MenuItemSpecifications.nameOrDescriptionContains(search));
        }
        return menuItemRepository.findAll(spec);
    }

    @Transactional
    public MenuItem saveItem(MenuItem item) {
        return menuItemRepository.save(item);
    }

    @Transactional
    public void deleteItem(Long id) {
        menuItemRepository.deleteById(id);
    }

    @Transactional
    public MenuItem toggleAvailability(Long id) {
        MenuItem item = getItemById(id);
        item.setAvailable(!item.getAvailable());
        return menuItemRepository.save(item);
    }

    /**
     * Manager list filter: filter by category, availability (AVAILABLE/UNAVAILABLE), and keyword.
     */
    public List<MenuItem> searchAndFilterManager(Long categoryId, String availability, String keyword) {
        List<MenuItem> all = menuItemRepository.findAll();
        return all.stream()
                .filter(i -> categoryId == null || (i.getCategory() != null && i.getCategory().getId().equals(categoryId)))
                .filter(i -> {
                    if (availability == null || availability.isBlank()) return true;
                    if ("AVAILABLE".equalsIgnoreCase(availability)) return Boolean.TRUE.equals(i.getAvailable());
                    if ("SOLD_OUT".equalsIgnoreCase(availability) || "UNAVAILABLE".equalsIgnoreCase(availability))
                        return Boolean.FALSE.equals(i.getAvailable());
                    return true;
                })
                .filter(i -> {
                    if (keyword == null || keyword.isBlank()) return true;
                    String q = keyword.toLowerCase();
                    return (i.getName() != null && i.getName().toLowerCase().contains(q))
                            || (i.getDescription() != null && i.getDescription().toLowerCase().contains(q));
                })
                .collect(java.util.stream.Collectors.toList());
    }
}
