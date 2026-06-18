package com.vuhuukhanh.qlsp.dto.category;

import jakarta.validation.constraints.NotBlank;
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
public class CategoryRequest {

    private Long id;

    @NotBlank(message = "{validation.category.name.required}")
    @Size(max = 100, message = "{validation.category.name.size}")
    private String name;

    @NotBlank(message = "{validation.category.code.required}")
    @Size(max = 50, message = "{validation.category.code.size}")
    private String categoryCode;

    @Size(max = 200, message = "{validation.category.description.size}")
    private String description;

    private List<MultipartFile> images = new ArrayList<>();

    public void setName(String name) {
        this.name = trim(name);
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = trim(categoryCode);
    }

    public void setCategory_code(String categoryCode) {
        setCategoryCode(categoryCode);
    }

    public void setDescription(String description) {
        this.description = trim(description);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
