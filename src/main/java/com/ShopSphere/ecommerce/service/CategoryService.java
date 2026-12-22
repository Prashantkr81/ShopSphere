package com.ShopSphere.ecommerce.service;

import com.ShopSphere.ecommerce.dto.request.CategoryRequest;
import com.ShopSphere.ecommerce.dto.response.CategoryResponse;
import com.ShopSphere.ecommerce.entity.Category;
import com.ShopSphere.ecommerce.mapper.CategoryMapper;
import com.ShopSphere.ecommerce.repository.CategoryRepository;
import com.ShopSphere.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));
    }

    private void checkDuplicateName(String name, Long currentId) {

        categoryRepository.findByNameIgnoreCase(name.trim())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(currentId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Category name already exists"
                        );
                    }
                });
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {

        return categoryRepository.findAllByActiveTrue()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        checkDuplicateName(request.getName(), null);

        Category category = categoryMapper.toEntity(request);

        Category saved = categoryRepository.save(category);

        return categoryMapper.toResponse(saved);
    }

    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request
    ) {
        Category category = getCategory(id);

        checkDuplicateName(request.getName(), id);

        categoryMapper.updateEntity(category, request);

        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponse updateCategoryStatus(
            Long id,
            boolean active
    ) {
        Category category = getCategory(id);

        category.setActive(active);

        return categoryMapper.toResponse(category);
    }

    @Transactional
    public void deleteCategory(Long id) {

        Category category = getCategory(id);

        if (productRepository.existsByCategory_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete category because products are assigned to it"
            );
        }

        categoryRepository.delete(category);
    }
}

