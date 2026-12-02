package com.smartbite.staff.controller;

import com.smartbite.staff.dto.StaffShiftDto;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.entity.StaffShift;
import com.smartbite.staff.enums.ShiftStatus;
import com.smartbite.staff.enums.StaffRole;
import com.smartbite.staff.service.StaffService;
import com.smartbite.staff.service.StaffShiftService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffShiftController {

    private final StaffService staffService;
    private final StaffShiftService shiftService;

    public StaffShiftController(StaffService staffService, StaffShiftService shiftService) {
        this.staffService = staffService;
        this.shiftService = shiftService;
    }

    @GetMapping
    public String shiftList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        LocalDate viewDate = date != null ? date : LocalDate.now();
        List<StaffShift> shifts = shiftService.getShiftsByDate(viewDate);

        model.addAttribute("shifts", shifts);
        model.addAttribute("viewDate", viewDate);
        model.addAttribute("scheduled", shiftService.countByStatus(viewDate, ShiftStatus.SCHEDULED));
        model.addAttribute("onDuty", shiftService.countByStatus(viewDate, ShiftStatus.ON_DUTY));
        model.addAttribute("onBreak", shiftService.countByStatus(viewDate, ShiftStatus.ON_BREAK));
        model.addAttribute("absent", shiftService.countByStatus(viewDate, ShiftStatus.ABSENT));
        model.addAttribute("allStatuses", ShiftStatus.values());
        model.addAttribute("supervisors", shiftService.getSupervisors());

        // Also supply staffList/roles for backward compatibility if needed
        model.addAttribute("staffList", staffService.getAllActiveStaff());
        model.addAttribute("roles", StaffRole.values());
        model.addAttribute("todayShifts", shifts);

        return "restaurant/staff/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        StaffShiftDto dto = new StaffShiftDto();
        dto.setDate(LocalDate.now());
        dto.setStartTime("08:00");
        dto.setEndTime("16:00");
        dto.setStatus(ShiftStatus.SCHEDULED);

        model.addAttribute("shiftDto", dto);
        model.addAttribute("allStaff", shiftService.getAllActiveStaff());
        model.addAttribute("allStatuses", ShiftStatus.values());
        model.addAttribute("formTitle", "Assign New Shift");
        model.addAttribute("isEdit", false);
        return "restaurant/staff/form";
    }

    @PostMapping("/new")
    public String createShift(
            @Valid @ModelAttribute("shiftDto") StaffShiftDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("allStaff", shiftService.getAllActiveStaff());
            model.addAttribute("allStatuses", ShiftStatus.values());
            model.addAttribute("formTitle", "Assign New Shift");
            model.addAttribute("isEdit", false);
            return "restaurant/staff/form";
        }

        try {
            shiftService.createShift(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Shift assigned successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/staff";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        StaffShift shift = shiftService.getShiftById(id);
        model.addAttribute("shiftDto", shiftService.toDto(shift));
        model.addAttribute("allStaff", shiftService.getAllActiveStaff());
        model.addAttribute("allStatuses", ShiftStatus.values());
        model.addAttribute("formTitle", "Edit Shift Assignment");
        model.addAttribute("isEdit", true);
        model.addAttribute("shiftId", id);
        return "restaurant/staff/form";
    }

    @PostMapping("/{id}/edit")
    public String updateShift(
            @PathVariable Long id,
            @Valid @ModelAttribute("shiftDto") StaffShiftDto dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("allStaff", shiftService.getAllActiveStaff());
            model.addAttribute("allStatuses", ShiftStatus.values());
            model.addAttribute("formTitle", "Edit Shift Assignment");
            model.addAttribute("isEdit", true);
            model.addAttribute("shiftId", id);
            return "restaurant/staff/form";
        }

        try {
            shiftService.updateShift(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Shift updated successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/staff";
    }

    @PostMapping("/{id}/cancel")
    public String cancelShift(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        shiftService.cancelShift(id);
        redirectAttributes.addFlashAttribute("successMessage", "Shift cancelled.");
        return "redirect:/staff";
    }

    @PostMapping("/{id}/delete")
    public String deleteShift(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        shiftService.deleteShift(id);
        redirectAttributes.addFlashAttribute("successMessage", "Shift deleted.");
        return "redirect:/staff";
    }

    // --- Backward compatibility endpoints ---

    @GetMapping("/add")
    public String addStaffForm(Model model) {
        model.addAttribute("staff", new Staff());
        model.addAttribute("roles", StaffRole.values());
        return "restaurant/staff/form";
    }

    @PostMapping("/save")
    public String saveStaff(@ModelAttribute Staff staff, RedirectAttributes redirectAttributes) {
        staffService.saveStaff(staff);
        redirectAttributes.addFlashAttribute("successMessage", "Staff member saved.");
        return "redirect:/staff";
    }

    @GetMapping("/delete/{id}")
    public String deleteStaff(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        staffService.deleteStaff(id);
        redirectAttributes.addFlashAttribute("successMessage", "Staff member deactivated.");
        return "redirect:/staff";
    }

    @PostMapping("/shifts/add")
    public String addShift(@RequestParam("staffId") Long staffId,
                           @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           @RequestParam("startTime") String startTime,
                           @RequestParam("endTime") String endTime,
                           @RequestParam(value = "station", required = false) String station,
                           @RequestParam(value = "notes", required = false) String notes,
                           RedirectAttributes redirectAttributes) {
        shiftService.scheduleShift(staffId, date, startTime, endTime, station, notes);
        redirectAttributes.addFlashAttribute("successMessage", "Shift scheduled successfully.");
        return "redirect:/staff";
    }

    @GetMapping("/shifts/status/{id}")
    public String updateShiftStatus(@PathVariable Long id,
                                    @RequestParam("status") ShiftStatus status,
                                    RedirectAttributes redirectAttributes) {
        shiftService.updateShiftStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Shift status updated to " + status);
        return "redirect:/staff";
    }

    @GetMapping("/shifts/delete/{id}")
    public String deleteShiftLegacy(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        shiftService.deleteShift(id);
        redirectAttributes.addFlashAttribute("successMessage", "Shift cancelled.");
        return "redirect:/staff";
    }
}
