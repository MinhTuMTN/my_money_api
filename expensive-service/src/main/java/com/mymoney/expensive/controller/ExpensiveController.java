package com.mymoney.expensive.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mymoney.common.dto.GeneralResponse;
import com.mymoney.common.dto.PaginationResponse;
import com.mymoney.expensive.dto.ExpensiveRequest;
import com.mymoney.expensive.dto.ExpensiveResponse;
import com.mymoney.expensive.service.ExpensiveService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;



@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/expensives")
public class ExpensiveController {
    
    private final ExpensiveService expensiveService;

    @PostMapping
    public GeneralResponse createExpensive(@RequestBody @Valid ExpensiveRequest request) {
        ExpensiveResponse expensiveResponse = expensiveService.createExpensive(request);
        return GeneralResponse.builder()
            .message("Create expensive successfully")
            .data(expensiveResponse)
            .build();
    }

    @GetMapping
    public GeneralResponse getExpensives(
        @RequestParam(required = false, defaultValue = "0") Integer page,
        @RequestParam(required = false, defaultValue = "10") Integer size,
        @RequestParam(required = false, defaultValue = "") Integer categoryId,
        @RequestParam(required = false, defaultValue = "expensiveDate") String sortBy,
        @RequestParam(required = false, defaultValue = "desc") String sortOrder
    ) {
        PaginationResponse data = expensiveService.getExpensives(page, size, categoryId, sortBy, sortOrder);
        return GeneralResponse.builder()
            .message("Get expensive successfully")
            .data(data)
            .build();
    }
    

    @DeleteMapping("/{id}")
    public GeneralResponse deleteExpensive(@PathVariable String id) {
        return GeneralResponse.builder()
            .message("Delete expensive successfully")
            .data(expensiveService.deleteExpensive(id))
            .build();
    }

    @PutMapping("/{id}")
    public GeneralResponse updateExpensive(@PathVariable String id, @RequestBody ExpensiveRequest request) {
        return GeneralResponse.builder()
            .message("Update expensive successfully")
            .data(expensiveService.updateExpensive(id, request))
            .build();
    }
}
