package com.smartbite.menu.decorator;

import java.math.BigDecimal;

public interface MenuItemComponent {
    String getDescription();
    BigDecimal getPrice();
    Long getBaseItemId();
}
