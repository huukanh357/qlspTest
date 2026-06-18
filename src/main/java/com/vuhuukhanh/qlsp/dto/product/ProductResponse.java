package com.vuhuukhanh.qlsp.dto.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vuhuukhanh.qlsp.dto.image.ImageResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;

    @JsonProperty("product_code")
    private String productCode;

    private String description;
    private Double price;
    private Long quantity;
    private Integer status;
    private String categories;
    private List<ImageResponse> images;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
    private String createdBy;
    private String modifiedBy;
}
