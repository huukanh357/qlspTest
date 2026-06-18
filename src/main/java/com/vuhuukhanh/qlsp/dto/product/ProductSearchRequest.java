package com.vuhuukhanh.qlsp.dto.product;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ProductSearchRequest {

    private String name;
    private String productCode;
    private Long categoryId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createdFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createdTo;

    private int page = 0;
    private int size = 10;

    public static ProductSearchRequest of(
            String name,
            String productCode,
            Long categoryId,
            LocalDate createdFrom,
            LocalDate createdTo
    ) {
        return of(name, productCode, categoryId, createdFrom, createdTo, null, null);
    }

    public static ProductSearchRequest of(
            String name,
            String productCode,
            Long categoryId,
            LocalDate createdFrom,
            LocalDate createdTo,
            Integer page,
            Integer size
    ) {
        ProductSearchRequest request = new ProductSearchRequest();
        request.setName(name);
        request.setProductCode(productCode);
        request.setCategoryId(categoryId);
        request.setCreatedFrom(createdFrom);
        request.setCreatedTo(createdTo);
        if (page != null) {
            request.setPage(page);
        }
        if (size != null) {
            request.setSize(size);
        }
        return request;
    }

    public void setName(String name) {
        this.name = trim(name);
    }

    public void setProductCode(String productCode) {
        this.productCode = trim(productCode);
    }

    public void setProduct_code(String productCode) {
        setProductCode(productCode);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
