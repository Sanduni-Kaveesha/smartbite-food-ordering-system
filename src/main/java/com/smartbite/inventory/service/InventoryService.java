package com.smartbite.inventory.service;

import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.inventory.entity.InventoryItem;
import com.smartbite.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public List<InventoryItem> getAllItems() {
        return inventoryRepository.findAll();
    }

    public List<InventoryItem> getLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }

    public InventoryItem getItemById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with ID: " + id));
    }

    public Optional<InventoryItem> findByName(String name) {
        return inventoryRepository.findByItemName(name);
    }

    @Transactional
    public InventoryItem addItem(InventoryItem item) {
        item.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(item);
    }

    @Transactional
    public InventoryItem updateItem(Long id, InventoryItem updated) {
        InventoryItem existing = getItemById(id);
        existing.setItemName(updated.getItemName());
        existing.setCategory(updated.getCategory());
        existing.setQuantity(updated.getQuantity());
        existing.setUnit(updated.getUnit());
        existing.setPrice(updated.getPrice());
        existing.setReorderLevel(updated.getReorderLevel());
        existing.setSupplier(updated.getSupplier());
        existing.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(existing);
    }

    @Transactional
    public void deleteItem(Long id) {
        inventoryRepository.deleteById(id);
    }

    @Transactional
    public InventoryItem restock(Long id, int amount) {
        if (amount <= 0) {
            throw new BusinessRuleException("Restock amount must be greater than zero.");
        }
        InventoryItem item = getItemById(id);
        item.setQuantity(item.getQuantity() + amount);
        item.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(item);
    }

    @Transactional
    public InventoryItem deductStock(Long id, int amount) {
        InventoryItem item = getItemById(id);
        int remaining = item.getQuantity() - amount;
        if (remaining < 0) {
            remaining = 0;
        }
        item.setQuantity(remaining);
        item.setLastUpdated(LocalDateTime.now());
        return inventoryRepository.save(item);
    }

    @Transactional
    public void deductStockForMenuItem(String menuItemName, int quantity) {
        // Automatically deduct corresponding pantry items when order goes to kitchen
        if (menuItemName == null) return;
        String lower = menuItemName.toLowerCase();
        if (lower.contains("burger")) {
            findByName("Beef Patties").ifPresent(i -> deductStock(i.getId(), quantity));
            findByName("Burger Buns").ifPresent(i -> deductStock(i.getId(), quantity));
        } else if (lower.contains("rice")) {
            findByName("Basmati Rice").ifPresent(i -> deductStock(i.getId(), quantity));
            findByName("Cooking Oil").ifPresent(i -> deductStock(i.getId(), quantity));
        } else if (lower.contains("pizza")) {
            findByName("Mozzarella Cheese").ifPresent(i -> deductStock(i.getId(), quantity));
        }
    }
}
