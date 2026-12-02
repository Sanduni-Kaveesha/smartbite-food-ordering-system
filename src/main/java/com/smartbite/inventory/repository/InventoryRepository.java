package com.smartbite.inventory.repository;

import com.smartbite.inventory.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByItemName(String itemName);

    @Query("SELECT i FROM InventoryItem i WHERE i.quantity <= i.reorderLevel ORDER BY i.quantity ASC")
    List<InventoryItem> findLowStockItems();

    long countByQuantityLessThanEqual(Integer threshold);
}
