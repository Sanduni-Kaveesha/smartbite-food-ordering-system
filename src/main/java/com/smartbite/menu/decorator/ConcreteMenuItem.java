package com.smartbite.menu.decorator;

import com.smartbite.menu.entity.MenuItem;
import java.math.BigDecimal;

public class ConcreteMenuItem implements MenuItemComponent {

    private final Long id;
    private final String name;
    private final BigDecimal basePrice;

    public ConcreteMenuItem(MenuItem item) {
        this.id = item.getId();
        this.name = item.getName();
        this.basePrice = item.getPrice();
    }

    public ConcreteMenuItem(Long id, String name, BigDecimal basePrice) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
    }

    @Override
    public String getDescription() {
        return name;
    }

    @Override
    public BigDecimal getPrice() {
        return basePrice;
    }

    @Override
    public Long getBaseItemId() {
        return id;
    }
}
