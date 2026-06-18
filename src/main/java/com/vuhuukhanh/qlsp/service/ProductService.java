package com.vuhuukhanh.qlsp.service;

import com.vuhuukhanh.qlsp.dto.common.IdResponse;
import com.vuhuukhanh.qlsp.dto.common.PageResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductRequest;
import com.vuhuukhanh.qlsp.dto.product.ProductResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductSearchRequest;

import java.util.List;

public interface ProductService {

    IdResponse create(ProductRequest request);

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);

    ProductResponse detail(Long id);

    PageResponse<ProductResponse> search(ProductSearchRequest request);

    List<ProductResponse> exportData(ProductSearchRequest request);
}
