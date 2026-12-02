package com.smartbite.menu.controller;

import com.smartbite.menu.dto.CustomizationOptionDto;
import com.smartbite.menu.entity.CustomizationOption;
import com.smartbite.menu.entity.MenuCategory;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.enums.CustomizationGroup;
import com.smartbite.menu.enums.SelectionMode;
import com.smartbite.menu.service.MenuCustomizationService;
import com.smartbite.menu.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
public class ManagerMenuController {

    private final MenuService menuService;
    private final MenuCustomizationService customizationService;

    public ManagerMenuController(MenuService menuService,
                                 MenuCustomizationService customizationService) {
        this.menuService = menuService;
        this.customizationService = customizationService;
    }

    // ─── Redirect legacy URLs ────────────────────────────────────────────────
    @GetMapping("/manage/menu")
    public String redirectToMenu() {
        return "redirect:/menu/manage";
    }

    // ─── Menu Management Grid ────────────────────────────────────────────────
    @GetMapping("/menu/manage")
    public String listMenuItems(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) String keyword,
            Model model) {

        List<MenuItem> items = menuService.searchAndFilterManager(categoryId, availability, keyword);
        List<MenuCategory> categories = menuService.getAllCategories();

        Set<Long> customizableIds = new HashSet<>();
        for (MenuItem item : menuService.getAllItems()) {
            if (customizationService.isCustomizable(item)) {
                customizableIds.add(item.getId());
            }
        }

        model.addAttribute("menuItems", items);
        model.addAttribute("categories", categories);
        model.addAttribute("customizableItemIds", customizableIds);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedAvailability", availability);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activePage", "menu");
        return "restaurant/menu/list";
    }

    // ─── Add Menu Item Form ──────────────────────────────────────────────────
    @GetMapping("/menu/manage/add")
    public String addMenuItemForm(Model model) {
        MenuItem item = new MenuItem();
        item.setAvailable(true);
        item.setPreparationTimeMinutes(15);

        model.addAttribute("item", item);
        model.addAttribute("categories", menuService.getAllActiveCategories());
        model.addAttribute("customizations", Collections.emptyList());
        model.addAttribute("customizationGroups", CustomizationGroup.values());
        model.addAttribute("selectionModes", SelectionMode.values());
        model.addAttribute("formTitle", "Add Menu Item");
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "menu");
        return "restaurant/menu/form";
    }

    // ─── Edit Menu Item Form ─────────────────────────────────────────────────
    @GetMapping("/menu/manage/edit/{id}")
    public String editMenuItemForm(@PathVariable Long id, Model model) {
        MenuItem item = menuService.getItemById(id);
        List<CustomizationOption> existingCustomizations = customizationService.getAllOptionsForMenuItem(id);

        model.addAttribute("item", item);
        model.addAttribute("categories", menuService.getAllActiveCategories());
        model.addAttribute("customizations", existingCustomizations);
        model.addAttribute("customizationGroups", CustomizationGroup.values());
        model.addAttribute("selectionModes", SelectionMode.values());
        model.addAttribute("formTitle", "Edit Menu Item");
        model.addAttribute("isEdit", true);
        model.addAttribute("itemId", id);
        model.addAttribute("activePage", "menu");
        return "restaurant/menu/form";
    }

    // ─── Save Menu Item & Configured Customizations ──────────────────────────
    @PostMapping("/menu/manage/save")
    public String saveMenuItem(
            @ModelAttribute MenuItem item,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "customOptionName", required = false) List<String> customOptionNames,
            @RequestParam(value = "customOptionGroup", required = false) List<String> customOptionGroups,
            @RequestParam(value = "customOptionMode", required = false) List<String> customOptionModes,
            @RequestParam(value = "customOptionPrice", required = false) List<BigDecimal> customOptionPrices,
            RedirectAttributes redirectAttributes) {

        item.setCategory(menuService.getAllCategories().stream()
                .filter(c -> c.getId().equals(categoryId))
                .findFirst()
                .orElse(null));

        MenuItem saved = menuService.saveItem(item);

        // Update or insert configured customization options for this item
        if (customOptionNames != null && !customOptionNames.isEmpty()) {
            // Remove previous customizations if editing to sync with new form rows
            List<CustomizationOption> old = customizationService.getAllOptionsForMenuItem(saved.getId());
            for (CustomizationOption o : old) {
                customizationService.deleteOption(o.getId());
            }

            for (int i = 0; i < customOptionNames.size(); i++) {
                String name = customOptionNames.get(i);
                if (name == null || name.trim().isEmpty()) continue;

                CustomizationGroup group = CustomizationGroup.OTHER;
                if (customOptionGroups != null && i < customOptionGroups.size() && customOptionGroups.get(i) != null) {
                    try {
                        group = CustomizationGroup.valueOf(customOptionGroups.get(i));
                    } catch (Exception ignored) {}
                }

                SelectionMode mode = SelectionMode.MULTIPLE;
                if (customOptionModes != null && i < customOptionModes.size() && customOptionModes.get(i) != null) {
                    try {
                        mode = SelectionMode.valueOf(customOptionModes.get(i));
                    } catch (Exception ignored) {}
                }

                BigDecimal price = BigDecimal.ZERO;
                if (customOptionPrices != null && i < customOptionPrices.size() && customOptionPrices.get(i) != null) {
                    price = customOptionPrices.get(i);
                }

                CustomizationOption opt = new CustomizationOption(saved, name.trim(), group, mode, price);
                customizationService.saveOption(opt);
            }
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Menu item '" + saved.getName() + "' and customization options saved successfully.");
        return "redirect:/menu/manage";
    }

    // ─── Toggle Menu Item Availability ───────────────────────────────────────
    @PostMapping("/menu/manage/toggle/{id}")
    public String toggleAvailability(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        MenuItem item = menuService.getItemById(id);
        item.setAvailable(!Boolean.TRUE.equals(item.getAvailable()));
        menuService.saveItem(item);
        String status = Boolean.TRUE.equals(item.getAvailable()) ? "Available" : "Sold Out";
        redirectAttributes.addFlashAttribute("successMessage", "'" + item.getName() + "' marked as " + status + ".");
        return "redirect:/menu/manage";
    }

    // ─── Delete Menu Item ────────────────────────────────────────────────────
    @PostMapping("/menu/manage/delete/{id}")
    public String deleteMenuItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            MenuItem item = menuService.getItemById(id);
            menuService.deleteItem(id);
            redirectAttributes.addFlashAttribute("successMessage", "Menu item '" + item.getName() + "' deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Cannot delete this item — it is referenced in existing customer orders. Please set it to Unavailable instead.");
        }
        return "redirect:/menu/manage";
    }

    // ─── Shortcut to Item Customizations ─────────────────────────────────────
    @GetMapping({"/menu/manage/customizations/{itemId}", "/menu/{itemId}/customize"})
    public String configureItemCustomizations(@PathVariable Long itemId) {
        return "redirect:/menu/manage/edit/" + itemId + "#customizationSection";
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  CUSTOMIZATION MANAGEMENT DASHBOARD (All Options List & Standalone CRUD)
    // ══════════════════════════════════════════════════════════════════════════

    @GetMapping("/menu/customization")
    public String customizationList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean available,
            Model model) {

        List<CustomizationOption> all = customizationService.getAllOptions();

        if (categoryId != null) {
            all = all.stream()
                    .filter(o -> o.getMenuItem() != null && o.getMenuItem().getCategory() != null && categoryId.equals(o.getMenuItem().getCategory().getId()))
                    .toList();
        }
        if (available != null) {
            all = all.stream()
                    .filter(o -> available.equals(o.getActive()))
                    .toList();
        }

        Map<CustomizationGroup, List<CustomizationOption>> grouped = customizationService.getOptionsGrouped(all);

        model.addAttribute("groupedOptions", grouped);
        model.addAttribute("allOptions", all);
        model.addAttribute("categories", menuService.getAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedAvailable", available);
        model.addAttribute("totalCount", all.size());
        model.addAttribute("customizationGroups", CustomizationGroup.values());
        model.addAttribute("activePage", "menu");
        return "restaurant/menu/customization-list";
    }

    @GetMapping("/menu/customization/new")
    public String showCreateCustomizationForm(Model model) {
        CustomizationOptionDto dto = new CustomizationOptionDto();
        dto.setAvailable(true);
        dto.setSelectionMode(SelectionMode.MULTIPLE);

        model.addAttribute("customizationOptionDto", dto);
        model.addAttribute("categories", menuService.getAllCategories());
        model.addAttribute("menuItems", menuService.getAllItems());
        model.addAttribute("customizationGroups", CustomizationGroup.values());
        model.addAttribute("selectionModes", SelectionMode.values());
        model.addAttribute("formTitle", "Add Customization Option");
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "menu");
        return "restaurant/menu/customization-form";
    }

    @PostMapping("/menu/customization/new")
    public String createCustomizationOption(
            @ModelAttribute("customizationOptionDto") CustomizationOptionDto dto,
            RedirectAttributes redirectAttributes) {

        List<MenuItem> targetItems = new ArrayList<>();
        if (dto.getMenuItemId() != null) {
            targetItems.add(menuService.getItemById(dto.getMenuItemId()));
        } else if (dto.getCategoryId() != null) {
            targetItems.addAll(menuService.getAllItems().stream()
                    .filter(i -> i.getCategory() != null && dto.getCategoryId().equals(i.getCategory().getId()))
                    .toList());
        }

        if (targetItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select either a Menu Item or a Category.");
            return "redirect:/menu/customization/new";
        }

        for (MenuItem target : targetItems) {
            CustomizationOption option = new CustomizationOption(
                    target,
                    dto.getName(),
                    dto.getCustomizationGroup(),
                    dto.getSelectionMode(),
                    dto.getAdditionalPrice() != null ? dto.getAdditionalPrice() : BigDecimal.ZERO
            );
            option.setActive(dto.isAvailable());
            customizationService.saveOption(option);
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Customization option '" + dto.getName() + "' added for " + targetItems.size() + " item(s).");
        return "redirect:/menu/customization";
    }

    @GetMapping("/menu/customization/{id}/edit")
    public String showEditCustomizationForm(@PathVariable Long id, Model model) {
        CustomizationOption opt = customizationService.getOptionById(id);
        CustomizationOptionDto dto = new CustomizationOptionDto();
        dto.setId(opt.getId());
        dto.setName(opt.getName());
        dto.setAdditionalPrice(opt.getAdditionalPrice());
        dto.setCustomizationGroup(opt.getCustomizationGroup());
        dto.setSelectionMode(opt.getSelectionMode());
        dto.setAvailable(Boolean.TRUE.equals(opt.getActive()));
        if (opt.getMenuItem() != null) {
            dto.setMenuItemId(opt.getMenuItem().getId());
            if (opt.getMenuItem().getCategory() != null) {
                dto.setCategoryId(opt.getMenuItem().getCategory().getId());
            }
        }

        model.addAttribute("customizationOptionDto", dto);
        model.addAttribute("optionId", id);
        model.addAttribute("categories", menuService.getAllCategories());
        model.addAttribute("menuItems", menuService.getAllItems());
        model.addAttribute("customizationGroups", CustomizationGroup.values());
        model.addAttribute("selectionModes", SelectionMode.values());
        model.addAttribute("formTitle", "Edit Customization Option");
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "menu");
        return "restaurant/menu/customization-form";
    }

    @PostMapping("/menu/customization/{id}/edit")
    public String updateCustomizationOption(
            @PathVariable Long id,
            @ModelAttribute("customizationOptionDto") CustomizationOptionDto dto,
            RedirectAttributes redirectAttributes) {

        CustomizationOption opt = customizationService.getOptionById(id);
        opt.setName(dto.getName());
        opt.setAdditionalPrice(dto.getAdditionalPrice() != null ? dto.getAdditionalPrice() : BigDecimal.ZERO);
        opt.setCustomizationGroup(dto.getCustomizationGroup());
        opt.setSelectionMode(dto.getSelectionMode());
        opt.setActive(dto.isAvailable());

        if (dto.getMenuItemId() != null) {
            opt.setMenuItem(menuService.getItemById(dto.getMenuItemId()));
        }

        customizationService.saveOption(opt);
        redirectAttributes.addFlashAttribute("successMessage", "Customization option updated successfully.");
        return "redirect:/menu/customization";
    }

    @PostMapping("/menu/customization/{id}/toggle")
    public String toggleCustomizationOption(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        CustomizationOption opt = customizationService.toggleOption(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Option '" + opt.getName() + "' is now " + (opt.isAvailable() ? "Active" : "Inactive") + ".");
        return "redirect:/menu/customization";
    }

    @PostMapping("/menu/customization/{id}/delete")
    public String deleteCustomizationOption(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        customizationService.deleteOption(id);
        redirectAttributes.addFlashAttribute("successMessage", "Customization option deleted.");
        return "redirect:/menu/customization";
    }
}
