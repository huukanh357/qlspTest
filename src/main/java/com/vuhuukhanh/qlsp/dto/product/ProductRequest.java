package com.vuhuukhanh.qlsp.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ProductRequest {

    @NotBlank(message = "{validation.product.name.required}")
    @Size(max = 200, message = "{validation.product.name.size}")
    private String name;

    @NotBlank(message = "{validation.product.code.required}")
    @Size(max = 50, message = "{validation.product.code.size}")
    private String productCode;

    @Size(max = 200, message = "{validation.product.description.size}")
    private String description;

    @NotNull(message = "{validation.product.price.required}")
    @Min(value = 0, message = "{validation.product.price.min}")
    private Double price;

    @NotNull(message = "{validation.product.quantity.required}")
    @Min(value = 0, message = "{validation.product.quantity.min}")
    private Long quantity;

    @NotEmpty(message = "{validation.product.category_ids.required}")
    private List<Long> categoryIds = new ArrayList<>();

    private List<MultipartFile> images = new ArrayList<>();

    public void setName(String name) {
        this.name = trim(name);
    }

    public void setProductCode(String productCode) {
        this.productCode = trim(productCode);
    }

    public void setProduct_code(String productCode) {
        setProductCode(productCode);
    }

    public void setDescription(String description) {
        this.description = trim(description);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
