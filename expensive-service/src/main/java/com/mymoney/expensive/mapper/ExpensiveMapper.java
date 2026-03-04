package com.mymoney.expensive.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.mymoney.expensive.dto.ExpensiveRequest;
import com.mymoney.expensive.dto.ExpensiveResponse;
import com.mymoney.expensive.entity.Expensive;

@Mapper(componentModel = "spring")
public interface ExpensiveMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "expensiveCategory", ignore = true)
    Expensive toExpensive(ExpensiveRequest request);  
    
    @Mapping(target = "categoryName", source = "expensiveCategory.categoryName")
    ExpensiveResponse toExpensiveResponse(Expensive expensive);
}
