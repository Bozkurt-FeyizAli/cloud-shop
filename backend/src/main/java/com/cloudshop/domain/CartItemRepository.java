package com.cloudshop.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserOrderByIdAsc(AppUser user);
    Optional<CartItem> findByUserAndProduct(AppUser user, Product product);
    Optional<CartItem> findByIdAndUser(Long id, AppUser user);
}
