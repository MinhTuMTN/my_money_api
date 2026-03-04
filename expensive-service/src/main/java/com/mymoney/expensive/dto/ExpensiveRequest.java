package com.mymoney.expensive.dto;

import java.util.Date;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExpensiveRequest {
    
    private String note;

    @NotNull(message = "Amount is required")
    @Min(value = 0, message = "Amount must be greater than or equal to 0")
    private Double amount;

    @NotNull(message = "Expensive date is required")
    private Date expensiveDate;

    @NotNull(message = "Category ID is required")
    private Integer categoryId;
}
