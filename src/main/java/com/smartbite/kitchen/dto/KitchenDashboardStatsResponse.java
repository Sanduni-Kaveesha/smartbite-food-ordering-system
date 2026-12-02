package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class KitchenDashboardStatsResponse {

    @JsonProperty("activeOrders")
    private long activeOrders;

    @JsonProperty("completedToday")
    private long completedToday;

    @JsonProperty("totalCompleted")
    private long totalCompleted;

    @JsonProperty("avgPrepTimeMinutes")
    private long avgPrepTimeMinutes;

    @JsonProperty("recentActivity")
    private List<RecentActivityItem> recentActivity = new ArrayList<>();

    public KitchenDashboardStatsResponse() {}

    public KitchenDashboardStatsResponse(long activeOrders, long completedToday, long totalCompleted,
                                        long avgPrepTimeMinutes, List<RecentActivityItem> recentActivity) {
        this.activeOrders = activeOrders;
        this.completedToday = completedToday;
        this.totalCompleted = totalCompleted;
        this.avgPrepTimeMinutes = avgPrepTimeMinutes;
        this.recentActivity = recentActivity != null ? recentActivity : new ArrayList<>();
    }

    public long getActiveOrders() { return activeOrders; }
    public void setActiveOrders(long activeOrders) { this.activeOrders = activeOrders; }

    @JsonProperty("active_orders")
    public long getSnakeActiveOrders() { return activeOrders; }

    public long getCompletedToday() { return completedToday; }
    public void setCompletedToday(long completedToday) { this.completedToday = completedToday; }

    @JsonProperty("completed_today")
    public long getSnakeCompletedToday() { return completedToday; }

    public long getTotalCompleted() { return totalCompleted; }
    public void setTotalCompleted(long totalCompleted) { this.totalCompleted = totalCompleted; }

    @JsonProperty("total_completed")
    public long getSnakeTotalCompleted() { return totalCompleted; }

    public long getAvgPrepTimeMinutes() { return avgPrepTimeMinutes; }
    public void setAvgPrepTimeMinutes(long avgPrepTimeMinutes) { this.avgPrepTimeMinutes = avgPrepTimeMinutes; }

    @JsonProperty("avg_prep_time_minutes")
    public long getSnakeAvgPrepTimeMinutes() { return avgPrepTimeMinutes; }

    public List<RecentActivityItem> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<RecentActivityItem> recentActivity) { this.recentActivity = recentActivity; }

    @JsonProperty("recent_activity")
    public List<RecentActivityItem> getSnakeRecentActivity() { return recentActivity; }

    public static class RecentActivityItem {
        private String id;

        @JsonProperty("orderNumber")
        private String orderNumber;

        private String status;

        public RecentActivityItem() {}

        public RecentActivityItem(String id, String orderNumber, String status) {
            this.id = id;
            this.orderNumber = orderNumber;
            this.status = status;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

        @JsonProperty("order_number")
        public String getSnakeOrderNumber() { return orderNumber; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
