package com.smartbite.restaurant.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.restaurant.entity.OperatingHours;
import com.smartbite.restaurant.entity.SpecialOperatingHours;
import com.smartbite.restaurant.repository.OperatingHoursRepository;
import com.smartbite.restaurant.repository.SpecialOperatingHoursRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class OperatingHoursService {

    private final OperatingHoursRepository hoursRepository;
    private final SpecialOperatingHoursRepository specialHoursRepository;

    public OperatingHoursService(OperatingHoursRepository hoursRepository,
                                 SpecialOperatingHoursRepository specialHoursRepository) {
        this.hoursRepository = hoursRepository;
        this.specialHoursRepository = specialHoursRepository;
    }

    public List<OperatingHours> getWeeklySchedule() {
        return hoursRepository.findAll();
    }

    public List<SpecialOperatingHours> getSpecialHours() {
        return specialHoursRepository.findAll();
    }

    @Transactional
    public OperatingHours updateDayHours(Integer dayOfWeek, String openTime, String closeTime, boolean closed) {
        OperatingHours hours = hoursRepository.findByDayOfWeek(dayOfWeek)
                .orElse(new OperatingHours(dayOfWeek, openTime, closeTime, closed));
        hours.setOpenTime(openTime);
        hours.setCloseTime(closeTime);
        hours.setClosed(closed);
        return hoursRepository.save(hours);
    }

    @Transactional
    public SpecialOperatingHours setSpecialDate(LocalDate date, String openTime, String closeTime, boolean closed, String reason) {
        SpecialOperatingHours special = specialHoursRepository.findBySpecialDate(date)
                .orElse(new SpecialOperatingHours());
        special.setSpecialDate(date);
        special.setOpenTime(openTime);
        special.setCloseTime(closeTime);
        special.setClosed(closed);
        special.setReason(reason);
        return specialHoursRepository.save(special);
    }

    @Transactional
    public void deleteSpecialDate(Long id) {
        specialHoursRepository.deleteById(id);
    }
}
