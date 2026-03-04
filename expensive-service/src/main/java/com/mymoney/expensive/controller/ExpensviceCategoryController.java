package com.mymoney.expensive.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mymoney.common.dto.GeneralResponse;
import com.mymoney.expensive.dto.ExpensiveCategoryRequest;
import com.mymoney.expensive.service.ExpensiveCategoryService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;


@RestController
@RequestMapping("/expensive-categories")
@AllArgsConstructor
public class ExpensviceCategoryController {

    private final ExpensiveCategoryService expensiveCategoryService;


    @GetMapping
    public GeneralResponse getCategories() {        
        return GeneralResponse.builder()
            .message("Get expensive categories successfully")
            .data(expensiveCategoryService.getExpensiveCategories())
            .build();
    }

    @PostMapping
    public GeneralResponse createCategory(@RequestBody @Valid ExpensiveCategoryRequest request) {
        return GeneralResponse.builder()
            .message("Create expensive category successfully")
            .data(expensiveCategoryService.createExpensiveCategory(request))
            .build();    
    }
    
}
