package com.smartbite.dispatch.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.dispatch.entity.Rider;
import com.smartbite.dispatch.repository.RiderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RiderService {

    private final RiderRepository riderRepository;

    public RiderService(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    public List<Rider> getAllRiders() {
        return riderRepository.findAll();
    }

    public List<Rider> getAvailableRiders() {
        return riderRepository.findByAvailableTrue();
    }

    public Rider getRiderById(Long id) {
        return riderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rider not found with ID: " + id));
    }

    @Transactional
    public Rider saveRider(Rider rider) {
        return riderRepository.save(rider);
    }

    @Transactional
    public Rider createRider(Rider rider) {
        return riderRepository.save(rider);
    }

    @Transactional
    public Rider updateRider(Long id, Rider incoming) {
        Rider rider = getRiderById(id);
        if (incoming.getName() != null && !incoming.getName().isBlank()) {
            rider.setName(incoming.getName());
        }
        if (incoming.getPhone() != null && !incoming.getPhone().isBlank()) {
            rider.setPhone(incoming.getPhone());
        }
        rider.setAvailable(incoming.isAvailable());
        return riderRepository.save(rider);
    }

    @Transactional
    public void deleteRider(Long id) {
        riderRepository.deleteById(id);
    }

    @Transactional
    public Rider toggleAvailability(Long id) {
        Rider rider = getRiderById(id);
        rider.setAvailable(!rider.isAvailable());
        return riderRepository.save(rider);
    }
}
