package com.mymoney.expensive.dto;

import com.mymoney.expensive.constant.ExpensiveCategoryType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpensiveCategoryResponse {
    
    private Integer id;
    private String categoryName;
    private String description;
    private String userId;
    private ExpensiveCategoryType categoryType;
}
