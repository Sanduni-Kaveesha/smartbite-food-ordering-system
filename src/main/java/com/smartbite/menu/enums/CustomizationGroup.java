package com.smartbite.menu.enums;

public enum CustomizationGroup {
    SIZE,
    CRUST,
    BASE,
    TOPPING,
    PROTEIN,
    INGREDIENT,
    CHEESE,
    SAUCE,
    SPICE_LEVEL,
    DRINK_SIZE,
    OTHER;

    public String getLabel() {
        return switch (this) {
            case SIZE -> "Portion / Size";
            case CRUST -> "Crust Style";
            case BASE -> "Base Sauce";
            case TOPPING -> "Toppings & Add-ons";
            case PROTEIN -> "Patty / Protein";
            case INGREDIENT -> "Ingredients";
            case CHEESE -> "Cheese Choice";
            case SAUCE -> "Sauces & Dips";
            case SPICE_LEVEL -> "Spice Level";
            case DRINK_SIZE -> "Drink Size";
            case OTHER -> "Other Options";
        };
    }
}
