package com.smartbite.customer.service;

import com.smartbite.menu.entity.CustomizationOption;
import com.smartbite.menu.entity.MenuItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartLine {

    private final String cartKey;
    private final MenuItem menuItem;
    private int quantity;
    private final List<CustomizationOption> customizations;
    private final BigDecimal unitPrice;
    private final String customizationNotes;

    public CartLine(MenuItem menuItem, int quantity) {
        this(String.valueOf(menuItem != null ? menuItem.getId() : ""), menuItem, quantity, new ArrayList<>());
    }

    public CartLine(String cartKey, MenuItem menuItem, int quantity, List<CustomizationOption> customizations) {
        this.cartKey = cartKey != null ? cartKey : String.valueOf(menuItem != null ? menuItem.getId() : "");
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.customizations = customizations != null ? customizations : new ArrayList<>();

        BigDecimal price = (menuItem != null && menuItem.getPrice() != null) ? menuItem.getPrice() : BigDecimal.ZERO;
        List<String> notes = new ArrayList<>();
        for (CustomizationOption opt : this.customizations) {
            if (opt.getAdditionalPrice() != null && opt.getAdditionalPrice().compareTo(BigDecimal.ZERO) > 0) {
                price = price.add(opt.getAdditionalPrice());
                notes.add(opt.getName() + " (+Rs. " + opt.getAdditionalPrice() + ")");
            } else {
                notes.add(opt.getName());
            }
        }
        this.unitPrice = price;
        this.customizationNotes = String.join(", ", notes);
    }

    public String getCartKey() { return cartKey; }
    public MenuItem getMenuItem() { return menuItem; }
    public MenuItem getItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public List<CustomizationOption> getCustomizations() { return customizations; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getCustomizationNotes() { return customizationNotes; }

    public boolean isAvailable() {
        return menuItem != null && Boolean.TRUE.equals(menuItem.getAvailable());
    }

    public BigDecimal getSubtotal() {
        if (unitPrice == null) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
