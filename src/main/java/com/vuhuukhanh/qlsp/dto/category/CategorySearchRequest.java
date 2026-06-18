package com.vuhuukhanh.qlsp.dto.category;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CategorySearchRequest {

    private String name;
    private String categoryCode;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createdFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createdTo;

    private int page = 0;
    private int size = 10;

    public static CategorySearchRequest of(
            String name,
            String categoryCode,
            LocalDate createdFrom,
            LocalDate createdTo
    ) {
        return of(name, categoryCode, createdFrom, createdTo, null, null);
    }

    public static CategorySearchRequest of(
            String name,
            String categoryCode,
            LocalDate createdFrom,
            LocalDate createdTo,
            Integer page,
            Integer size
    ) {
        CategorySearchRequest request = new CategorySearchRequest();
        request.setName(name);
        request.setCategoryCode(categoryCode);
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

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = trim(categoryCode);
    }

    public void setCategory_code(String categoryCode) {
        setCategoryCode(categoryCode);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
