package com.ShopSphere.ecommerce.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private BigDecimal price;
    private String imageUrl;
    private Long categoryId;
    private String categoryName;
    private boolean active;
    private LocalDateTime createdAt;
}

