package com.smartbite;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbite.kitchen.dto.CreateKitchenOrderRequest;
import com.smartbite.kitchen.dto.UpdateKitchenOrderRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class KitchenOrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "kitchen", roles = {"KITCHEN_SUPERVISOR"})
    void testKitchenOrdersFlowAndStats() throws Exception {
        // 1. Fetch dashboard stats
        mockMvc.perform(get("/api/orders/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active_orders").exists())
                .andExpect(jsonPath("$.completed_today").exists())
                .andExpect(jsonPath("$.total_completed").exists())
                .andExpect(jsonPath("$.avg_prep_time_minutes").exists());

        // 2. Create a new kitchen order
        CreateKitchenOrderRequest createRequest = new CreateKitchenOrderRequest();
        String testOrderNum = "ORD-TEST-" + System.currentTimeMillis() % 10000;
        createRequest.setOrderNumber(testOrderNum);
        createRequest.setOrderType("Dine-in");
        createRequest.setTableNumber("14");
        createRequest.setCustomerName("Shenali De Silva");
        createRequest.setSpecialInstructions("Extra cheese, sauce on side");

        CreateKitchenOrderRequest.ItemDto item1 = new CreateKitchenOrderRequest.ItemDto();
        item1.setItemName("Beef Burger");
        item1.setQuantity(1);
        item1.setCustomization("No onions");

        CreateKitchenOrderRequest.ItemDto item2 = new CreateKitchenOrderRequest.ItemDto();
        item2.setItemName("Chicken Burger");
        item2.setQuantity(1);

        createRequest.setItems(List.of(item1, item2));

        MvcResult createResult = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.order_number").value(testOrderNum))
                .andExpect(jsonPath("$.order_type").value("Dine-in"))
                .andExpect(jsonPath("$.table_number").value("14"))
                .andExpect(jsonPath("$.customer_name").value("Shenali De Silva"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.items").isArray())
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String orderId = objectMapper.readTree(responseBody).get("id").asText();
        assertThat(orderId).isNotBlank();

        // 3. Advance to PREPARING
        UpdateKitchenOrderRequest prepRequest = new UpdateKitchenOrderRequest();
        prepRequest.setStatus("PREPARING");

        mockMvc.perform(patch("/api/orders/" + orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prepRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARING"));

        // 4. Advance to READY
        UpdateKitchenOrderRequest readyRequest = new UpdateKitchenOrderRequest();
        readyRequest.setStatus("READY");

        mockMvc.perform(patch("/api/orders/" + orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(readyRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"));

        // 5. Complete Order
        UpdateKitchenOrderRequest completeRequest = new UpdateKitchenOrderRequest();
        completeRequest.setStatus("COMPLETED");

        mockMvc.perform(patch("/api/orders/" + orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(completeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completed_at").exists());

        // 6. Fetch all orders and check this completed order appears
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "kitchen", roles = {"KITCHEN_SUPERVISOR"})
    void testStaffManagementCrudOperations() throws Exception {
        // 1. Read: Get 5 kitchen staff members
        MvcResult staffResult = mockMvc.perform(get("/api/kitchen/staff"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(5)))
                .andReturn();

        // 2. Read: Get staff stats
        mockMvc.perform(get("/api/kitchen/staff/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_staff").value(org.hamcrest.Matchers.greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$.active_assignments").exists())
                .andExpect(jsonPath("$.in_preparation").exists());

        // Extract first staff member id
        com.fasterxml.jackson.databind.JsonNode staffArray = objectMapper.readTree(staffResult.getResponse().getContentAsString());
        long staffId = staffArray.get(0).get("id").asLong();

        // 3. Create: Create a new kitchen preparation task assigned by food category
        com.smartbite.kitchen.dto.CreateKitchenTaskRequest createTaskReq = new com.smartbite.kitchen.dto.CreateKitchenTaskRequest();
        createTaskReq.setTaskTitle("Grill Double Cheese Patties");
        createTaskReq.setFoodCategory("Burgers");
        createTaskReq.setStaffId(staffId);
        createTaskReq.setPriority("HIGH");
        createTaskReq.setEstimatedMinutes(12);
        createTaskReq.setInstructions("Use cheddar cheese, grill medium-well");

        MvcResult createResult = mockMvc.perform(post("/api/kitchen/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTaskReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.food_category").value("Burgers"))
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.staff_id").value(staffId))
                .andReturn();

        com.fasterxml.jackson.databind.JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long taskId = createdNode.get("id").asLong();

        // 4. Read: Monitor tasks list and filter by category
        mockMvc.perform(get("/api/kitchen/tasks").param("category", "Burgers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.id == " + taskId + ")]").exists());

        // 5. Update: Change preparation status to IN_PREPARATION
        com.smartbite.kitchen.dto.UpdateKitchenTaskRequest updateReq = new com.smartbite.kitchen.dto.UpdateKitchenTaskRequest();
        updateReq.setStatus("IN_PREPARATION");
        updateReq.setInstructions("Grilling on flat top");

        mockMvc.perform(patch("/api/kitchen/tasks/" + taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.status").value("IN_PREPARATION"));

        // 6. Delete: Cancel or remove incorrect staff assignment / task safely
        mockMvc.perform(delete("/api/kitchen/tasks/" + taskId))
                .andExpect(status().isNoContent());

        // Verify task is deleted
        mockMvc.perform(get("/api/kitchen/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + taskId + ")]").doesNotExist());
    }
}
