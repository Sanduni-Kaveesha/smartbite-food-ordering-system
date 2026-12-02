package com.smartbite.restaurant.repository;

import com.smartbite.restaurant.entity.SpecialOperatingHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SpecialOperatingHoursRepository extends JpaRepository<SpecialOperatingHours, Long> {
    Optional<SpecialOperatingHours> findBySpecialDate(LocalDate specialDate);
}
