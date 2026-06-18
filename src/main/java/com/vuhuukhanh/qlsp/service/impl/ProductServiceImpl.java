package com.vuhuukhanh.qlsp.service.impl;

import com.vuhuukhanh.qlsp.dto.common.IdResponse;
import com.vuhuukhanh.qlsp.dto.common.PageResponse;
import com.vuhuukhanh.qlsp.dto.common.PaginationResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductRequest;
import com.vuhuukhanh.qlsp.dto.product.ProductResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductSearchRequest;
import com.vuhuukhanh.qlsp.exception.AppException;
import com.vuhuukhanh.qlsp.exception.ErrorCode;
import com.vuhuukhanh.qlsp.mapper.ProductMapper;
import com.vuhuukhanh.qlsp.model.Category;
import com.vuhuukhanh.qlsp.model.Product;
import com.vuhuukhanh.qlsp.model.ProductCategory;
import com.vuhuukhanh.qlsp.model.ProductImage;
import com.vuhuukhanh.qlsp.repository.CategoryRepository;
import com.vuhuukhanh.qlsp.repository.ProductCategoryRepository;
import com.vuhuukhanh.qlsp.repository.ProductImageRepository;
import com.vuhuukhanh.qlsp.repository.ProductRepository;
import com.vuhuukhanh.qlsp.service.FileStorageService;
import com.vuhuukhanh.qlsp.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Integer ACTIVE = 1;
    private static final Integer DELETED = 0;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductImageRepository productImageRepository;
    private final FileStorageService fileStorageService;
    private final ProductMapper productMapper;

    @Transactional
    @Override
    public IdResponse create(ProductRequest request) {
        if (productRepository.existsByProductCodeAndStatus(request.getProductCode(), ACTIVE)) {
            throw new AppException(ErrorCode.PRODUCT_CODE_DUPLICATE, request.getProductCode());
        }
        Map<Long, Category> categories = loadActiveCategories(request.getCategoryIds());
        Product product = productMapper.toEntity(request);
        product.setStatus(ACTIVE);
        Product saved = productRepository.save(product);
        saveCategoryLinks(saved, categories.values());
        saveImages(saved, request.getImages());
        return new IdResponse(saved.getId());
    }

    @Transactional
    @Override
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getActiveProduct(id);
        if (productRepository.existsByProductCodeAndStatusAndIdNot(request.getProductCode(), ACTIVE, id)) {
            throw new AppException(ErrorCode.PRODUCT_CODE_DUPLICATE, request.getProductCode());
        }
        Map<Long, Category> categories = loadActiveCategories(request.getCategoryIds());
        productMapper.updateEntity(product, request);
        product.setStatus(ACTIVE);
        reconcileCategoryLinks(product, categories);
        if (hasFiles(request.getImages())) {
            softDeleteImages(id);
            saveImages(product, request.getImages());
        }
        productRepository.save(product);
        List<ProductImage> images = productImageRepository.findByProductIdAndStatus(id, ACTIVE);
        List<ProductCategory> links = productCategoryRepository.findByProductIdAndStatusAndCategoryStatus(id, ACTIVE, ACTIVE);
        return toResponse(product, images, links);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Product product = getActiveProduct(id);
        product.setStatus(DELETED);
        product.setModifiedDate(LocalDateTime.now());
        softDeleteCategoryLinks(id);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    @Override
    public ProductResponse detail(Long id) {
        Product product = getActiveProduct(id);
        List<ProductImage> images = productImageRepository.findByProductIdAndStatus(id, ACTIVE);
        List<ProductCategory> links = productCategoryRepository.findByProductIdAndStatusAndCategoryStatus(id, ACTIVE, ACTIVE);
        return toResponse(product, images, links);
    }

    @Transactional(readOnly = true)
    @Override
    public PageResponse<ProductResponse> search(ProductSearchRequest request) {
        validatePagination(request);
        validateDateRange(request);
        Page<Product> page = productRepository.search(
                request.getName(),
                request.getProductCode(),
                request.getCategoryId(),
                fromDateTime(request),
                toDateTime(request),
                ACTIVE,
                PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC, "createdDate"))
        );
        Map<Long, List<ProductImage>> imagesByProductId = imagesByProductId(page.getContent());
        Map<Long, List<ProductCategory>> linksByProductId = linksByProductId(page.getContent());
        List<ProductResponse> data = page.getContent().stream()
                .map(product -> toResponse(
                        product,
                        imagesByProductId.getOrDefault(product.getId(), List.of()),
                        linksByProductId.getOrDefault(product.getId(), List.of())
                ))
                .toList();
        return new PageResponse<>(data, new PaginationResponse(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        ));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductResponse> exportData(ProductSearchRequest request) {
        validateDateRange(request);
        List<Product> products = productRepository.searchForExport(
                request.getName(),
                request.getProductCode(),
                request.getCategoryId(),
                fromDateTime(request),
                toDateTime(request),
                ACTIVE
        );
        Map<Long, List<ProductImage>> imagesByProductId = imagesByProductId(products);
        Map<Long, List<ProductCategory>> linksByProductId = linksByProductId(products);
        return products.stream()
                .map(product -> toResponse(
                        product,
                        imagesByProductId.getOrDefault(product.getId(), List.of()),
                        linksByProductId.getOrDefault(product.getId(), List.of())
                ))
                .toList();
    }

    private Product getActiveProduct(Long id) {
        return productRepository.findByIdAndStatus(id, ACTIVE)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND, id));
    }

    private void validateDateRange(ProductSearchRequest request) {
        if (request.getCreatedFrom() != null
                && request.getCreatedTo() != null
                && request.getCreatedTo().isBefore(request.getCreatedFrom())) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }
    }




    private void validatePagination(ProductSearchRequest request) {
        if (request.getPage() < 0) {
            throw new AppException(ErrorCode.PAGE_INVALID);
        }
        if (request.getSize() <= 0) {
            throw new AppException(ErrorCode.SIZE_INVALID);
        }
    }



    private LocalDateTime fromDateTime(ProductSearchRequest request) {
        return request.getCreatedFrom() == null ? null : request.getCreatedFrom().atStartOfDay();
    }

    private LocalDateTime toDateTime(ProductSearchRequest request) {
        return request.getCreatedTo() == null ? null : request.getCreatedTo().plusDays(1).atStartOfDay();
    }

    private Map<Long, Category> loadActiveCategories(List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            throw new AppException(ErrorCode.CATEGORY_IDS_REQUIRED);
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(categoryIds);
        List<Category> categories = categoryRepository.findByIdInAndStatus(uniqueIds, ACTIVE);
        if (categories.size() != uniqueIds.size()) {
            throw new AppException(ErrorCode.CATEGORY_IDS_INVALID);
        }
        return categories.stream().collect(Collectors.toMap(Category::getId, Function.identity()));
    }

    private void saveCategoryLinks(Product product, Collection<Category> categories) {
        for (Category category : categories) {
            ProductCategory link = new ProductCategory();
            link.setProduct(product);
            link.setCategory(category);
            link.setStatus(ACTIVE);
            productCategoryRepository.save(link);
        }
    }

    private void reconcileCategoryLinks(Product product, Map<Long, Category> selectedCategories) {
        List<ProductCategory> existingLinks = productCategoryRepository.findByProductId(product.getId());
        Set<Long> selectedIds = selectedCategories.keySet();
        Set<Long> existingCategoryIds = new HashSet<>();
        for (ProductCategory link : existingLinks) {
            Long categoryId = link.getCategory().getId();
            existingCategoryIds.add(categoryId);
            if (selectedIds.contains(categoryId)) {
                link.setStatus(ACTIVE);
            } else {
                link.setStatus(DELETED);
            }
            link.setModifiedDate(LocalDateTime.now());
        }
        productCategoryRepository.saveAll(existingLinks);

        for (Long categoryId : selectedIds) {
            if (!existingCategoryIds.contains(categoryId)) {
                ProductCategory link = new ProductCategory();
                link.setProduct(product);
                link.setCategory(selectedCategories.get(categoryId));
                link.setStatus(ACTIVE);
                productCategoryRepository.save(link);
            }
        }
    }

    private void saveImages(Product product, List<MultipartFile> files) {
        if (!hasFiles(files)) {
            return;
        }
        for (MultipartFile file : files) {
            FileStorageService.StoredFile storedFile = fileStorageService.store(file, FileStorageService.PRODUCT_FOLDER);
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setName(storedFile.getName());
            image.setUuid(storedFile.getUuid());
            image.setUrl(storedFile.getUrl());
            image.setPath(storedFile.getPath());
            image.setStatus(ACTIVE);
            productImageRepository.save(image);
        }
    }

    private void softDeleteImages(Long productId) {
        List<ProductImage> images = productImageRepository.findByProductIdAndStatus(productId, ACTIVE);
        images.forEach(image -> {
            image.setStatus(DELETED);
            image.setModifiedDate(LocalDateTime.now());
        });
        productImageRepository.saveAll(images);
    }

    private void softDeleteCategoryLinks(Long productId) {
        List<ProductCategory> links = productCategoryRepository.findByProductIdAndStatus(productId, ACTIVE);
        links.forEach(link -> {
            link.setStatus(DELETED);
            link.setModifiedDate(LocalDateTime.now());
        });
        productCategoryRepository.saveAll(links);
    }

    private boolean hasFiles(List<MultipartFile> files) {
        return files != null && files.stream().anyMatch(file -> file != null && !file.isEmpty());
    }

    private Map<Long, List<ProductImage>> imagesByProductId(Collection<Product> products) {
        List<Long> ids = products.stream().map(Product::getId).toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return productImageRepository.findByProductIdInAndStatus(ids, ACTIVE).stream()
                .collect(Collectors.groupingBy(image -> image.getProduct().getId()));
    }

    private Map<Long, List<ProductCategory>> linksByProductId(Collection<Product> products) {
        List<Long> ids = products.stream().map(Product::getId).toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return productCategoryRepository.findByProductIdInAndStatusAndCategoryStatus(ids, ACTIVE, ACTIVE).stream()
                .collect(Collectors.groupingBy(link -> link.getProduct().getId()));
    }

    private ProductResponse toResponse(Product product, List<ProductImage> images, List<ProductCategory> links) {
        String categories = links.stream()
                .map(link -> link.getCategory().getName())
                .distinct()
                .collect(Collectors.joining(", "));
        return productMapper.toResponse(product, categories, productMapper.toImageResponses(images));
    }
}
