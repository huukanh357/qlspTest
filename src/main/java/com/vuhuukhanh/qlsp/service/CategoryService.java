package com.vuhuukhanh.qlsp.service;

import com.vuhuukhanh.qlsp.dto.category.CategoryRequest;
import com.vuhuukhanh.qlsp.dto.category.CategoryResponse;
import com.vuhuukhanh.qlsp.dto.category.CategorySearchRequest;
import com.vuhuukhanh.qlsp.dto.common.IdResponse;
import com.vuhuukhanh.qlsp.dto.common.PageResponse;

import java.util.List;

public interface CategoryService {

    IdResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    CategoryResponse update(CategoryRequest request);

    void delete(Long id);

    CategoryResponse detail(Long id);

    PageResponse<CategoryResponse> search(CategorySearchRequest request);

    List<CategoryResponse> exportData(CategorySearchRequest request);
}
