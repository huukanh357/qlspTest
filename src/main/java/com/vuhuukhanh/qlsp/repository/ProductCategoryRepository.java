package com.vuhuukhanh.qlsp.repository;

import com.vuhuukhanh.qlsp.model.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {

    @Query("""
            select pc
            from ProductCategory pc
            join fetch pc.category
            where pc.product.id in :productIds
              and pc.status = :status
              and pc.category.status = :categoryStatus
            """)
    List<ProductCategory> findByProductIdInAndStatusAndCategoryStatus(
            @Param("productIds") Collection<Long> productIds,
            @Param("status") Integer status,
            @Param("categoryStatus") Integer categoryStatus
    );

    @Query("""
            select pc
            from ProductCategory pc
            join fetch pc.category
            where pc.product.id = :productId
              and pc.status = :status
              and pc.category.status = :categoryStatus
            """)
    List<ProductCategory> findByProductIdAndStatusAndCategoryStatus(
            @Param("productId") Long productId,
            @Param("status") Integer status,
            @Param("categoryStatus") Integer categoryStatus
    );

    @Query("""
            select pc
            from ProductCategory pc
            join fetch pc.category
            where pc.product.id = :productId
            """)
    List<ProductCategory> findByProductId(@Param("productId") Long productId);

    List<ProductCategory> findByProductIdAndStatus(Long productId, Integer status);

    List<ProductCategory> findByCategoryIdAndStatus(Long categoryId, Integer status);

    Optional<ProductCategory> findByProductIdAndCategoryId(Long productId, Long categoryId);
}
