package com.smartbite.menu.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.menu.decorator.*;
import com.smartbite.menu.entity.CustomizationOption;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.enums.CustomizationGroup;
import com.smartbite.menu.repository.CustomizationOptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MenuCustomizationService {

    private final CustomizationOptionRepository optionRepository;
    private final MenuService menuService;

    public MenuCustomizationService(CustomizationOptionRepository optionRepository,
                                    MenuService menuService) {
        this.optionRepository = optionRepository;
        this.menuService = menuService;
    }

    public List<CustomizationOption> getAllOptions() {
        return optionRepository.findAll();
    }

    public CustomizationOption getOptionById(Long id) {
        return optionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customization option not found: " + id));
    }

    public List<CustomizationOption> getOptionsForMenuItem(Long menuItemId) {
        return optionRepository.findByMenuItemIdAndActiveTrue(menuItemId);
    }

    public List<CustomizationOption> getAllOptionsForMenuItem(Long menuItemId) {
        return optionRepository.findByMenuItemId(menuItemId);
    }

    public boolean isCustomizable(MenuItem item) {
        if (item == null || item.getId() == null) return false;
        return !optionRepository.findByMenuItemIdAndActiveTrue(item.getId()).isEmpty();
    }

    public java.util.Map<CustomizationGroup, List<CustomizationOption>> getOptionsGrouped(List<CustomizationOption> options) {
        java.util.Map<CustomizationGroup, List<CustomizationOption>> grouped = new java.util.LinkedHashMap<>();
        for (CustomizationOption opt : options) {
            CustomizationGroup grp = opt.getCustomizationGroup() != null ? opt.getCustomizationGroup() : CustomizationGroup.OTHER;
            grouped.computeIfAbsent(grp, k -> new java.util.ArrayList<>()).add(opt);
        }
        return grouped;
    }

    @Transactional
    public CustomizationOption toggleOption(Long id) {
        CustomizationOption opt = getOptionById(id);
        opt.setActive(!Boolean.TRUE.equals(opt.getActive()));
        return optionRepository.save(opt);
    }

    public MenuItemComponent buildDecoratedMenuItem(Long menuItemId, List<Long> selectedOptionIds) {
        MenuItem item = menuService.getItemById(menuItemId);
        MenuItemComponent component = new ConcreteMenuItem(item);

        if (selectedOptionIds == null || selectedOptionIds.isEmpty()) {
            return component;
        }

        List<CustomizationOption> options = optionRepository.findAllById(selectedOptionIds);
        for (CustomizationOption option : options) {
            if (option.getCustomizationGroup() == CustomizationGroup.SIZE) {
                component = new SizeDecorator(component, option.getName(), option.getAdditionalPrice());
            } else {
                component = new IngredientDecorator(component, option.getName(), option.getAdditionalPrice());
            }
        }

        return component;
    }

    @Transactional
    public CustomizationOption saveOption(CustomizationOption option) {
        return optionRepository.save(option);
    }

    @Transactional
    public void deleteOption(Long id) {
        optionRepository.deleteById(id);
    }
}
