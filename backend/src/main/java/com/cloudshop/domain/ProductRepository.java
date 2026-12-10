package com.cloudshop.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("""
            select p from Product p
            where p.active = true
              and (:categoryId is null or p.category.id = :categoryId)
              and (:q is null or lower(p.name) like lower(concat('%', :q, '%')))
            order by p.createdAt desc
            """)
    List<Product> search(@Param("categoryId") Long categoryId, @Param("q") String q);

    Optional<Product> findByIdAndActiveTrue(Long id);
}
