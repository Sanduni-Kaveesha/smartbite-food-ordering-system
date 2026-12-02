package com.smartbite.dispatch.repository;

import com.smartbite.dispatch.entity.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiderRepository extends JpaRepository<Rider, Long> {
    List<Rider> findByAvailableTrue();
    Optional<Rider> findByPhone(String phone);
}
