package com.smartbite.admin.controller;

import com.smartbite.admin.repository.SystemErrorLogRepository;
import com.smartbite.admin.service.AdminRoleService;
import com.smartbite.admin.service.AdminSettingsService;
import com.smartbite.admin.service.AdminUserService;
import com.smartbite.order.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminViewController {

    private final AdminUserService userService;
    private final AdminRoleService roleService;
    private final AdminSettingsService settingsService;
    private final SystemErrorLogRepository errorLogRepository;
    private final OrderService orderService;

    public AdminViewController(AdminUserService userService,
                               AdminRoleService roleService,
                               AdminSettingsService settingsService,
                               SystemErrorLogRepository errorLogRepository,
                               OrderService orderService) {
        this.userService = userService;
        this.roleService = roleService;
        this.settingsService = settingsService;
        this.errorLogRepository = errorLogRepository;
        this.orderService = orderService;
    }

    @GetMapping({"/admin", "/admin/", "/admin/dashboard", "/admin/index.html", "/index.html"})
    public String adminDashboard(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", roleService.getAllRoles());
        model.addAttribute("settings", settingsService.getAllSettings());
        model.addAttribute("logs", errorLogRepository.findTop50ByOrderByTimestampDesc());
        model.addAttribute("totalOrdersCount", orderService.getAllOrders().size());
        return "admin/index";
    }

    @GetMapping({"/admin/users", "/admin/users.html", "/users.html"})
    public String usersPage(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @GetMapping({"/admin/roles", "/admin/roles.html", "/roles.html"})
    public String rolesPage(Model model) {
        model.addAttribute("roles", roleService.getAllRoles());
        model.addAttribute("permissions", roleService.getAllPermissions());
        return "admin/roles";
    }

    @GetMapping({"/admin/settings", "/admin/settings.html", "/settings.html"})
    public String settingsPage(Model model) {
        model.addAttribute("settings", settingsService.getAllSettings());
        return "admin/settings";
    }

    @GetMapping({"/admin/reports", "/admin/reports.html", "/reports.html"})
    public String reportsPage(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/reports";
    }
}
