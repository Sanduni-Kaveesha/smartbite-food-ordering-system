package com.smartbite.customer.service;

import java.io.Serializable;
import java.util.*;

public class Cart implements Serializable {

    public static class CartEntry implements Serializable {
        private String id;
        private Long menuItemId;
        private int quantity;
        private List<Long> selectedOptionIds = new ArrayList<>();

        public CartEntry() {}

        public CartEntry(String id, Long menuItemId, int quantity, List<Long> selectedOptionIds) {
            this.id = id;
            this.menuItemId = menuItemId;
            this.quantity = quantity;
            this.selectedOptionIds = selectedOptionIds != null ? new ArrayList<>(selectedOptionIds) : new ArrayList<>();
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public Long getMenuItemId() { return menuItemId; }
        public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public List<Long> getSelectedOptionIds() { return selectedOptionIds; }
        public void setSelectedOptionIds(List<Long> selectedOptionIds) { this.selectedOptionIds = selectedOptionIds; }
    }

    private final Map<String, CartEntry> entries = new LinkedHashMap<>();

    public static String buildKey(Long menuItemId, List<Long> optionIds) {
        if (menuItemId == null) return "";
        if (optionIds == null || optionIds.isEmpty()) {
            return String.valueOf(menuItemId);
        }
        List<Long> sorted = new ArrayList<>(optionIds);
        Collections.sort(sorted);
        return menuItemId + "_" + sorted;
    }

    public void addItem(Long menuItemId, int quantity) {
        addItem(menuItemId, quantity, Collections.emptyList());
    }

    public void addItem(Long menuItemId, int quantity, List<Long> optionIds) {
        if (menuItemId == null || quantity <= 0) return;
        String key = buildKey(menuItemId, optionIds);
        CartEntry entry = entries.get(key);
        if (entry != null) {
            entry.setQuantity(entry.getQuantity() + quantity);
        } else {
            entries.put(key, new CartEntry(key, menuItemId, quantity, optionIds));
        }
    }

    public void updateQuantity(String cartKey, int quantity) {
        if (cartKey == null) return;
        if (quantity <= 0) {
            entries.remove(cartKey);
        } else {
            CartEntry entry = entries.get(cartKey);
            if (entry != null) {
                entry.setQuantity(quantity);
            }
        }
    }

    public void updateQuantity(Long menuItemId, int quantity) {
        if (menuItemId == null) return;
        updateQuantity(String.valueOf(menuItemId), quantity);
    }

    public void removeItem(String cartKey) {
        if (cartKey != null) {
            entries.remove(cartKey);
        }
    }

    public void removeItem(Long menuItemId) {
        if (menuItemId == null) return;
        removeItem(String.valueOf(menuItemId));
    }

    public void clear() {
        entries.clear();
    }

    public Map<String, CartEntry> getEntries() {
        return Collections.unmodifiableMap(entries);
    }

    public Map<Long, Integer> getItems() {
        Map<Long, Integer> map = new LinkedHashMap<>();
        for (CartEntry entry : entries.values()) {
            map.merge(entry.getMenuItemId(), entry.getQuantity(), Integer::sum);
        }
        return Collections.unmodifiableMap(map);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }
}
