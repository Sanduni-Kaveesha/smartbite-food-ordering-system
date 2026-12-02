package com.smartbite.customer.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartSummary {

    private final List<CartLine> lines;
    private final int totalItemCount;
    private final BigDecimal totalAmount;
    private final List<String> notices = new ArrayList<>();

    public CartSummary(List<CartLine> lines, int totalItemCount, BigDecimal totalAmount) {
        this.lines = lines != null ? lines : new ArrayList<>();
        this.totalItemCount = totalItemCount;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    public List<CartLine> getLines() { return lines; }
    public int getTotalItemCount() { return totalItemCount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getTotal() { return totalAmount; }
    public List<String> getNotices() { return notices; }
    public void addNotice(String notice) { this.notices.add(notice); }

    public boolean isEmpty() { return lines.isEmpty(); }

    public boolean hasUnavailableItems() {
        return lines.stream().anyMatch(l -> !l.isAvailable());
    }
}
