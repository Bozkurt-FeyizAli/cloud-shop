package com.cloudshop.service;

import com.cloudshop.domain.*;
import com.cloudshop.web.Dtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Categories and products: public reads, admin writes. Deletes are soft (active=false). */
@Service
@RequiredArgsConstructor
@Transactional
public class CatalogService {
    private final CategoryRepository categories;
    private final ProductRepository products;

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return categories.findByActiveTrueOrderByNameAsc().stream().map(CategoryDto::of).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto getCategory(Long id) {
        return CategoryDto.of(activeCategory(id));
    }

    public CategoryDto createCategory(CategoryInput in) {
        if (categories.existsByNameIgnoreCase(in.name().trim())) {
            throw ApiException.conflict("Bu isimde bir kategori zaten var");
        }
        Category c = new Category();
        c.setName(in.name().trim());
        c.setDescription(in.description());
        return CategoryDto.of(categories.save(c));
    }

    public CategoryDto updateCategory(Long id, CategoryInput in) {
        Category c = activeCategory(id);
        c.setName(in.name().trim());
        c.setDescription(in.description());
        return CategoryDto.of(c);
    }

    public void deleteCategory(Long id) {
        activeCategory(id).setActive(false);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> searchProducts(Long categoryId, String q) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return products.search(categoryId, query).stream().map(ProductDto::of).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getProduct(Long id) {
        return ProductDto.of(activeProduct(id));
    }

    public ProductDto createProduct(ProductInput in) {
        Product p = new Product();
        apply(p, in);
        return ProductDto.of(products.save(p));
    }

    public ProductDto updateProduct(Long id, ProductInput in) {
        Product p = activeProduct(id);
        apply(p, in);
        return ProductDto.of(p);
    }

    public void deleteProduct(Long id) {
        activeProduct(id).setActive(false);
    }

    Product activeProduct(Long id) {
        return products.findByIdAndActiveTrue(id).orElseThrow(() -> ApiException.notFound("Ürün"));
    }

    private Category activeCategory(Long id) {
        return categories.findByIdAndActiveTrue(id).orElseThrow(() -> ApiException.notFound("Kategori"));
    }

    private void apply(Product p, ProductInput in) {
        p.setName(in.name().trim());
        p.setDescription(in.description());
        p.setPrice(in.price());
        p.setStock(in.stock());
        p.setImageUrl(in.imageUrl());
        p.setCategory(activeCategory(in.categoryId()));
    }
}
