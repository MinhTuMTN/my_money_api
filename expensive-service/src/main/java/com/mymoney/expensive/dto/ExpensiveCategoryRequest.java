package com.mymoney.expensive.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExpensiveCategoryRequest {
    
    @NotBlank(message = "Expensive category name is required")
    private String categoryName;
    private String description;
}
