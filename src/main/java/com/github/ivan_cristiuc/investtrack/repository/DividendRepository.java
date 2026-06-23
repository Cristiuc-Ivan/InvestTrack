package com.github.ivan_cristiuc.investtrack.repository;

import com.github.ivan_cristiuc.investtrack.entity.Dividend;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DividendRepository extends JpaRepository<Dividend, Long> {

    List<Dividend> findByAssetId(Long assetId);

    List<Dividend> findByPaymentDateBetween(LocalDate from, LocalDate to);

    List<Dividend> findByPaymentDateGreaterThanEqual(LocalDate from);

    List<Dividend> findByPaymentDateLessThanEqual(LocalDate to);
}
