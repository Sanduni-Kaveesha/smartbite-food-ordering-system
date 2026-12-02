package com.smartbite.staff.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.staff.dto.StaffShiftDto;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.entity.StaffShift;
import com.smartbite.staff.enums.ShiftStatus;
import com.smartbite.staff.repository.StaffShiftRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StaffShiftService {

    private final StaffShiftRepository shiftRepository;
    private final StaffService staffService;

    public StaffShiftService(StaffShiftRepository shiftRepository, StaffService staffService) {
        this.shiftRepository = shiftRepository;
        this.staffService = staffService;
    }

    public List<StaffShift> getAllShifts() {
        return shiftRepository.findAll();
    }

    public List<StaffShift> getShiftsForDate(LocalDate date) {
        return shiftRepository.findByDate(date != null ? date : LocalDate.now());
    }

    public List<StaffShift> getShiftsByDate(LocalDate date) {
        return shiftRepository.findByDate(date != null ? date : LocalDate.now());
    }

    public List<StaffShift> getShiftsForStaff(Long staffId) {
        return shiftRepository.findByStaffId(staffId);
    }

    public StaffShift getShiftById(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with ID: " + id));
    }

    public List<Staff> getAllActiveStaff() {
        return staffService.getAllActiveStaff();
    }

    public List<Staff> getSupervisors() {
        return staffService.getAllActiveStaff().stream()
                .filter(s -> s.getRole() != null && s.getRole().isSupervisor())
                .toList();
    }

    public long countByStatus(LocalDate date, ShiftStatus status) {
        return shiftRepository.countByDateAndStatus(date != null ? date : LocalDate.now(), status);
    }

    @Transactional
    public StaffShift createShift(StaffShiftDto dto) {
        if (dto.getStartTime() != null && dto.getEndTime() != null) {
            if (dto.getStartTime().compareTo(dto.getEndTime()) >= 0) {
                throw new IllegalArgumentException("End time must be later than start time");
            }
        }

        Staff staff = staffService.getStaffById(dto.getStaffId());
        StaffShift shift = new StaffShift(
                staff,
                dto.getDate() != null ? dto.getDate() : LocalDate.now(),
                dto.getStartTime(),
                dto.getEndTime(),
                dto.getAssignedStation(),
                dto.getStatus() != null ? dto.getStatus() : ShiftStatus.SCHEDULED,
                dto.getNotes()
        );
        return shiftRepository.save(shift);
    }

    @Transactional
    public StaffShift updateShift(Long id, StaffShiftDto dto) {
        if (dto.getStartTime() != null && dto.getEndTime() != null) {
            if (dto.getStartTime().compareTo(dto.getEndTime()) >= 0) {
                throw new IllegalArgumentException("End time must be later than start time");
            }
        }

        StaffShift shift = getShiftById(id);
        Staff staff = staffService.getStaffById(dto.getStaffId());
        shift.setStaff(staff);
        if (dto.getDate() != null) shift.setDate(dto.getDate());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setAssignedStation(dto.getAssignedStation());
        if (dto.getStatus() != null) shift.setStatus(dto.getStatus());
        shift.setNotes(dto.getNotes());
        return shiftRepository.save(shift);
    }

    @Transactional
    public StaffShift scheduleShift(Long staffId, LocalDate date, String startTime, String endTime, String station, String notes) {
        Staff staff = staffService.getStaffById(staffId);
        StaffShift shift = new StaffShift(staff, date, startTime, endTime, station, ShiftStatus.ON_DUTY, notes);
        return shiftRepository.save(shift);
    }

    @Transactional
    public StaffShift updateShiftStatus(Long shiftId, ShiftStatus status) {
        StaffShift shift = getShiftById(shiftId);
        shift.setStatus(status);
        return shiftRepository.save(shift);
    }

    @Transactional
    public void cancelShift(Long id) {
        StaffShift shift = getShiftById(id);
        shift.setStatus(ShiftStatus.CANCELLED);
        shiftRepository.save(shift);
    }

    @Transactional
    public void deleteShift(Long shiftId) {
        shiftRepository.deleteById(shiftId);
    }

    public StaffShiftDto toDto(StaffShift shift) {
        StaffShiftDto dto = new StaffShiftDto();
        dto.setId(shift.getId());
        dto.setStaffId(shift.getStaff() != null ? shift.getStaff().getId() : null);
        dto.setDate(shift.getDate());
        dto.setStartTime(shift.getStartTime());
        dto.setEndTime(shift.getEndTime());
        dto.setAssignedStation(shift.getAssignedStation());
        dto.setStatus(shift.getStatus());
        dto.setNotes(shift.getNotes());
        return dto;
    }
}
