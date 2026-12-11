package com.cloudshop.service;

import com.cloudshop.domain.*;
import com.cloudshop.images.ImageKeys;
import com.cloudshop.images.ImageStorage;
import com.cloudshop.web.Dtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    private final ImageStorage images;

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
        return products.search(categoryId, query).stream().map(p -> ProductDto.of(p, images)).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getProduct(Long id) {
        return ProductDto.of(activeProduct(id), images);
    }

    public ProductDto createProduct(ProductInput in) {
        Product p = new Product();
        apply(p, in);
        return ProductDto.of(products.save(p), images);
    }

    public ProductDto updateProduct(Long id, ProductInput in) {
        Product p = activeProduct(id);
        apply(p, in);
        return ProductDto.of(p, images);
    }

    public void deleteProduct(Long id) {
        activeProduct(id).setActive(false);
    }

    /** Step 1 of an image upload: a presigned PUT URL for a new key under this product. */
    public UploadUrlDto createImageUpload(Long productId, UploadRequest in) {
        Product p = activeProduct(productId);
        if (!images.enabled()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Resim yükleme şu an kapalı");
        }
        if (!ImageKeys.EXTENSIONS.containsKey(in.contentType())) {
            throw ApiException.badRequest("Sadece JPEG, PNG veya WebP yüklenebilir");
        }
        String key = ImageKeys.newUploadKey(p.getId(), in.contentType());
        var upload = images.presignUpload(key, in.contentType());
        return new UploadUrlDto(upload.url(), key, upload.headers());
    }

    /** Step 2: after the browser uploaded the file, attach it to the product. */
    public ProductDto setImage(Long productId, SetImage in) {
        Product p = activeProduct(productId);
        if (!ImageKeys.isUploadKeyOf(p.getId(), in.key())) {
            throw ApiException.badRequest("Geçersiz resim anahtarı");
        }
        p.setImageKey(in.key());
        return ProductDto.of(p, images);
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
        p.setCategory(activeCategory(in.categoryId()));
    }
}
