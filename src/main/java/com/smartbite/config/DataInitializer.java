package com.smartbite.config;

import com.smartbite.auth.entity.Role;
import com.smartbite.auth.entity.User;
import com.smartbite.auth.repository.RoleRepository;
import com.smartbite.auth.repository.UserRepository;
import com.smartbite.customer.entity.Customer;
import com.smartbite.customer.repository.CustomerRepository;
import com.smartbite.dispatch.entity.Rider;
import com.smartbite.dispatch.repository.RiderRepository;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.entity.StaffShift;
import com.smartbite.staff.enums.ShiftStatus;
import com.smartbite.staff.enums.StaffRole;
import com.smartbite.staff.repository.StaffRepository;
import com.smartbite.staff.repository.StaffShiftRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final StaffRepository staffRepository;
    private final RiderRepository riderRepository;
    private final StaffShiftRepository shiftRepository;
    private final com.smartbite.admin.repository.SystemSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(UserRepository userRepository,
                           RoleRepository roleRepository,
                           CustomerRepository customerRepository,
                           StaffRepository staffRepository,
                           RiderRepository riderRepository,
                           StaffShiftRepository shiftRepository,
                           com.smartbite.admin.repository.SystemSettingRepository settingRepository,
                           PasswordEncoder passwordEncoder,
                           JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.staffRepository = staffRepository;
        this.riderRepository = riderRepository;
        this.shiftRepository = shiftRepository;
        this.settingRepository = settingRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Verifying SmartBite baseline roles, permissions, and demo users...");

        // Ensure roles exist
        Role adminRole = getOrCreateRole("SYSTEM_ADMIN", "Full system administrator access");
        Role managerRole = getOrCreateRole("ROLE_RESTAURANT_MANAGER", "Restaurant Operations Manager");
        Role kitchenRole = getOrCreateRole("ROLE_KITCHEN_SUPERVISOR", "Kitchen Supervisor");
        Role inventoryRole = getOrCreateRole("ROLE_INVENTORY_MANAGER", "Inventory Manager");
        Role dispatchRole = getOrCreateRole("ROLE_DELIVERY_COORDINATOR", "Delivery Coordinator");
        Role riderRole = getOrCreateRole("ROLE_RIDER", "Delivery Fleet Rider");
        Role customerRole = getOrCreateRole("ROLE_CUSTOMER", "Registered Customer");

        // Seed / migrate System Administrator account
        User adminUser = userRepository.findByUsername("sithupa_admin")
                .or(() -> userRepository.findByUsername("admin"))
                .or(() -> userRepository.findByEmail("admin@smartbite.com"))
                .or(() -> userRepository.findByEmail("admin@smartbite.lk"))
                .orElse(null);

        if (adminUser != null) {
            adminUser.setUsername("sithupa_admin");
            adminUser.setEmail("admin@smartbite.com");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setIsActive(true);
            adminUser.getRoles().clear();
            adminUser.getRoles().add(adminRole);
            userRepository.save(adminUser);
            log.info("Reset system admin user sithupa_admin password to admin123 with role SYSTEM_ADMIN only");
        } else {
            seedUser("sithupa_admin", "admin@smartbite.com", "admin123", adminRole, null);
        }

        Staff managerStaff = seedStaff("Roshan Silva", StaffRole.MANAGER, "manager@smartbite.lk", "+94771234560");
        seedUser("manager", "manager@smartbite.lk", "manager123", managerRole, managerStaff);

        Staff kitchenStaff = seedStaff("Prasad Gunasekara", StaffRole.KITCHEN_SUPERVISOR, "prasad@smartbite.lk", "+94771122334");
        seedUser("kitchen", "kitchen@smartbite.lk", "kitchen123", kitchenRole, kitchenStaff);

        Staff inventoryStaff = seedStaff("Chamara Weerasinghe", StaffRole.INVENTORY_MANAGER, "chamara@smartbite.lk", "+94773344556");
        seedUser("inventory", "inventory@smartbite.lk", "inventory123", inventoryRole, inventoryStaff);

        Staff dispatchStaff = seedStaff("Nilufar Rasheed", StaffRole.DELIVERY_COORDINATOR, "nilufar@smartbite.lk", "+94772233445");
        seedUser("dispatch", "dispatch@smartbite.lk", "dispatch123", dispatchRole, dispatchStaff);

        Staff riderStaff = seedStaff("Thilina Gamage", StaffRole.DELIVERY_STAFF, "rider1@smartbite.lk", "+94771234564");
        seedUser("rider1", "rider1@smartbite.lk", "rider123", riderRole, riderStaff);
        seedRider(riderStaff, "Thilina Gamage", "+94771234564", true);
        seedRider(null, "Nimal", "0779876543", true);
        seedRider(null, "Kamal", "0771234567", false);

        // Core 10 staff members from dashboard
        seedStaff("Ravi Jayasinghe", StaffRole.KITCHEN_STAFF, "ravi@smartbite.lk", "+94714567890");
        seedStaff("Nimal Bandara", StaffRole.KITCHEN_STAFF, "nimal@smartbite.lk", "+94715678901");
        seedStaff("Suresh Kumar", StaffRole.KITCHEN_STAFF, "suresh@smartbite.lk", "+94716789012");
        seedStaff("Thilina Perera", StaffRole.DELIVERY_STAFF, "thilina@smartbite.lk", "+94719012345");
        seedStaff("Chaminda Dias", StaffRole.DELIVERY_STAFF, "chaminda@smartbite.lk", "+94710123456");
        seedStaff("Kasun Silva", StaffRole.CASHIER, "kasun@smartbite.lk", "+94712345678");
        seedStaff("Amali Fernando", StaffRole.CASHIER, "amali@smartbite.lk", "+94713456789");
        seedStaff("Priya Wickrama", StaffRole.WAITER, "priya@smartbite.lk", "+94717890123");
        seedStaff("Dilshan Rajapaksa", StaffRole.WAITER, "dilshan@smartbite.lk", "+94718901234");
        seedStaff("Sachini Mendis", StaffRole.WAITER, "sachini@smartbite.lk", "+94711234568");

        seedCustomerUser("customer", "customer@smartbite.lk", "customer123", customerRole);

        // Ensure RESTAURANT_STATUS setting exists
        if (settingRepository.findBySettingKey("RESTAURANT_STATUS").isEmpty()) {
            settingRepository.save(new com.smartbite.admin.entity.SystemSetting("RESTAURANT_STATUS", "OPEN", "Current restaurant status"));
        }

        // Live operations data alignment: ensure today's shifts, orders, and customizations exist
        seedShiftsIfMissing();
        refreshOrderTimestampsToToday();
        seedCustomizationsIfMissing();

        log.info("SmartBite data initialization completed successfully.");
    }

    private void seedCustomizationsIfMissing() {
        try {
            jdbcTemplate.execute("""
                IF NOT EXISTS (SELECT 1 FROM dbo.customization_options WHERE menu_item_id = 2)
                BEGIN
                    INSERT INTO dbo.customization_options (menu_item_id, name, customization_group, selection_mode, additional_price, active) VALUES
                    (2, 'Single Crispy Patty', 'SIZE', 'SINGLE', 0.00, 1),
                    (2, 'Double Crispy Patty', 'SIZE', 'SINGLE', 280.00, 1),
                    (2, 'Extra Cheddar Cheese', 'TOPPING', 'MULTIPLE', 120.00, 1),
                    (2, 'Spicy Mayo Dip', 'SAUCE', 'MULTIPLE', 60.00, 1),
                    (2, 'Crispy Bacon Strips', 'TOPPING', 'MULTIPLE', 200.00, 1);
                END

                IF NOT EXISTS (SELECT 1 FROM dbo.customization_options WHERE menu_item_id = 3)
                BEGIN
                    INSERT INTO dbo.customization_options (menu_item_id, name, customization_group, selection_mode, additional_price, active) VALUES
                    (3, 'Regular (9-inch)', 'SIZE', 'SINGLE', 0.00, 1),
                    (3, 'Large (12-inch)', 'SIZE', 'SINGLE', 450.00, 1),
                    (3, 'Classic Thin Crust', 'CRUST', 'SINGLE', 0.00, 1),
                    (3, 'Cheesy Stuffed Crust', 'CRUST', 'SINGLE', 250.00, 1),
                    (3, 'Extra Mozzarella', 'TOPPING', 'MULTIPLE', 200.00, 1),
                    (3, 'Black Olives & Basil', 'TOPPING', 'MULTIPLE', 120.00, 1);
                END

                IF NOT EXISTS (SELECT 1 FROM dbo.customization_options WHERE menu_item_id = 4)
                BEGIN
                    INSERT INTO dbo.customization_options (menu_item_id, name, customization_group, selection_mode, additional_price, active) VALUES
                    (4, 'Regular (9-inch)', 'SIZE', 'SINGLE', 0.00, 1),
                    (4, 'Large (12-inch)', 'SIZE', 'SINGLE', 500.00, 1),
                    (4, 'Classic Thin Crust', 'CRUST', 'SINGLE', 0.00, 1),
                    (4, 'Cheesy Stuffed Crust', 'CRUST', 'SINGLE', 280.00, 1),
                    (4, 'Extra BBQ Chicken', 'TOPPING', 'MULTIPLE', 250.00, 1),
                    (4, 'Extra Cheese Melt', 'TOPPING', 'MULTIPLE', 200.00, 1),
                    (4, 'Spicy Jalapeños', 'TOPPING', 'MULTIPLE', 100.00, 1);
                END

                IF NOT EXISTS (SELECT 1 FROM dbo.customization_options WHERE menu_item_id = 5)
                BEGIN
                    INSERT INTO dbo.customization_options (menu_item_id, name, customization_group, selection_mode, additional_price, active) VALUES
                    (5, 'Regular Portion', 'SIZE', 'SINGLE', 0.00, 1),
                    (5, 'Large Portion', 'SIZE', 'SINGLE', 250.00, 1),
                    (5, 'Extra Melted Cheese', 'CHEESE', 'MULTIPLE', 180.00, 1),
                    (5, 'Extra Roast Chicken', 'PROTEIN', 'MULTIPLE', 200.00, 1),
                    (5, 'Spicy Kochchi Gravy', 'SPICE_LEVEL', 'MULTIPLE', 80.00, 1);
                END
            """);
        } catch (Exception e) {
            log.warn("Customization seed skipped: {}", e.getMessage());
        }
    }

    private void seedShiftsIfMissing() {
        try {
            LocalDate today = LocalDate.now();
            if (shiftRepository.findByDate(today).isEmpty()) {
                String[][] shiftDefs = {
                        {"ravi@smartbite.lk", "Cooking", "ON_BREAK"},
                        {"nimal@smartbite.lk", "Packing", "ON_DUTY"},
                        {"suresh@smartbite.lk", "Dining Area", "ON_DUTY"},
                        {"thilina@smartbite.lk", "Food Preparation", "ON_DUTY"},
                        {"chaminda@smartbite.lk", "Cooking", "ON_DUTY"},
                        {"kasun@smartbite.lk", "Cash Counter", "ON_DUTY"},
                        {"amali@smartbite.lk", "Food Preparation", "ON_DUTY"},
                        {"priya@smartbite.lk", "Delivery", "ON_DUTY"},
                        {"dilshan@smartbite.lk", "Cash Counter", "ABSENT"},
                        {"sachini@smartbite.lk", "Packing", "ON_DUTY"}
                };

                for (String[] def : shiftDefs) {
                    staffRepository.findByEmail(def[0]).ifPresent(s -> {
                        StaffShift shift = new StaffShift(
                                s,
                                today,
                                "08:00",
                                "16:00",
                                def[1],
                                ShiftStatus.valueOf(def[2]),
                                "Morning shift"
                        );
                        shiftRepository.save(shift);
                    });
                }
                log.info("Seeded today's staff shifts matching dashboard.");
            }
        } catch (Exception ex) {
            log.warn("Could not seed today's shifts: {}", ex.getMessage());
        }
    }

    private void refreshOrderTimestampsToToday() {
        try {
            Integer todaysCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM dbo.orders WHERE created_at >= CAST(GETDATE() AS DATE)",
                    Integer.class
            );

            if (todaysCount == null || todaysCount == 0) {
                log.info("Refreshing demo orders to current date for live operations dashboard...");
                jdbcTemplate.update("UPDATE dbo.orders SET created_at = DATEADD(minute, -35, SYSDATETIME()), updated_at = DATEADD(minute, -35, SYSDATETIME()), estimated_completion_time = DATEADD(minute, -15, SYSDATETIME()) WHERE order_number = '#1035'");
                jdbcTemplate.update("UPDATE dbo.orders SET created_at = DATEADD(minute, -40, SYSDATETIME()), updated_at = DATEADD(minute, -40, SYSDATETIME()), estimated_completion_time = DATEADD(minute, -10, SYSDATETIME()) WHERE order_number = '#1030'");
                jdbcTemplate.update("UPDATE dbo.orders SET created_at = DATEADD(minute, -45, SYSDATETIME()), updated_at = DATEADD(minute, -45, SYSDATETIME()), estimated_completion_time = DATEADD(minute, -8, SYSDATETIME()) WHERE order_number = '#1032'");
                jdbcTemplate.update("UPDATE dbo.orders SET created_at = DATEADD(minute, -25, SYSDATETIME()), updated_at = DATEADD(minute, -25, SYSDATETIME()) WHERE order_number = '#1034'");
                jdbcTemplate.update("UPDATE dbo.orders SET created_at = DATEADD(minute, -20, SYSDATETIME()), updated_at = DATEADD(minute, -20, SYSDATETIME()) WHERE order_number = '#1033'");
                jdbcTemplate.update("UPDATE dbo.orders SET created_at = DATEADD(minute, -8, SYSDATETIME()), updated_at = DATEADD(minute, -8, SYSDATETIME()) WHERE order_number = '#1031'");

                // Shift completed orders so revenue and completed count reflect today
                jdbcTemplate.update(
                        "UPDATE dbo.orders SET created_at = DATEADD(minute, - (1030 - CAST(REPLACE(order_number, '#', '') AS INT)) * 14 - 45, SYSDATETIME()), " +
                        "                      updated_at = DATEADD(minute, - (1030 - CAST(REPLACE(order_number, '#', '') AS INT)) * 14 - 40, SYSDATETIME()) " +
                        "WHERE order_status = 'COMPLETED' AND ISNUMERIC(REPLACE(order_number, '#', '')) = 1 AND CAST(REPLACE(order_number, '#', '') AS INT) BETWEEN 1001 AND 1029"
                );
                log.info("Successfully refreshed demo orders to today.");
            }
        } catch (Exception ex) {
            log.warn("Could not refresh demo order timestamps: {}", ex.getMessage());
        }
    }

    private Role getOrCreateRole(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name, description)));
    }

    private Staff seedStaff(String fullName, StaffRole role, String email, String phone) {
        return staffRepository.findByEmail(email).map(s -> {
            s.setFullName(fullName);
            s.setRole(role);
            s.setPhone(phone);
            s.setActive(true);
            return staffRepository.save(s);
        }).orElseGet(() -> {
            Staff s = new Staff(fullName, role, email, phone);
            s.setActive(true);
            return staffRepository.save(s);
        });
    }

    private void seedUser(String username, String email, String password, Role role, Staff staff) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User u = new User(username, email, passwordEncoder.encode(password));
            u.getRoles().add(role);
            u.setIsActive(true);
            userRepository.save(u);
            log.info("Created user: {} with role: {}", username, role.getName());
        }
    }

    private void seedRider(Staff staff, String fullName, String phone, boolean available) {
        Rider existing = riderRepository.findByPhone(phone).orElse(null);
        if (existing == null) {
            Rider rider = new Rider(fullName, phone, available);
            rider.setStaff(staff);
            riderRepository.save(rider);
        } else {
            if (existing.getStaff() == null && staff != null) {
                existing.setStaff(staff);
            }
            existing.setAvailable(available);
            riderRepository.save(existing);
        }
    }

    private void seedCustomerUser(String username, String email, String password, Role role) {
        User user = userRepository.findByUsername(username).orElse(null);
        String encoded = passwordEncoder.encode(password);
        if (user == null) {
            user = new User(username, email, encoded);
            user.getRoles().add(role);
            user = userRepository.save(user);
        }

        Customer customer = customerRepository.findByUserId(user.getId())
                .or(() -> customerRepository.findByEmail(email))
                .orElse(null);
        if (customer == null) {
            customer = new Customer("John Doe", email, encoded, "+94770000000", "No. 45, Galle Road, Colombo 03");
            customer.setUser(user);
            customer.setLatitude(6.9271);
            customer.setLongitude(79.8612);
            customerRepository.save(customer);
            log.info("Created demo customer: {}", email);
        }
    }
}
