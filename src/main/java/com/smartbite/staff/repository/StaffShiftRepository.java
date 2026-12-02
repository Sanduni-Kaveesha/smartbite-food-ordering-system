package com.smartbite.staff.repository;

import com.smartbite.staff.entity.StaffShift;
import com.smartbite.staff.enums.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StaffShiftRepository extends JpaRepository<StaffShift, Long> {
    List<StaffShift> findByDate(LocalDate date);
    List<StaffShift> findByStaffId(Long staffId);
    List<StaffShift> findByDateAndStatus(LocalDate date, ShiftStatus status);
    long countByDateAndStatus(LocalDate date, ShiftStatus status);
}
