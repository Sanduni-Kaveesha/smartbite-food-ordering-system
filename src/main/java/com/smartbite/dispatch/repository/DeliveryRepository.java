package com.smartbite.dispatch.repository;

import com.smartbite.dispatch.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    @Query("SELECT d FROM Delivery d WHERE d.order.id = :orderId")
    Optional<Delivery> findByOrderId(@Param("orderId") Long orderId);

    List<Delivery> findByStatus(String status);

    @Query("SELECT d FROM Delivery d WHERE d.rider.id = :riderId")
    List<Delivery> findByRiderId(@Param("riderId") Long riderId);

    @Query("SELECT d FROM Delivery d WHERE d.rider.id = :riderId AND d.status <> :status")
    List<Delivery> findByRiderIdAndStatusNot(@Param("riderId") Long riderId, @Param("status") String status);
}
