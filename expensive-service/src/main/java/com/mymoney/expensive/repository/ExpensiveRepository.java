package com.mymoney.expensive.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mymoney.expensive.entity.Expensive;

@Repository
public interface ExpensiveRepository extends JpaRepository<Expensive, String> {
    
    @Query(
        value = "SELECT e " + 
                "FROM Expensive e " + 
                "   JOIN FETCH e.expensiveCategory ec " +
                "WHERE " +
                "   e.userId = :userId " + 
                "   AND (:categoryId IS NULL OR e.categoryId = :categoryId) " +
                "   AND e.deletedAt IS NULL ",
        countQuery =    "SELECT COUNT(e) FROM Expensive e " + 
                        "   JOIN ExpensiveCategory ec " +
                        "   ON e.categoryId = ec.id " +
                        "WHERE " +
                        "   e.userId = :userId " + 
                        "   AND (:categoryId IS NULL OR e.categoryId = :categoryId) " +
                        "   AND e.deletedAt IS NULL "
    )
    Page<Expensive> findExpensiveList(
        @Param("userId") String userId, 
        @Param("categoryId") Integer categoryId,
        Pageable pageable
    );

    Optional<Expensive> findByIdAndUserIdAndDeletedAtIsNull(String id, String userId);
}
