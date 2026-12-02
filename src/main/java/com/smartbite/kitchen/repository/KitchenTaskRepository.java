package com.smartbite.kitchen.repository;

import com.smartbite.kitchen.entity.KitchenTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KitchenTaskRepository extends JpaRepository<KitchenTask, Long> {

    List<KitchenTask> findAllByOrderByCreatedAtDesc();

    List<KitchenTask> findByStatusOrderByCreatedAtDesc(String status);

    List<KitchenTask> findByStaffIdOrderByCreatedAtDesc(Long staffId);

    List<KitchenTask> findByFoodCategoryOrderByCreatedAtDesc(String foodCategory);

    Optional<KitchenTask> findByTaskNumber(String taskNumber);

    long countByStatus(String status);

    long countByStaffIdAndStatusIn(Long staffId, List<String> statuses);
}
