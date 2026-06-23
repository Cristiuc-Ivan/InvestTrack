package com.github.ivan_cristiuc.investtrack.repository;

import com.github.ivan_cristiuc.investtrack.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAssetId(Long assetId);

    List<Transaction> findByTransactionDateBetween(LocalDate from, LocalDate to);

    List<Transaction> findByTransactionDateGreaterThanEqual(LocalDate from);

    List<Transaction> findByTransactionDateLessThanEqual(LocalDate to);
}
