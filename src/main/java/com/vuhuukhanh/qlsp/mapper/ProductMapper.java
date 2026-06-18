package com.vuhuukhanh.qlsp.mapper;

import com.vuhuukhanh.qlsp.dto.image.ImageResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductRequest;
import com.vuhuukhanh.qlsp.dto.product.ProductResponse;
import com.vuhuukhanh.qlsp.model.Product;
import com.vuhuukhanh.qlsp.model.ProductImage;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "productCategories", ignore = true)
    Product toEntity(ProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "modifiedDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "productCategories", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Product product, ProductRequest request);

    @Mapping(target = "categories", source = "categories")
    @Mapping(target = "images", source = "images")
    ProductResponse toResponse(Product product, String categories, List<ImageResponse> images);

    ImageResponse toImageResponse(ProductImage image);

    List<ImageResponse> toImageResponses(List<ProductImage> images);
}
