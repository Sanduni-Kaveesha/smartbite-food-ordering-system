package com.smartbite.dispatch.service;

import com.smartbite.common.exception.BusinessRuleException;
import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.dispatch.entity.Delivery;
import com.smartbite.dispatch.entity.Rider;
import com.smartbite.dispatch.observer.DeliveryStatusSubject;
import com.smartbite.dispatch.repository.DeliveryRepository;
import com.smartbite.dispatch.repository.RiderRepository;
import com.smartbite.order.entity.Order;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final RiderRepository riderRepository;
    private final OrderRepository orderRepository;
    private final DeliveryStatusSubject statusSubject;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           RiderRepository riderRepository,
                           OrderRepository orderRepository,
                           DeliveryStatusSubject statusSubject) {
        this.deliveryRepository = deliveryRepository;
        this.riderRepository = riderRepository;
        this.orderRepository = orderRepository;
        this.statusSubject = statusSubject;
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public List<Delivery> getDeliveriesByStatus(String status) {
        return deliveryRepository.findByStatus(status);
    }

    public List<Delivery> getDeliveriesForRider(Long riderId) {
        return deliveryRepository.findByRiderId(riderId);
    }

    public List<Delivery> getActiveDeliveriesForRider(Long riderId) {
        return deliveryRepository.findByRiderIdAndStatusNot(riderId, "DELIVERED");
    }

    public Delivery getDeliveryById(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found with ID: " + id));
    }

    @Transactional
    public Delivery createDeliveryForOrder(Order order) {
        Optional<Delivery> existing = deliveryRepository.findByOrderId(order.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setOrderId(order.getId());
        delivery.setStatus("PENDING");
        delivery.setDeliveryAddress(order.getDeliveryAddress());
        delivery = deliveryRepository.save(delivery);

        statusSubject.setDeliveryStatus(delivery);
        return delivery;
    }

    @Transactional
    public Delivery createDelivery(Delivery delivery) {
        if (delivery.getOrderId() != null && delivery.getOrder() == null) {
            orderRepository.findById(delivery.getOrderId()).ifPresent(delivery::setOrder);
        }
        if (delivery.getRiderId() != null && delivery.getRider() == null) {
            riderRepository.findById(delivery.getRiderId()).ifPresent(delivery::setRider);
        }
        Delivery saved = deliveryRepository.save(delivery);
        statusSubject.setDeliveryStatus(saved);
        return saved;
    }

    @Transactional
    public Delivery assignRider(Long deliveryId, Long riderId) {
        Delivery delivery = getDeliveryById(deliveryId);
        Rider rider = riderRepository.findById(riderId)
                .orElseThrow(() -> new ResourceNotFoundException("Rider not found with ID: " + riderId));

        delivery.setRider(rider);
        delivery.setRiderId(rider.getId());
        delivery.setStatus("ASSIGNED");
        delivery = deliveryRepository.save(delivery);

        // Update corresponding canonical Order if present
        Order order = delivery.getOrder();
        if (order != null) {
            order.setOrderStatus(OrderStatus.ASSIGNED_FOR_DELIVERY);
            order.addStatusHistory(OrderStatus.ASSIGNED_FOR_DELIVERY, "Dispatch Coordinator");
            orderRepository.save(order);
        }

        // Trigger Observer event
        statusSubject.setDeliveryStatus(delivery);
        return delivery;
    }

    @Transactional
    public Delivery updateStatus(Long deliveryId, String newStatus) {
        Delivery delivery = getDeliveryById(deliveryId);
        String normalized = newStatus.trim().toUpperCase().replace(" ", "_");
        delivery.setStatus(normalized);
        if ("DELIVERED".equalsIgnoreCase(normalized)) {
            delivery.setCompletedAt(LocalDateTime.now());
        }
        delivery = deliveryRepository.save(delivery);

        // Sync with canonical Order lifecycle
        Order order = delivery.getOrder();
        if (order != null) {
            if ("PICKED_UP".equalsIgnoreCase(normalized)) {
                order.setOrderStatus(OrderStatus.OUT_FOR_DELIVERY);
                order.addStatusHistory(OrderStatus.OUT_FOR_DELIVERY, "Rider");
            } else if ("DELIVERED".equalsIgnoreCase(normalized)) {
                order.setOrderStatus(OrderStatus.DELIVERED);
                order.addStatusHistory(OrderStatus.DELIVERED, "Rider");
                if (delivery.getRider() != null) {
                    delivery.getRider().setAvailable(true);
                    riderRepository.save(delivery.getRider());
                }
            }
            orderRepository.save(order);
        }

        // Trigger Observer event
        statusSubject.setDeliveryStatus(delivery);
        return delivery;
    }

    @Transactional
    public Delivery updateDelivery(Long id, Delivery incoming) {
        Delivery delivery = getDeliveryById(id);
        if (incoming.getRiderId() != null) {
            Rider rider = riderRepository.findById(incoming.getRiderId()).orElse(null);
            if (rider != null) {
                delivery.setRider(rider);
                delivery.setRiderId(rider.getId());
                if ("PENDING".equalsIgnoreCase(delivery.getStatus())) {
                    delivery.setStatus("ASSIGNED");
                }
            }
        }
        if (incoming.getStatus() != null && !incoming.getStatus().isBlank()) {
            return updateStatus(id, incoming.getStatus());
        }
        if (incoming.getDeliveryAddress() != null && !incoming.getDeliveryAddress().isBlank()) {
            delivery.setDeliveryAddress(incoming.getDeliveryAddress());
        }
        Delivery saved = deliveryRepository.save(delivery);
        statusSubject.setDeliveryStatus(saved);
        return saved;
    }

    @Transactional
    public void deleteDelivery(Long id) {
        deliveryRepository.deleteById(id);
    }
}
