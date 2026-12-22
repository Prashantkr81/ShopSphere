package com.ShopSphere.ecommerce.repository;

import com.ShopSphere.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(
            String sku,
            Long id
    );

    boolean existsByCategory_Id(Long categoryId);


    @Query("""
    SELECT p FROM Product p
    JOIN p.category c
    WHERE p.active = true
    AND c.active = true
    AND (
        :keyword IS NULL
        OR LOWER(p.name) LIKE LOWER(
            CONCAT('%', CAST(:keyword AS string), '%')
        )
    )
    AND (
        :categoryId IS NULL
        OR c.id = :categoryId
    )
    """)
    Page<Product> searchActiveProducts(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );


    @Query("""
        SELECT p FROM Product p
        JOIN FETCH p.category
        WHERE p.id = :id
        AND p.active = true
        AND p.category.active = true
        """)
    Optional<Product> findActiveProductById(
            @Param("id") Long id
    );

    @Query("""
        SELECT p FROM Product p
        JOIN p.category c
        WHERE (:keyword IS NULL OR
             LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:categoryId IS NULL OR c.id = :categoryId)
        """)
    Page<Product> searchAllProducts(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Query("""
        SELECT p FROM Product p
        JOIN FETCH p.category
        WHERE p.id = :id
        """)
    Optional<Product> findProductWithCategoryById(
            @Param("id") Long id
    );
}


