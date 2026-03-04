package com.mymoney.common.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginationResponse {
    
    private int page;
    private int size;
    private int totalPages;
    private long totalElements;
    private List<?> items;
}
