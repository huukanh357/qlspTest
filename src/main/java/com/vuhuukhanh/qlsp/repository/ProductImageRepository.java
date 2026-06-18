package com.vuhuukhanh.qlsp.repository;

import com.vuhuukhanh.qlsp.model.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdInAndStatus(Collection<Long> productIds, Integer status);

    List<ProductImage> findByProductIdAndStatus(Long productId, Integer status);
}
