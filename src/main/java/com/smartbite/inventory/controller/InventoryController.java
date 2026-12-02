package com.smartbite.inventory.controller;

import com.smartbite.inventory.entity.InventoryItem;
import com.smartbite.inventory.service.InventoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public String listItems(Model model) {
        model.addAttribute("items", inventoryService.getAllItems());
        model.addAttribute("lowStockItems", inventoryService.getLowStockItems());
        return "inventory/inventory-list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("item", new InventoryItem());
        return "inventory/inventory-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        InventoryItem item = inventoryService.getItemById(id);
        model.addAttribute("item", item);
        return "inventory/inventory-form";
    }

    @PostMapping("/save")
    public String saveItem(@ModelAttribute InventoryItem item, RedirectAttributes redirectAttributes) {
        if (item.getId() == null) {
            inventoryService.addItem(item);
            redirectAttributes.addFlashAttribute("successMessage", "Inventory item added.");
        } else {
            inventoryService.updateItem(item.getId(), item);
            redirectAttributes.addFlashAttribute("successMessage", "Inventory item updated.");
        }
        return "redirect:/inventory";
    }

    @GetMapping("/delete/{id}")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        inventoryService.deleteItem(id);
        redirectAttributes.addFlashAttribute("successMessage", "Inventory item deleted.");
        return "redirect:/inventory";
    }

    @PostMapping("/restock/{id}")
    public String restock(@PathVariable Long id,
                          @RequestParam(value = "amount", defaultValue = "10") int amount,
                          RedirectAttributes redirectAttributes) {
        inventoryService.restock(id, amount);
        redirectAttributes.addFlashAttribute("successMessage", "Restocked successfully (" + amount + " units added).");
        return "redirect:/inventory";
    }
}
