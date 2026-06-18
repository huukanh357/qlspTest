package com.vuhuukhanh.qlsp.repository;

import com.vuhuukhanh.qlsp.model.CategoryImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CategoryImageRepository extends JpaRepository<CategoryImage, Long> {

    List<CategoryImage> findByCategoryIdInAndStatus(Collection<Long> categoryIds, Integer status);

    List<CategoryImage> findByCategoryIdAndStatus(Long categoryId, Integer status);
}
