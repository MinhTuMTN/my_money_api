package com.mymoney.expensive.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mymoney.expensive.constant.ExpensiveCategoryType;
import com.mymoney.expensive.entity.ExpensiveCategory;

@Repository
public interface ExpensiveCategoryRepository extends JpaRepository<ExpensiveCategory, Integer> {
    
    @Query(
        "SELECT ec " + 
        "FROM ExpensiveCategory ec " + 
        "WHERE " +
        "   (ec.userId = :userId OR ec.categoryType = :categoryType) " + 
        "   and deletedAt IS NULL"
    )
    List<ExpensiveCategory> findByUserIdOrCategoryTypeEquals(
        @Param("userId") String userId, 
        @Param("categoryType") ExpensiveCategoryType categoryType
    );

    Optional<ExpensiveCategory> findByIdAndDeletedAtIsNull(Integer id);
}
