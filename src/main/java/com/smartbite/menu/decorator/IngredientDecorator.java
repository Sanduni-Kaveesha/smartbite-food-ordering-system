package com.smartbite.menu.decorator;

import java.math.BigDecimal;

public class IngredientDecorator extends BaseDecorator {

    private final String ingredientName;
    private final BigDecimal additionalCost;

    public IngredientDecorator(MenuItemComponent wrappedItem, String ingredientName, BigDecimal additionalCost) {
        super(wrappedItem);
        this.ingredientName = ingredientName;
        this.additionalCost = additionalCost != null ? additionalCost : BigDecimal.ZERO;
    }

    @Override
    public String getDescription() {
        return wrappedItem.getDescription() + " + " + ingredientName;
    }

    @Override
    public BigDecimal getPrice() {
        return wrappedItem.getPrice().add(additionalCost);
    }
}
