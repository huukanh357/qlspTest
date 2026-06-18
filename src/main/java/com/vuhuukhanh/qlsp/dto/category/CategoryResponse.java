package com.vuhuukhanh.qlsp.dto.category;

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
public class CategoryResponse {

    private Long id;
    private String name;

    @JsonProperty("category_code")
    private String categoryCode;

    private String description;
    private Integer status;
    private List<ImageResponse> images;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
    private String createdBy;
    private String modifiedBy;
}
