package com.cloudshop.web;

import com.cloudshop.domain.*;
import com.cloudshop.images.ImageKeys;
import com.cloudshop.images.ImageStorage;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Request/response shapes. Kept in one file because they are tiny; see docs/api.md. */
public final class Dtos {
    private Dtos() {}

    public record CategoryDto(Long id, String name, String description) {
        public static CategoryDto of(Category c) {
            return new CategoryDto(c.getId(), c.getName(), c.getDescription());
        }
    }

    public record CategoryInput(@NotBlank @Size(max = 100) String name, @Size(max = 1000) String description) {}

    public record ProductDto(Long id, String name, String description, BigDecimal price, int stock,
                             String imageUrl, String thumbnailUrl, Long categoryId, String categoryName,
                             Instant createdAt) {
        /** Image URLs are short-lived presigned S3 links (the bucket is private). */
        public static ProductDto of(Product p, ImageStorage images) {
            return new ProductDto(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getStock(),
                    images.presignGet(p.getImageKey()), images.presignGet(ImageKeys.thumbnailKey(p.getImageKey())),
                    p.getCategory().getId(), p.getCategory().getName(), p.getCreatedAt());
        }
    }

    public record ProductInput(@NotBlank @Size(max = 255) String name,
                               @Size(max = 2000) String description,
                               @NotNull @DecimalMin("0.00") BigDecimal price,
                               @Min(0) int stock,
                               @NotNull Long categoryId) {}

    public record UploadRequest(@NotBlank String contentType) {}

    /** The browser PUTs the file to uploadUrl with these headers, then calls PUT /image with key. */
    public record UploadUrlDto(String uploadUrl, String key, Map<String, String> headers) {}

    public record SetImage(@NotBlank @Size(max = 300) String key) {}

    public record MeDto(Long id, String email, String displayName, boolean admin) {}

    public record CartItemDto(Long id, Long productId, String productName, String imageUrl,
                              BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
        public static CartItemDto of(CartItem i, ImageStorage images) {
            Product p = i.getProduct();
            return new CartItemDto(i.getId(), p.getId(), p.getName(),
                    images.presignGet(ImageKeys.thumbnailKey(p.getImageKey())),
                    p.getPrice(), i.getQuantity(), p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
        }
    }

    public record CartDto(List<CartItemDto> items, BigDecimal total) {}

    public record AddToCart(@NotNull Long productId, @Min(1) @Max(99) int quantity) {}

    public record ChangeQuantity(@Min(1) @Max(99) int quantity) {}

    public record OrderItemDto(Long productId, String productName, BigDecimal unitPrice, int quantity) {}

    public record OrderDto(Long id, String status, BigDecimal totalAmount, String shippingAddress,
                           Instant createdAt, String customerEmail, List<OrderItemDto> items) {
        public static OrderDto of(CustomerOrder o) {
            return new OrderDto(o.getId(), o.getStatus(), o.getTotalAmount(), o.getShippingAddress(),
                    o.getCreatedAt(), o.getUser().getEmail(),
                    o.getItems().stream()
                            .map(i -> new OrderItemDto(i.getProduct().getId(), i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                            .toList());
        }
    }

    public record PlaceOrder(@NotBlank @Size(max = 500) String shippingAddress) {}

    public record ErrorDto(int status, String message) {}
}
