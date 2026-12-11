package com.cloudshop.service;

import com.cloudshop.domain.*;
import com.cloudshop.images.ImageStorage;
import com.cloudshop.web.Dtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Every method works on the signed-in user's own cart only. */
@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartItemRepository cartItems;
    private final CatalogService catalog;
    private final CurrentUser currentUser;
    private final ImageStorage images;

    public CartDto get() {
        return toDto(cartItems.findByUserOrderByIdAsc(currentUser.get()));
    }

    public CartDto add(AddToCart in) {
        AppUser user = currentUser.get();
        Product product = catalog.activeProduct(in.productId());
        CartItem item = cartItems.findByUserAndProduct(user, product).orElseGet(() -> {
            CartItem i = new CartItem();
            i.setUser(user);
            i.setProduct(product);
            return i;
        });
        int quantity = item.getQuantity() + in.quantity();
        if (quantity > product.getStock()) {
            throw ApiException.conflict("Stokta yeterli ürün yok");
        }
        item.setQuantity(quantity);
        cartItems.save(item);
        return toDto(cartItems.findByUserOrderByIdAsc(user));
    }

    public CartDto changeQuantity(Long itemId, ChangeQuantity in) {
        AppUser user = currentUser.get();
        CartItem item = cartItems.findByIdAndUser(itemId, user).orElseThrow(() -> ApiException.notFound("Sepet kalemi"));
        if (in.quantity() > item.getProduct().getStock()) {
            throw ApiException.conflict("Stokta yeterli ürün yok");
        }
        item.setQuantity(in.quantity());
        return toDto(cartItems.findByUserOrderByIdAsc(user));
    }

    public CartDto remove(Long itemId) {
        AppUser user = currentUser.get();
        cartItems.findByIdAndUser(itemId, user).ifPresent(cartItems::delete);
        cartItems.flush();
        return toDto(cartItems.findByUserOrderByIdAsc(user));
    }

    private CartDto toDto(List<CartItem> items) {
        List<CartItemDto> dtos = items.stream().map(i -> CartItemDto.of(i, images)).toList();
        BigDecimal total = dtos.stream().map(CartItemDto::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartDto(dtos, total);
    }
}
