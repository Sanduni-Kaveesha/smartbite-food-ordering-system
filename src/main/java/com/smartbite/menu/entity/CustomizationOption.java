package com.smartbite.menu.entity;

import com.smartbite.menu.enums.CustomizationGroup;
import com.smartbite.menu.enums.SelectionMode;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "customization_options")
public class CustomizationOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "customization_group", nullable = false, length = 50)
    private CustomizationGroup customizationGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "selection_mode", nullable = false, length = 20)
    private SelectionMode selectionMode;

    @Column(name = "additional_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalPrice = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean active = true;

    public CustomizationOption() {}

    public CustomizationOption(MenuItem menuItem, String name, CustomizationGroup group, SelectionMode mode, BigDecimal price) {
        this.menuItem = menuItem;
        this.name = name;
        this.customizationGroup = group;
        this.selectionMode = mode;
        this.additionalPrice = price != null ? price : BigDecimal.ZERO;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CustomizationGroup getCustomizationGroup() { return customizationGroup; }
    public void setCustomizationGroup(CustomizationGroup customizationGroup) { this.customizationGroup = customizationGroup; }

    public SelectionMode getSelectionMode() { return selectionMode; }
    public void setSelectionMode(SelectionMode selectionMode) { this.selectionMode = selectionMode; }

    public BigDecimal getAdditionalPrice() { return additionalPrice; }
    public void setAdditionalPrice(BigDecimal additionalPrice) { this.additionalPrice = additionalPrice; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public boolean isAvailable() { return Boolean.TRUE.equals(active); }
    public void setAvailable(boolean available) { this.active = available; }

    public String getAppliesToName() {
        return menuItem != null ? menuItem.getName() : "—";
    }

    public String getGroupDisplayName() {
        return customizationGroup != null ? customizationGroup.getLabel() : "";
    }

    public Integer getDisplayOrder() {
        return 0;
    }
}
