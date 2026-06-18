package com.vuhuukhanh.qlsp.controller;

import com.vuhuukhanh.qlsp.dto.common.ApiResponse;
import com.vuhuukhanh.qlsp.dto.common.IdResponse;
import com.vuhuukhanh.qlsp.dto.common.PageResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductRequest;
import com.vuhuukhanh.qlsp.dto.product.ProductResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductSearchRequest;
import com.vuhuukhanh.qlsp.service.ExcelExportService;
import com.vuhuukhanh.qlsp.service.ProductService;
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
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ExcelExportService excelExportService;
    private final MessageSource messageSource;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<IdResponse> create(@Valid @ModelAttribute ProductRequest request, Locale locale) {
        return ApiResponse.success(productService.create(request), locale, messageSource);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse update(@PathVariable Long id, @Valid @ModelAttribute ProductRequest request) {
        return productService.update(id, request);
    }

    @GetMapping("/{id}")
    public ProductResponse detail(@PathVariable Long id) {
        return productService.detail(id);
    }

    @GetMapping("/search")
    public PageResponse<ProductResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(name = "product_code", required = false) String productCode,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        ProductSearchRequest request = ProductSearchRequest.of(name, productCode, categoryId, createdFrom, createdTo, page, size);
        return productService.search(request);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String name,
            @RequestParam(name = "product_code", required = false) String productCode,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo
    ) {
        ProductSearchRequest request = ProductSearchRequest.of(name, productCode, categoryId, createdFrom, createdTo);
        byte[] data = excelExportService.exportProducts(productService.exportData(request));
        return excelResponse("products.xlsx", data);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, Locale locale) {
        productService.delete(id);
        return ApiResponse.success(null, locale, messageSource);
    }

    private ResponseEntity<byte[]> excelResponse(String filename, byte[] data) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

}
