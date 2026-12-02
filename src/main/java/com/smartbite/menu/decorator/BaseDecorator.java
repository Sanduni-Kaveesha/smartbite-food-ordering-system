package com.smartbite.menu.decorator;

import java.math.BigDecimal;

public abstract class BaseDecorator implements MenuItemComponent {

    protected final MenuItemComponent wrappedItem;

    public BaseDecorator(MenuItemComponent wrappedItem) {
        this.wrappedItem = wrappedItem;
    }

    @Override
    public String getDescription() {
        return wrappedItem.getDescription();
    }

    @Override
    public BigDecimal getPrice() {
        return wrappedItem.getPrice();
    }

    @Override
    public Long getBaseItemId() {
        return wrappedItem.getBaseItemId();
    }
}
