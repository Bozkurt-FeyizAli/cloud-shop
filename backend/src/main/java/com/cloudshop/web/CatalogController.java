package com.cloudshop.web;

import com.cloudshop.service.CatalogService;
import com.cloudshop.web.Dtos.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService catalog;

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return catalog.listCategories();
    }

    @GetMapping("/categories/{id}")
    public CategoryDto category(@PathVariable Long id) {
        return catalog.getCategory(id);
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('Admin')")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto createCategory(@Valid @RequestBody CategoryInput in) {
        return catalog.createCategory(in);
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasRole('Admin')")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryInput in) {
        return catalog.updateCategory(id, in);
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasRole('Admin')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        catalog.deleteCategory(id);
    }

    @GetMapping("/products")
    public List<ProductDto> products(@RequestParam(required = false) Long categoryId,
                                     @RequestParam(required = false) String q) {
        return catalog.searchProducts(categoryId, q);
    }

    @GetMapping("/products/{id}")
    public ProductDto product(@PathVariable Long id) {
        return catalog.getProduct(id);
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('Admin')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto createProduct(@Valid @RequestBody ProductInput in) {
        return catalog.createProduct(in);
    }

    @PutMapping("/products/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ProductDto updateProduct(@PathVariable Long id, @Valid @RequestBody ProductInput in) {
        return catalog.updateProduct(id, in);
    }

    @PostMapping("/products/{id}/image-upload-url")
    @PreAuthorize("hasRole('Admin')")
    public UploadUrlDto imageUploadUrl(@PathVariable Long id, @Valid @RequestBody UploadRequest in) {
        return catalog.createImageUpload(id, in);
    }

    @PutMapping("/products/{id}/image")
    @PreAuthorize("hasRole('Admin')")
    public ProductDto setImage(@PathVariable Long id, @Valid @RequestBody SetImage in) {
        return catalog.setImage(id, in);
    }

    @DeleteMapping("/products/{id}")
    @PreAuthorize("hasRole('Admin')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        catalog.deleteProduct(id);
    }
}
