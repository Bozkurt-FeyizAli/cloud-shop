package com.cloudshop.web;

import com.cloudshop.domain.AppUser;
import com.cloudshop.service.CartService;
import com.cloudshop.service.CurrentUser;
import com.cloudshop.service.OrderService;
import com.cloudshop.web.Dtos.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Endpoints for the signed-in shopper (security rules: see SecurityConfig). */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShopController {
    private final CurrentUser currentUser;
    private final CartService cart;
    private final OrderService orders;

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/me")
    public MeDto me() {
        AppUser u = currentUser.get();
        return new MeDto(u.getId(), u.getEmail(), u.getDisplayName(), currentUser.isAdmin());
    }

    @GetMapping("/cart")
    public CartDto cart() {
        return cart.get();
    }

    @PostMapping("/cart/items")
    public CartDto addToCart(@Valid @RequestBody AddToCart in) {
        return cart.add(in);
    }

    @PatchMapping("/cart/items/{itemId}")
    public CartDto changeQuantity(@PathVariable Long itemId, @Valid @RequestBody ChangeQuantity in) {
        return cart.changeQuantity(itemId, in);
    }

    @DeleteMapping("/cart/items/{itemId}")
    public CartDto removeFromCart(@PathVariable Long itemId) {
        return cart.remove(itemId);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto placeOrder(@Valid @RequestBody PlaceOrder in) {
        return orders.place(in);
    }

    @GetMapping("/orders")
    public List<OrderDto> myOrders() {
        return orders.mine();
    }

    @GetMapping("/orders/{id}")
    public OrderDto myOrder(@PathVariable Long id) {
        return orders.mine(id);
    }

    /** Admin only (guarded by the /api/admin/** rule). */
    @GetMapping("/admin/orders")
    public List<OrderDto> allOrders() {
        return orders.all();
    }
}
