package com.smartbite.menu.decorator;

import java.math.BigDecimal;

public class SizeDecorator extends BaseDecorator {

    private final String sizeName;
    private final BigDecimal additionalCost;

    public SizeDecorator(MenuItemComponent wrappedItem, String sizeName, BigDecimal additionalCost) {
        super(wrappedItem);
        this.sizeName = sizeName;
        this.additionalCost = additionalCost != null ? additionalCost : BigDecimal.ZERO;
    }

    @Override
    public String getDescription() {
        return wrappedItem.getDescription() + " (" + sizeName + ")";
    }

    @Override
    public BigDecimal getPrice() {
        return wrappedItem.getPrice().add(additionalCost);
    }
}
