package com.smartbite.menu.repository;

import com.smartbite.menu.entity.CustomizationOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomizationOptionRepository extends JpaRepository<CustomizationOption, Long> {
    List<CustomizationOption> findByMenuItemIdAndActiveTrue(Long menuItemId);
    List<CustomizationOption> findByMenuItemId(Long menuItemId);
    List<CustomizationOption> findByActiveTrue();
    List<CustomizationOption> findByMenuItemCategoryId(Long categoryId);
}
