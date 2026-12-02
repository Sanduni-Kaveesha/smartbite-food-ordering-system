package com.smartbite.customer.service;

import com.smartbite.common.exception.ResourceNotFoundException;
import com.smartbite.menu.entity.CustomizationOption;
import com.smartbite.menu.entity.MenuItem;
import com.smartbite.menu.repository.CustomizationOptionRepository;
import com.smartbite.menu.repository.MenuItemRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    public static final int MAX_QUANTITY = 50;
    private static final String CART_SESSION_KEY = "SMARTBITE_CART";
    private final MenuItemRepository menuItemRepository;
    private final CustomizationOptionRepository customizationOptionRepository;
    private final HttpSession httpSession;

    public CartService(MenuItemRepository menuItemRepository,
                       CustomizationOptionRepository customizationOptionRepository,
                       HttpSession httpSession) {
        this.menuItemRepository = menuItemRepository;
        this.customizationOptionRepository = customizationOptionRepository;
        this.httpSession = httpSession;
    }

    public Cart getCart(HttpSession session) {
        HttpSession s = session != null ? session : this.httpSession;
        Cart cart = (Cart) s.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            s.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    public MenuItem addItem(Long menuItemId, int quantity) {
        return addItem(menuItemId, quantity, Collections.emptyList());
    }

    public MenuItem addItem(Long menuItemId, int quantity, List<Long> optionIds) {
        if (quantity <= 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
        }
        MenuItem item = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + menuItemId));
        getCart(httpSession).addItem(menuItemId, quantity, optionIds != null ? optionIds : Collections.emptyList());
        return item;
    }

    public void addToCart(HttpSession session, Long menuItemId, int quantity) {
        addToCart(session, menuItemId, quantity, Collections.emptyList());
    }

    public void addToCart(HttpSession session, Long menuItemId, int quantity, List<Long> optionIds) {
        getCart(session).addItem(menuItemId, quantity, optionIds != null ? optionIds : Collections.emptyList());
    }

    public void setQuantity(Long menuItemId, int quantity) {
        setQuantity(String.valueOf(menuItemId), quantity);
    }

    public void setQuantity(String cartKey, int quantity) {
        if (quantity < 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 0 and " + MAX_QUANTITY);
        }
        getCart(httpSession).updateQuantity(cartKey, quantity);
    }

    public void updateQuantity(HttpSession session, Long menuItemId, int quantity) {
        updateQuantity(session, String.valueOf(menuItemId), quantity);
    }

    public void updateQuantity(HttpSession session, String cartKey, int quantity) {
        getCart(session).updateQuantity(cartKey, quantity);
    }

    public void removeItem(Long menuItemId) {
        removeItem(String.valueOf(menuItemId));
    }

    public void removeItem(String cartKey) {
        getCart(httpSession).removeItem(cartKey);
    }

    public void removeFromCart(HttpSession session, Long menuItemId) {
        removeFromCart(session, String.valueOf(menuItemId));
    }

    public void removeFromCart(HttpSession session, String cartKey) {
        getCart(session).removeItem(cartKey);
    }

    public void clearCart(HttpSession session) {
        getCart(session).clear();
    }

    public CartSummary buildSummary() {
        return getSummary(httpSession);
    }

    public CartSummary getSummary(HttpSession session) {
        Cart cart = getCart(session);
        List<CartLine> lines = new ArrayList<>();
        int count = 0;
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<String, Cart.CartEntry> entry : cart.getEntries().entrySet()) {
            Cart.CartEntry cartEntry = entry.getValue();
            MenuItem item = menuItemRepository.findById(cartEntry.getMenuItemId()).orElse(null);
            if (item != null) {
                List<CustomizationOption> options = new ArrayList<>();
                if (cartEntry.getSelectedOptionIds() != null && !cartEntry.getSelectedOptionIds().isEmpty()) {
                    options = customizationOptionRepository.findAllById(cartEntry.getSelectedOptionIds());
                }
                CartLine line = new CartLine(entry.getKey(), item, cartEntry.getQuantity(), options);
                lines.add(line);
                if (line.isAvailable()) {
                    count += cartEntry.getQuantity();
                    total = total.add(line.getSubtotal());
                }
            }
        }

        CartSummary summary = new CartSummary(lines, count, total);
        if (summary.hasUnavailableItems()) {
            summary.addNotice("Some items in your cart are currently out of stock.");
        }
        return summary;
    }
}
