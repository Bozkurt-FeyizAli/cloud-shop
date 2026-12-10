package com.cloudshop.service;

import com.cloudshop.domain.*;
import com.cloudshop.web.Dtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Turns the cart into an order in one transaction: check stock, copy prices, empty the cart. */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final OrderRepository orders;
    private final CartItemRepository cartItems;
    private final CurrentUser currentUser;

    public OrderDto place(PlaceOrder in) {
        AppUser user = currentUser.get();
        List<CartItem> cart = cartItems.findByUserOrderByIdAsc(user);
        if (cart.isEmpty()) {
            throw ApiException.badRequest("Sepet boş");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setShippingAddress(in.shippingAddress().trim());
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem ci : cart) {
            Product p = ci.getProduct();
            if (!p.isActive() || p.getStock() < ci.getQuantity()) {
                throw ApiException.conflict("Stok yetersiz: " + p.getName());
            }
            p.setStock(p.getStock() - ci.getQuantity());

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setProductName(p.getName());
            oi.setUnitPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            order.getItems().add(oi);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }
        order.setTotalAmount(total);
        CustomerOrder saved = orders.save(order);
        cartItems.deleteAll(cart);
        return OrderDto.of(saved);
    }

    // not readOnly: CurrentUser may insert the user row on first call
    public List<OrderDto> mine() {
        return orders.findByUserOrderByCreatedAtDesc(currentUser.get()).stream().map(OrderDto::of).toList();
    }

    public OrderDto mine(Long id) {
        // someone else's order looks exactly like a missing one (no information leak)
        return orders.findByIdAndUser(id, currentUser.get()).map(OrderDto::of)
                .orElseThrow(() -> ApiException.notFound("Sipariş"));
    }

    @Transactional(readOnly = true)
    public List<OrderDto> all() {
        return orders.findAllByOrderByCreatedAtDesc().stream().map(OrderDto::of).toList();
    }
}
