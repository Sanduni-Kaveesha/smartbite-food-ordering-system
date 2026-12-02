package com.smartbite.kitchen.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.kitchen.dto.*;
import com.smartbite.kitchen.entity.KitchenTask;
import com.smartbite.kitchen.repository.KitchenTaskRepository;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderStaffAssignment;
import com.smartbite.order.repository.OrderRepository;
import com.smartbite.order.repository.OrderStaffAssignmentRepository;
import com.smartbite.staff.entity.Staff;
import com.smartbite.staff.enums.StaffRole;
import com.smartbite.staff.repository.StaffRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class KitchenStaffService {

    private static final Logger log = LoggerFactory.getLogger(KitchenStaffService.class);
    private static final AtomicLong TASK_COUNTER = new AtomicLong(100);

    private final StaffRepository staffRepository;
    private final KitchenTaskRepository kitchenTaskRepository;
    private final OrderRepository orderRepository;
    private final OrderStaffAssignmentRepository orderStaffAssignmentRepository;

    public KitchenStaffService(StaffRepository staffRepository,
                               KitchenTaskRepository kitchenTaskRepository,
                               OrderRepository orderRepository,
                               OrderStaffAssignmentRepository orderStaffAssignmentRepository) {
        this.staffRepository = staffRepository;
        this.kitchenTaskRepository = kitchenTaskRepository;
        this.orderRepository = orderRepository;
        this.orderStaffAssignmentRepository = orderStaffAssignmentRepository;
    }

    /**
     * Ensures five standard kitchen line chefs exist and returns them with live workloads.
     */
    @Transactional
    public List<KitchenStaffMemberDto> getKitchenStaffMembers() {
        ensureFiveKitchenStaffExist();

        List<Staff> kitchenStaff = staffRepository.findByRole(StaffRole.KITCHEN_STAFF);

        List<KitchenStaffMemberDto> dtoList = new ArrayList<>();
        List<String> activeStatuses = List.of("ASSIGNED", "IN_PREPARATION");

        for (Staff s : kitchenStaff) {
            long activeCount = kitchenTaskRepository.countByStaffIdAndStatusIn(s.getId(), activeStatuses);
            dtoList.add(KitchenStaffMemberDto.from(s, activeCount));
        }

        return dtoList;
    }

    /**
     * READ: Monitor orders and staff assignments with optional filtering by status and food category.
     */
    @Transactional(readOnly = true)
    public List<KitchenTaskResponse> getAllTasks(String status, String category, Long staffId) {
        List<KitchenTask> tasks = kitchenTaskRepository.findAllByOrderByCreatedAtDesc();

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
            tasks = tasks.stream()
                    .filter(t -> t.getStatus().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL")) {
            tasks = tasks.stream()
                    .filter(t -> t.getFoodCategory().equalsIgnoreCase(category))
                    .collect(Collectors.toList());
        }

        if (staffId != null && staffId > 0) {
            tasks = tasks.stream()
                    .filter(t -> t.getStaff() != null && Objects.equals(t.getStaff().getId(), staffId))
                    .collect(Collectors.toList());
        }

        return tasks.stream().map(KitchenTaskResponse::from).collect(Collectors.toList());
    }

    /**
     * CREATE: Create kitchen preparation task and assign staff according to food category.
     */
    @Transactional
    public KitchenTaskResponse createTask(CreateKitchenTaskRequest request, String assignedBy) {
        Staff staff = staffRepository.findById(request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen staff member not found with ID: " + request.getStaffId()));

        KitchenTask task = new KitchenTask();
        String taskNum = "TASK-" + TASK_COUNTER.incrementAndGet();
        task.setTaskNumber(taskNum);
        task.setTaskTitle(request.getTaskTitle().trim());
        task.setFoodCategory(request.getFoodCategory().trim());
        task.setStaff(staff);
        task.setPriority(request.getPriority() != null ? request.getPriority().toUpperCase() : "NORMAL");
        task.setStatus("ASSIGNED");
        task.setEstimatedMinutes(request.getEstimatedMinutes() != null && request.getEstimatedMinutes() > 0 ? request.getEstimatedMinutes() : 15);
        task.setInstructions(request.getInstructions() != null ? request.getInstructions().trim() : "");
        task.setAssignedBy(assignedBy != null && !assignedBy.isBlank() ? assignedBy : "Shali Kulathunga");
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        if (request.getOrderId() != null && request.getOrderId() > 0) {
            Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                task.setOrder(order);
                task.setOrderNumber(order.getOrderNumber());

                // Record assignment in order_staff_assignments
                OrderStaffAssignment assignment = new OrderStaffAssignment(order, staff, "KITCHEN_TASK: " + task.getFoodCategory());
                orderStaffAssignmentRepository.save(assignment);
            }
        } else if (request.getOrderNumber() != null && !request.getOrderNumber().isBlank()) {
            task.setOrderNumber(request.getOrderNumber().trim());
            Optional<Order> orderOpt = orderRepository.findByOrderNumber(request.getOrderNumber().trim());
            orderOpt.ifPresent(order -> {
                task.setOrder(order);
                OrderStaffAssignment assignment = new OrderStaffAssignment(order, staff, "KITCHEN_TASK: " + task.getFoodCategory());
                orderStaffAssignmentRepository.save(assignment);
            });
        }

        KitchenTask saved = kitchenTaskRepository.save(task);
        log.info("Created kitchen task [{}] assigned to chef [{}] for category [{}]",
                saved.getTaskNumber(), staff.getFullName(), saved.getFoodCategory());
        return KitchenTaskResponse.from(saved);
    }

    /**
     * UPDATE: Change preparation and task statuses (ASSIGNED -> IN_PREPARATION -> READY -> COMPLETED),
     * reassign staff, or update instructions.
     */
    @Transactional
    public KitchenTaskResponse updateTask(Long taskId, UpdateKitchenTaskRequest request, String actor) {
        KitchenTask task = kitchenTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen task not found with ID: " + taskId));

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            task.setStatus(request.getStatus().toUpperCase());
        }

        if (request.getStaffId() != null && request.getStaffId() > 0) {
            Staff newStaff = staffRepository.findById(request.getStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff member not found with ID: " + request.getStaffId()));
            task.setStaff(newStaff);
        }

        if (request.getPriority() != null && !request.getPriority().isBlank()) {
            task.setPriority(request.getPriority().toUpperCase());
        }

        if (request.getEstimatedMinutes() != null && request.getEstimatedMinutes() > 0) {
            task.setEstimatedMinutes(request.getEstimatedMinutes());
        }

        if (request.getInstructions() != null) {
            task.setInstructions(request.getInstructions().trim());
        }

        task.setUpdatedAt(LocalDateTime.now());
        KitchenTask saved = kitchenTaskRepository.save(task);
        log.info("Updated kitchen task [{}] -> status={}", saved.getTaskNumber(), saved.getStatus());
        return KitchenTaskResponse.from(saved);
    }

    /**
     * DELETE: Cancel or remove an incorrect staff assignment or kitchen task rather than deleting
     * the actual customer order.
     */
    @Transactional
    public void deleteTask(Long taskId, String actor) {
        KitchenTask task = kitchenTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen task not found with ID: " + taskId));

        // Note: The customer order remains completely untouched and safe.
        // We only remove or cancel this internal staff task assignment.
        kitchenTaskRepository.delete(task);
        log.info("Cancelled/Removed kitchen task [{}] by [{}] without modifying customer order",
                task.getTaskNumber(), actor);
    }

    /**
     * Aggregate staff management statistics.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getStaffManagementStats() {
        Map<String, Object> stats = new HashMap<>();
        List<KitchenTask> allTasks = kitchenTaskRepository.findAll();

        long totalStaff = staffRepository.findByRole(StaffRole.KITCHEN_STAFF).size();
        long activeAssignments = allTasks.stream().filter(t -> t.getStatus().equals("ASSIGNED")).count();
        long inPreparation = allTasks.stream().filter(t -> t.getStatus().equals("IN_PREPARATION")).count();

        LocalDate today = LocalDate.now();
        long completedToday = allTasks.stream().filter(t -> t.getStatus().equals("COMPLETED")
                && t.getUpdatedAt().toLocalDate().isEqual(today)).count();

        stats.put("totalStaff", totalStaff);
        stats.put("total_staff", totalStaff);
        stats.put("activeAssignments", activeAssignments);
        stats.put("active_assignments", activeAssignments);
        stats.put("inPreparation", inPreparation);
        stats.put("in_preparation", inPreparation);
        stats.put("completedToday", completedToday);
        stats.put("completed_today", completedToday);
        return stats;
    }

    private void ensureFiveKitchenStaffExist() {
        createChefIfMissing("Kasun Silva", "kasun.chef@smartbite.lk", "+94771112201");
        createChefIfMissing("Dinuka Fernando", "dinuka.chef@smartbite.lk", "+94771112202");
        createChefIfMissing("Nuwan Pradeep", "nuwan.chef@smartbite.lk", "+94771112203");
        createChefIfMissing("Tharindu Jayawardena", "tharindu.chef@smartbite.lk", "+94771112204");
        createChefIfMissing("Malith Perera", "malith.chef@smartbite.lk", "+94771112205");
    }

    private void createChefIfMissing(String fullName, String email, String phone) {
        if (staffRepository.findByEmail(email).isEmpty()) {
            Staff s = new Staff(fullName, StaffRole.KITCHEN_STAFF, email, phone);
            staffRepository.save(s);
            log.info("Seeded kitchen staff member: {}", fullName);
        }
    }
}
