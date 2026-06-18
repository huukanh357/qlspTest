package com.vuhuukhanh.qlsp.mapper;

import com.vuhuukhanh.qlsp.dto.category.CategoryRequest;
import com.vuhuukhanh.qlsp.dto.category.CategoryResponse;
import com.vuhuukhanh.qlsp.dto.image.ImageResponse;
import com.vuhuukhanh.qlsp.model.Category;
import com.vuhuukhanh.qlsp.model.CategoryImage;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "productCategories", ignore = true)
    Category toEntity(CategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "productCategories", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Category category, CategoryRequest request);

    @Mapping(target = "images", source = "images")
    CategoryResponse toResponse(Category category, List<ImageResponse> images);

    ImageResponse toImageResponse(CategoryImage image);

    List<ImageResponse> toImageResponses(List<CategoryImage> images);
}
