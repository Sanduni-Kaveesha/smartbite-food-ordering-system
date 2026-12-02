package com.smartbite.customer.controller;

import com.smartbite.customer.service.CartService;
import com.smartbite.customer.service.CartSummary;
import com.smartbite.menu.entity.MenuItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.regex.Pattern;

@Controller
@RequestMapping({"/cart", "/customer/cart"})
public class CartController {

    private static final Pattern SAFE_MENU_URL = Pattern.compile("^/(customer/)?menu(\\?[A-Za-z0-9=&%+._~-]*)?$");
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        CartSummary summary = cartService.getSummary(session);
        model.addAttribute("summary", summary);
        model.addAttribute("lines", summary.getLines());
        model.addAttribute("total", summary.getTotal());
        model.addAttribute("notices", summary.getNotices());
        model.addAttribute("cartEmpty", summary.isEmpty());
        model.addAttribute("hasUnavailableItems", summary.hasUnavailableItems());
        model.addAttribute("maxQuantity", CartService.MAX_QUANTITY);
        return "customer/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam("menuItemId") Long menuItemId,
                            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                            @RequestParam(value = "customizationIds", required = false) java.util.List<Long> customizationIds,
                            @RequestParam(value = "returnTo", required = false) String returnTo,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            MenuItem added = cartService.addItem(menuItemId, quantity, customizationIds);
            redirectAttributes.addFlashAttribute("successMessage", "Added " + added.getName() + " to your cart.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + (returnTo != null && SAFE_MENU_URL.matcher(returnTo).matches() ? returnTo : "/menu");
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam(value = "cartKey", required = false) String cartKey,
                                 @RequestParam(value = "menuItemId", required = false) Long menuItemId,
                                 @RequestParam("quantity") int quantity,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            String key = (cartKey != null && !cartKey.isBlank()) ? cartKey : String.valueOf(menuItemId);
            cartService.updateQuantity(session, key, quantity);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam(value = "cartKey", required = false) String cartKey,
                                 @RequestParam(value = "menuItemId", required = false) Long menuItemId,
                                 HttpSession session) {
        String key = (cartKey != null && !cartKey.isBlank()) ? cartKey : String.valueOf(menuItemId);
        cartService.removeFromCart(session, key);
        return "redirect:/customer/cart";
    }

    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        cartService.clearCart(session);
        return "redirect:/customer/cart";
    }
}
