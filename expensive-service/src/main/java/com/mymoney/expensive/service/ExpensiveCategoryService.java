package com.mymoney.expensive.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mymoney.expensive.constant.ExpensiveCategoryType;
import com.mymoney.expensive.dto.ExpensiveCategoryRequest;
import com.mymoney.expensive.dto.ExpensiveCategoryResponse;
import com.mymoney.expensive.entity.ExpensiveCategory;
import com.mymoney.expensive.mapper.ExpensiveCategoryMapper;
import com.mymoney.expensive.repository.ExpensiveCategoryRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ExpensiveCategoryService {

    private final ExpensiveCategoryRepository expensiveCategoryRepository;
    private final ExpensiveCategoryMapper expensiveCategoryMapper;

    public ExpensiveCategoryResponse createExpensiveCategory(ExpensiveCategoryRequest request) {
        ExpensiveCategory expensiveCategory = expensiveCategoryMapper.toExpensiveCategory(request);
        expensiveCategory.setUserId(SecurityContextHolder.getContext().getAuthentication().getName());
        expensiveCategory.setCategoryType(ExpensiveCategoryType.CUSTOM);

        expensiveCategoryRepository.save(expensiveCategory);
        return expensiveCategoryMapper.toExpensiveCategoryResponse(expensiveCategory);
    }

    public List<ExpensiveCategoryResponse> getExpensiveCategories() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        return expensiveCategoryRepository
                .findByUserIdOrCategoryTypeEquals(userId, ExpensiveCategoryType.DEFAULT)
                .stream()
                .map(expensiveCategoryMapper::toExpensiveCategoryResponse)
                .toList();
    }
}
