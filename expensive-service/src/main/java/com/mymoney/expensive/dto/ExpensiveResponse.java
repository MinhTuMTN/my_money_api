package com.mymoney.expensive.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpensiveResponse {
    
    private String id;
    private String note;
    private Double amount;
    private Date expensiveDate;
    private String userId;
    private Integer categoryId;
    private String categoryName;
    private Date createdAt;
    private Date updatedAt;
}
