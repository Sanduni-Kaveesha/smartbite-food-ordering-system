package com.smartbite.staff.repository;

import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.enums.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    List<Staff> findByActiveTrue();
    List<Staff> findByRole(StaffRole role);
    Optional<Staff> findByEmail(String email);
    Optional<Staff> findByUserId(Long userId);
}
