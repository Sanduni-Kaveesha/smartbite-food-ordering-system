package com.smartbite.restaurant.repository;

import com.smartbite.restaurant.entity.OperatingHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OperatingHoursRepository extends JpaRepository<OperatingHours, Long> {
    Optional<OperatingHours> findByDayOfWeek(Integer dayOfWeek);
}
