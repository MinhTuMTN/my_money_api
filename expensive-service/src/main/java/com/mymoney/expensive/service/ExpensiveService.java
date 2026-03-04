package com.mymoney.expensive.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mymoney.common.dto.PaginationResponse;
import com.mymoney.common.exception.MyMoneyErrorCode;
import com.mymoney.common.exception.MyMoneyException;
import com.mymoney.expensive.dto.ExpensiveRequest;
import com.mymoney.expensive.dto.ExpensiveResponse;
import com.mymoney.expensive.entity.Expensive;
import com.mymoney.expensive.entity.ExpensiveCategory;
import com.mymoney.expensive.mapper.ExpensiveMapper;
import com.mymoney.expensive.repository.ExpensiveCategoryRepository;
import com.mymoney.expensive.repository.ExpensiveRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ExpensiveService {

    private final ExpensiveRepository expensiveRepository;
    private final ExpensiveCategoryRepository expensiveCategoryRepository;
    private final ExpensiveMapper expensiveMapper;

    public ExpensiveResponse createExpensive(ExpensiveRequest request) {
        ExpensiveCategory expensiveCategory = expensiveCategoryRepository
                .findByIdAndDeletedAtIsNull(request.getCategoryId())
                .orElseThrow(() -> new MyMoneyException(MyMoneyErrorCode.EXPENSIVE_CATEGORY_NOT_FOUND));

        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (expensiveCategory.getUserId() != null && !expensiveCategory.getUserId().equals(userId)) {
            throw new MyMoneyException(MyMoneyErrorCode.EXPENSIVE_CATEGORY_NOT_FOUND);
        }

        Expensive expensive = expensiveMapper.toExpensive(request);
        expensive.setUserId(userId);
        expensive.setExpensiveCategory(expensiveCategory);
        expensiveRepository.save(expensive);

        ExpensiveResponse expensiveResponse = expensiveMapper.toExpensiveResponse(expensive);
        expensiveResponse.setCategoryName(expensiveCategory.getCategoryName());

        return expensiveResponse;
    }

    public PaginationResponse getExpensives(int page, int size, Integer categoryId, String sortBy, String sortOrder) {
        Sort.Order ordered = new Sort.Order(getSortDirection(sortOrder), sortBy);
        Pageable pageable = PageRequest.of(page, size, Sort.by(ordered));
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        Page<Expensive> expensivePage = expensiveRepository.findExpensiveList(userId, categoryId, pageable);
        List<ExpensiveResponse> content = expensivePage.getContent()
                .stream()
                .map(expensiveMapper::toExpensiveResponse)
                .toList();

        return PaginationResponse.builder()
                .page(page)
                .size(size)
                .totalPages(expensivePage.getTotalPages())
                .totalElements(expensivePage.getTotalElements())
                .items(content)
                .build();
    }

    public boolean deleteExpensive(String id) {
        Expensive expensive = findExpensiveByIdAndUserId(id);        
        expensiveRepository.delete(expensive);
        return true;
    }

    public ExpensiveResponse updateExpensive(String id, ExpensiveRequest request) {
        Expensive expensive = findExpensiveByIdAndUserId(id);

        expensive.setNote(request.getNote());
        expensive.setAmount(request.getAmount());
        expensive.setExpensiveDate(request.getExpensiveDate());
        if (request.getCategoryId() != expensive.getCategoryId()) {
            ExpensiveCategory expensiveCategory = expensiveCategoryRepository
                .findByIdAndDeletedAtIsNull(request.getCategoryId())
                .orElseThrow(() -> new MyMoneyException(MyMoneyErrorCode.EXPENSIVE_CATEGORY_NOT_FOUND));
            
            expensive.setExpensiveCategory(expensiveCategory);
        }

        expensiveRepository.save(expensive);
        return expensiveMapper.toExpensiveResponse(expensive);
    }

    private Expensive findExpensiveByIdAndUserId(String id) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        return expensiveRepository.findByIdAndUserIdAndDeletedAtIsNull(id, userId)
            .orElseThrow(() -> new MyMoneyException(MyMoneyErrorCode.EXPENSIVE_NOT_FOUND));
    }

    private Direction getSortDirection(String sortOrder) {
        return sortOrder.trim().toLowerCase().equals("asc")
                ? Direction.ASC
                : Direction.DESC;
    }
}
