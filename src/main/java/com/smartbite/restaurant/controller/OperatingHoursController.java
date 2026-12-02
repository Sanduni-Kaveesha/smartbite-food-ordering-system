package com.smartbite.restaurant.controller;

import com.smartbite.restaurant.service.OperatingHoursService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/hours")
public class OperatingHoursController {

    private final OperatingHoursService hoursService;

    public OperatingHoursController(OperatingHoursService hoursService) {
        this.hoursService = hoursService;
    }

    @GetMapping
    public String viewHours(Model model) {
        model.addAttribute("weeklyHours", hoursService.getWeeklySchedule());
        model.addAttribute("specialHours", hoursService.getSpecialHours());
        return "restaurant/hours/index";
    }

    @PostMapping("/update-day")
    public String updateDayHours(@RequestParam("dayOfWeek") Integer dayOfWeek,
                                 @RequestParam(value = "openTime", required = false) String openTime,
                                 @RequestParam(value = "closeTime", required = false) String closeTime,
                                 @RequestParam(value = "closed", defaultValue = "false") boolean closed,
                                 RedirectAttributes redirectAttributes) {
        hoursService.updateDayHours(dayOfWeek, openTime, closeTime, closed);
        redirectAttributes.addFlashAttribute("successMessage", "Weekly hours updated.");
        return "redirect:/hours";
    }

    @PostMapping("/special/add")
    public String addSpecialDate(@RequestParam("specialDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(value = "openTime", required = false) String openTime,
                                 @RequestParam(value = "closeTime", required = false) String closeTime,
                                 @RequestParam(value = "closed", defaultValue = "false") boolean closed,
                                 @RequestParam(value = "reason", required = false) String reason,
                                 RedirectAttributes redirectAttributes) {
        hoursService.setSpecialDate(date, openTime, closeTime, closed, reason);
        redirectAttributes.addFlashAttribute("successMessage", "Special holiday hours added.");
        return "redirect:/hours";
    }

    @GetMapping("/special/delete/{id}")
    public String deleteSpecialDate(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        hoursService.deleteSpecialDate(id);
        redirectAttributes.addFlashAttribute("successMessage", "Special hours entry removed.");
        return "redirect:/hours";
    }
}
