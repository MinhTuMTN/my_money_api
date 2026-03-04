package com.mymoney.expensive.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.mymoney.expensive.dto.ExpensiveCategoryRequest;
import com.mymoney.expensive.dto.ExpensiveCategoryResponse;
import com.mymoney.expensive.entity.ExpensiveCategory;

@Mapper(componentModel = "spring")
public interface ExpensiveCategoryMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "categoryType", ignore = true)
    ExpensiveCategory toExpensiveCategory(ExpensiveCategoryRequest request);
    
    ExpensiveCategoryResponse toExpensiveCategoryResponse(ExpensiveCategory expensiveCategory);
}
