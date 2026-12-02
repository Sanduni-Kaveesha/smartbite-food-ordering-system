package com.smartbite.staff.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.enums.StaffRole;
import com.smartbite.staff.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StaffService {

    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public List<Staff> getAllActiveStaff() {
        return staffRepository.findByActiveTrue();
    }

    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    public List<Staff> getStaffByRole(StaffRole role) {
        return staffRepository.findByRole(role);
    }

    public Staff getStaffById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + id));
    }

    @Transactional
    public Staff saveStaff(Staff staff) {
        return staffRepository.save(staff);
    }

    @Transactional
    public void deleteStaff(Long id) {
        staffRepository.findById(id).ifPresent(s -> {
            s.setActive(false);
            staffRepository.save(s);
        });
    }
}
