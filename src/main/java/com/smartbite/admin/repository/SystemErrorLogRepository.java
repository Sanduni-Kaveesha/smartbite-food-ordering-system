package com.smartbite.admin.repository;

import com.smartbite.admin.entity.SystemErrorLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemErrorLogRepository extends JpaRepository<SystemErrorLog, Long> {
    List<SystemErrorLog> findTop50ByOrderByTimestampDesc();
}
