package com.vuhuukhanh.qlsp.controller;

import com.vuhuukhanh.qlsp.dto.common.ApiResponse;
import com.vuhuukhanh.qlsp.dto.category.CategoryRequest;
import com.vuhuukhanh.qlsp.dto.category.CategoryResponse;
import com.vuhuukhanh.qlsp.dto.category.CategorySearchRequest;
import com.vuhuukhanh.qlsp.dto.common.IdResponse;
import com.vuhuukhanh.qlsp.dto.common.PageResponse;
import com.vuhuukhanh.qlsp.service.CategoryService;
import com.vuhuukhanh.qlsp.service.ExcelExportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Locale;

@Validated
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ExcelExportService excelExportService;
    private final MessageSource messageSource;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<IdResponse> create(@Valid @ModelAttribute CategoryRequest request, Locale locale) {
        return ApiResponse.success(categoryService.create(request), locale, messageSource);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CategoryResponse update(@PathVariable Long id, @Valid @ModelAttribute CategoryRequest request) {
        return categoryService.update(id, request);
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CategoryResponse update(@Valid @ModelAttribute CategoryRequest request) {
        return categoryService.update(request);
    }

    @GetMapping("/{id}")
    public CategoryResponse detail(@PathVariable Long id) {
        return categoryService.detail(id);
    }

    @GetMapping("/search")
    public PageResponse<CategoryResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(name = "category_code", required = false) String categoryCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        CategorySearchRequest request = CategorySearchRequest.of(name, categoryCode, createdFrom, createdTo, page, size);
        return categoryService.search(request);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String name,
            @RequestParam(name = "category_code", required = false) String categoryCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo
    ) {
        CategorySearchRequest request = CategorySearchRequest.of(name, categoryCode, createdFrom, createdTo);
        byte[] data = excelExportService.exportCategories(categoryService.exportData(request));
        return excelResponse("categories.xlsx", data);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, Locale locale) {
        categoryService.delete(id);
        return ApiResponse.success(null, locale, messageSource);
    }

    private ResponseEntity<byte[]> excelResponse(String filename, byte[] data) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

}
