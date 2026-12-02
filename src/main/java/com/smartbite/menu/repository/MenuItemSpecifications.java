package com.smartbite.menu.repository;

import com.smartbite.menu.entity.MenuItem;
import org.springframework.data.jpa.domain.Specification;

public class MenuItemSpecifications {

    public static Specification<MenuItem> isAvailable() {
        return (root, query, cb) -> cb.isTrue(root.get("available"));
    }

    public static Specification<MenuItem> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? cb.conjunction() :
                cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<MenuItem> nameOrDescriptionContains(String search) {
        return (root, query, cb) -> {
            if (search == null || search.trim().isEmpty()) {
                return cb.conjunction();
            }
            String pattern = "%" + search.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            );
        };
    }
}
