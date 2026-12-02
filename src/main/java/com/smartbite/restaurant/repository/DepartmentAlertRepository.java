package com.smartbite.restaurant.repository;

import com.smartbite.restaurant.entity.DepartmentAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentAlertRepository extends JpaRepository<DepartmentAlert, Long> {

    List<DepartmentAlert> findByAcknowledgedFalseOrderByCreatedAtDesc();

    List<DepartmentAlert> findByResolvedFalseOrderByCreatedAtDesc();

    List<DepartmentAlert> findByDepartmentIgnoreCaseAndAcknowledgedFalseOrderByCreatedAtDesc(String department);

    List<DepartmentAlert> findByDepartmentAndResolvedFalse(String department);

    List<DepartmentAlert> findTop15ByOrderByCreatedAtDesc();

    long countByAcknowledgedFalse();
}
