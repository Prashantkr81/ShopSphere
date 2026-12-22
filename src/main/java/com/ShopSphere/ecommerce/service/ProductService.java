package com.ShopSphere.ecommerce.service;

import com.ShopSphere.ecommerce.dto.request.ProductRequest;
import com.ShopSphere.ecommerce.dto.response.PageResponse;
import com.ShopSphere.ecommerce.dto.response.ProductResponse;
import com.ShopSphere.ecommerce.entity.Category;
import com.ShopSphere.ecommerce.entity.Product;
import com.ShopSphere.ecommerce.mapper.ProductMapper;
import com.ShopSphere.ecommerce.repository.CategoryRepository;
import com.ShopSphere.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    private Category getActiveCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        if (!category.getActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot assign product to an inactive category"
            );
        }

        return category;
    }

    private Product getProduct(Long id) {

        return productRepository.findProductWithCategoryById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
    }

    private void checkSkuForCreate(String sku) {

        if (productRepository.existsBySkuIgnoreCase(sku.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product SKU already exists"
            );
        }
    }

    private void checkSkuForUpdate(String sku, Long id) {

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(
                sku.trim(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product SKU already exists"
            );
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getActiveProducts(
            String keyword,
            Long categoryId,
            Pageable pageable
    ) {
        String search = normalizeKeyword(keyword);

        Page<ProductResponse> result =
                productRepository.searchActiveProducts(
                        search,
                        categoryId,
                        pageable
                ).map(productMapper::toResponse);

        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public ProductResponse getActiveProduct(Long id) {

        Product product = productRepository.findActiveProductById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAllProducts(
            String keyword,
            Long categoryId,
            Pageable pageable
    ) {
        Page<ProductResponse> result =
                productRepository.searchAllProducts(
                        normalizeKeyword(keyword),
                        categoryId,
                        pageable
                ).map(productMapper::toResponse);

        return toPageResponse(result);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        checkSkuForCreate(request.getSku());

        Category category = getActiveCategory(request.getCategoryId());

        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        product.setActive(true);

        Product saved = productRepository.save(product);

        return productMapper.toResponse(saved);
    }

    @Transactional
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request
    ) {
        Product product = getProduct(id);

        checkSkuForUpdate(request.getSku(), id);

        Category category = getActiveCategory(request.getCategoryId());

        productMapper.updateEntity(product, request);
        product.setCategory(category);

        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse updateProductStatus(
            Long id,
            boolean active
    ) {
        Product product = getProduct(id);

        if (active && !product.getCategory().getActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Activate the product category first"
            );
        }

        product.setActive(active);

        return productMapper.toResponse(product);
    }

    @Transactional
    public void deactivateProduct(Long id) {

        Product product = getProduct(id);

        product.setActive(false);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }

    private PageResponse<ProductResponse> toPageResponse(
            Page<ProductResponse> page
    ) {
        return PageResponse.<ProductResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}

