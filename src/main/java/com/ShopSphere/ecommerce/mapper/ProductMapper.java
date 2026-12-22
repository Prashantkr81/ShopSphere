package com.ShopSphere.ecommerce.mapper;

import com.ShopSphere.ecommerce.dto.request.ProductRequest;
import com.ShopSphere.ecommerce.dto.response.ProductResponse;
import com.ShopSphere.ecommerce.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {

        Product product = new Product();

        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku().trim());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());

        return product;
    }

    public void updateEntity(
            Product product,
            ProductRequest request
    ) {
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku().trim());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());
    }

    public ProductResponse toResponse(Product product) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .sku(product.getSku())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .active(product.isActive())
                .createdAt(product.getCreatedAt())
                .build();
    }
}

