package com.ShopSphere.ecommerce.mapper;

import com.ShopSphere.ecommerce.dto.request.CategoryRequest;
import com.ShopSphere.ecommerce.dto.response.CategoryResponse;
import com.ShopSphere.ecommerce.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequest request) {

        Category category = new Category();

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setActive(true);

        return category;
    }

    public void updateEntity(
            Category category,
            CategoryRequest request
    ) {
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
    }

    public CategoryResponse toResponse(Category category) {

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.getActive())
                .build();
    }
}

