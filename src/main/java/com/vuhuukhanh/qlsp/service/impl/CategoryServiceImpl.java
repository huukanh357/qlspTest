package com.vuhuukhanh.qlsp.service.impl;

import com.vuhuukhanh.qlsp.dto.category.CategoryRequest;
import com.vuhuukhanh.qlsp.dto.category.CategoryResponse;
import com.vuhuukhanh.qlsp.dto.category.CategorySearchRequest;
import com.vuhuukhanh.qlsp.dto.common.IdResponse;
import com.vuhuukhanh.qlsp.dto.common.PageResponse;
import com.vuhuukhanh.qlsp.dto.common.PaginationResponse;
import com.vuhuukhanh.qlsp.exception.AppException;
import com.vuhuukhanh.qlsp.exception.ErrorCode;
import com.vuhuukhanh.qlsp.mapper.CategoryMapper;
import com.vuhuukhanh.qlsp.model.Category;
import com.vuhuukhanh.qlsp.model.CategoryImage;
import com.vuhuukhanh.qlsp.model.ProductCategory;
import com.vuhuukhanh.qlsp.repository.CategoryImageRepository;
import com.vuhuukhanh.qlsp.repository.CategoryRepository;
import com.vuhuukhanh.qlsp.repository.ProductCategoryRepository;
import com.vuhuukhanh.qlsp.service.CategoryService;
import com.vuhuukhanh.qlsp.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private static final Integer ACTIVE = 1;
    private static final Integer DELETED = 0;

    private final CategoryRepository categoryRepository;
    private final CategoryImageRepository categoryImageRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final FileStorageService fileStorageService;
    private final CategoryMapper categoryMapper;

    @Transactional
    @Override
    public IdResponse create(CategoryRequest request) {
        if (categoryRepository.existsByCategoryCodeAndStatus(request.getCategoryCode(), ACTIVE)) {
            throw new AppException(ErrorCode.CATEGORY_CODE_DUPLICATE, request.getCategoryCode());
        }
        Category category = categoryMapper.toEntity(request);
        category.setStatus(ACTIVE);
        Category saved = categoryRepository.save(category);
        saveImages(saved, request.getImages());
        return new IdResponse(saved.getId());
    }

    @Transactional
    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getActiveCategory(id);
        if (categoryRepository.existsByCategoryCodeAndStatusAndIdNot(request.getCategoryCode(), ACTIVE, id)) {
            throw new AppException(ErrorCode.CATEGORY_CODE_DUPLICATE, request.getCategoryCode());
        }
        categoryMapper.updateEntity(category, request);
        category.setStatus(ACTIVE);
        if (hasFiles(request.getImages())) {
            softDeleteImages(id);
            saveImages(category, request.getImages());
        }
        categoryRepository.save(category);
        return toResponse(category, categoryImageRepository.findByCategoryIdAndStatus(id, ACTIVE));
    }

    @Transactional
    @Override
    public CategoryResponse update(CategoryRequest request) {
        if (request.getId() == null) {
            throw new AppException(ErrorCode.ID_REQUIRED);
        }
        return update(request.getId(), request);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Category category = getActiveCategory(id);
        category.setStatus(DELETED);
        category.setModifiedDate(LocalDateTime.now());
        softDeleteProductCategoryLinks(id);
        categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    @Override
    public CategoryResponse detail(Long id) {
        Category category = getActiveCategory(id);
        return toResponse(category, categoryImageRepository.findByCategoryIdAndStatus(id, ACTIVE));
    }

    @Transactional(readOnly = true)
    @Override
    public PageResponse<CategoryResponse> search(CategorySearchRequest request) {
        validatePagination(request);
        validateDateRange(request);
        Page<Category> page = categoryRepository.search(
                request.getName(),
                request.getCategoryCode(),
                fromDateTime(request),
                toDateTime(request),
                ACTIVE,
                PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC, "createdDate"))
        );
        Map<Long, List<CategoryImage>> imagesByCategoryId = imagesByCategoryId(page.getContent());
        List<CategoryResponse> data = page.getContent().stream()
                .map(category -> toResponse(category, imagesByCategoryId.getOrDefault(category.getId(), List.of())))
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
    public List<CategoryResponse> exportData(CategorySearchRequest request) {
        validateDateRange(request);
        List<Category> categories = categoryRepository.searchForExport(
                request.getName(),
                request.getCategoryCode(),
                fromDateTime(request),
                toDateTime(request),
                ACTIVE
        );
        Map<Long, List<CategoryImage>> imagesByCategoryId = imagesByCategoryId(categories);
        return categories.stream()
                .map(category -> toResponse(category, imagesByCategoryId.getOrDefault(category.getId(), List.of())))
                .toList();
    }

    private Category getActiveCategory(Long id) {
        return categoryRepository.findByIdAndStatus(id, ACTIVE)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND, id));
    }

    private void validateDateRange(CategorySearchRequest request) {
        if (request.getCreatedFrom() != null
                && request.getCreatedTo() != null
                && request.getCreatedTo().isBefore(request.getCreatedFrom())) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }
    }

    private void validatePagination(CategorySearchRequest request) {
        if (request.getPage() < 0) {
            throw new AppException(ErrorCode.PAGE_INVALID);
        }
        if (request.getSize() <= 0) {
            throw new AppException(ErrorCode.SIZE_INVALID);
        }
    }

    private LocalDateTime fromDateTime(CategorySearchRequest request) {
        return request.getCreatedFrom() == null ? null : request.getCreatedFrom().atStartOfDay();
    }

    private LocalDateTime toDateTime(CategorySearchRequest request) {
        return request.getCreatedTo() == null ? null : request.getCreatedTo().plusDays(1).atStartOfDay();
    }

    private void saveImages(Category category, List<MultipartFile> files) {
        if (!hasFiles(files)) {
            return;
        }
        for (MultipartFile file : files) {
            FileStorageService.StoredFile storedFile = fileStorageService.store(file, FileStorageService.CATEGORY_FOLDER);
            CategoryImage image = new CategoryImage();
            image.setCategory(category);
            image.setName(storedFile.getName());
            image.setUuid(storedFile.getUuid());
            image.setUrl(storedFile.getUrl());
            image.setPath(storedFile.getPath());
            image.setStatus(ACTIVE);
            categoryImageRepository.save(image);
        }
    }

    private void softDeleteImages(Long categoryId) {
        List<CategoryImage> images = categoryImageRepository.findByCategoryIdAndStatus(categoryId, ACTIVE);
        images.forEach(image -> {
            image.setStatus(DELETED);
            image.setModifiedDate(LocalDateTime.now());
        });
        categoryImageRepository.saveAll(images);
    }

    private void softDeleteProductCategoryLinks(Long categoryId) {
        List<ProductCategory> links = productCategoryRepository.findByCategoryIdAndStatus(categoryId, ACTIVE);
        links.forEach(link -> {
            link.setStatus(DELETED);
            link.setModifiedDate(LocalDateTime.now());
        });
        productCategoryRepository.saveAll(links);
    }

    private boolean hasFiles(List<MultipartFile> files) {
        return files != null && files.stream().anyMatch(file -> file != null && !file.isEmpty());
    }

    private Map<Long, List<CategoryImage>> imagesByCategoryId(Collection<Category> categories) {
        List<Long> ids = categories.stream().map(Category::getId).toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return categoryImageRepository.findByCategoryIdInAndStatus(ids, ACTIVE).stream()
                .collect(Collectors.groupingBy(image -> image.getCategory().getId()));
    }

    private CategoryResponse toResponse(Category category, List<CategoryImage> images) {
        return categoryMapper.toResponse(category, categoryMapper.toImageResponses(images));
    }
}
