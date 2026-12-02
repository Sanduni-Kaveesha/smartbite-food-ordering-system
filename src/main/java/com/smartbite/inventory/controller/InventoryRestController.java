package com.smartbite.inventory.controller;

import com.smartbite.common.response.ApiResponse;
import com.smartbite.inventory.entity.InventoryItem;
import com.smartbite.inventory.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryRestController {

    private final InventoryService inventoryService;

    public InventoryRestController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryItem>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getAllItems()));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryItem>>> getLowStock() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getLowStockItems()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryItem>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getItemById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryItem>> create(@RequestBody InventoryItem item) {
        return ResponseEntity.ok(ApiResponse.ok("Item created", inventoryService.addItem(item)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryItem>> update(@PathVariable Long id, @RequestBody InventoryItem item) {
        return ResponseEntity.ok(ApiResponse.ok("Item updated", inventoryService.updateItem(id, item)));
    }

    @PostMapping("/{id}/restock")
    public ResponseEntity<ApiResponse<InventoryItem>> restock(@PathVariable Long id, @RequestParam(defaultValue = "10") int amount) {
        return ResponseEntity.ok(ApiResponse.ok("Item restocked", inventoryService.restock(id, amount)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        inventoryService.deleteItem(id);
        return ResponseEntity.ok(ApiResponse.ok("Item deleted", "OK"));
    }
}
