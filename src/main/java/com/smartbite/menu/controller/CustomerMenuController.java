package com.smartbite.menu.controller;

import com.smartbite.menu.entity.MenuCategory;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.service.MenuCustomizationService;
import com.smartbite.menu.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Controller
public class CustomerMenuController {

    private final MenuService menuService;
    private final MenuCustomizationService customizationService;

    public CustomerMenuController(MenuService menuService,
                                  MenuCustomizationService customizationService) {
        this.menuService = menuService;
        this.customizationService = customizationService;
    }

    @GetMapping({"/menu", "/customer/menu"})
    public String viewMenu(@RequestParam(value = "category", required = false) Long categoryId,
                           @RequestParam(value = "q", required = false) String q,
                           @RequestParam(value = "search", required = false) String search,
                           @RequestParam(value = "availableOnly", required = false, defaultValue = "false") boolean availableOnly,
                           Model model) {
        String searchQuery = (q != null && !q.trim().isEmpty()) ? q : search;
        List<MenuCategory> categories = menuService.getAllActiveCategories();
        List<MenuItem> items = menuService.searchAndFilter(categoryId, searchQuery, true);

        // Group items by category for the template
        Map<MenuCategory, List<MenuItem>> groupedItems = new LinkedHashMap<>();
        for (MenuItem item : items) {
            groupedItems.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
        }

        boolean filtersActive = (searchQuery != null && !searchQuery.trim().isEmpty()) || (categoryId != null && categoryId > 0) || availableOnly;

        model.addAttribute("categories", categories);
        model.addAttribute("menuItems", items);
        model.addAttribute("groupedItems", groupedItems);
        model.addAttribute("resultCount", items.size());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("availableOnly", availableOnly);
        model.addAttribute("filtersActive", filtersActive);

        // Build category URLs for category chips
        model.addAttribute("allCategoriesUrl", "/customer/menu" + (searchQuery != null ? "?q=" + searchQuery : ""));
        Map<Long, String> categoryLinks = new LinkedHashMap<>();
        for (MenuCategory c : categories) {
            String url = "/customer/menu?category=" + c.getId() + (searchQuery != null ? "&q=" + searchQuery : "");
            categoryLinks.put(c.getId(), url);
        }
        model.addAttribute("categoryLinks", categoryLinks);
        Set<Long> customizableItemIds = new HashSet<>();
        for (MenuItem itm : items) {
            if (customizationService.isCustomizable(itm)) {
                customizableItemIds.add(itm.getId());
            }
        }
        model.addAttribute("customizableItemIds", customizableItemIds);

        return "customer/menu";
    }

    @GetMapping({"/menu/items/{id}", "/customer/menu/items/{id}"})
    public String viewMenuItemDetails(@PathVariable Long id, Model model) {
        MenuItem item = menuService.getItemById(id);
        List<com.smartbite.menu.entity.CustomizationOption> options = customizationService.getOptionsForMenuItem(id);
        Map<com.smartbite.menu.enums.CustomizationGroup, List<com.smartbite.menu.entity.CustomizationOption>> grouped =
                customizationService.getOptionsGrouped(options);

        model.addAttribute("item", item);
        model.addAttribute("customizations", options);
        model.addAttribute("groupedCustomizations", grouped);
        model.addAttribute("hasCustomizations", !options.isEmpty());
        return "customer/item-detail";
    }
}
