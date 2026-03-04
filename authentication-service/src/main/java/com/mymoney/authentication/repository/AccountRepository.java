package com.mymoney.authentication.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mymoney.authentication.entity.Account;


@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    Optional<Account> findByEmailAndDeletedAtIsNull(String email);
}
