package com.smartbite.menu.dto;

import com.smartbite.menu.enums.CustomizationGroup;
import com.smartbite.menu.enums.SelectionMode;
import java.math.BigDecimal;

public class CustomizationOptionDto {

    private Long id;
    private String name;
    private String description;
    private BigDecimal additionalPrice = BigDecimal.ZERO;
    private CustomizationGroup customizationGroup;
    private SelectionMode selectionMode = SelectionMode.MULTIPLE;
    private boolean available = true;
    private Integer displayOrder = 0;
    private Long menuItemId;
    private Long categoryId;

    public CustomizationOptionDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getAdditionalPrice() { return additionalPrice; }
    public void setAdditionalPrice(BigDecimal additionalPrice) { this.additionalPrice = additionalPrice; }

    public CustomizationGroup getCustomizationGroup() { return customizationGroup; }
    public void setCustomizationGroup(CustomizationGroup customizationGroup) { this.customizationGroup = customizationGroup; }

    public SelectionMode getSelectionMode() { return selectionMode; }
    public void setSelectionMode(SelectionMode selectionMode) { this.selectionMode = selectionMode; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
