package com.github.ivan_cristiuc.investtrack.repository;

import com.github.ivan_cristiuc.investtrack.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    boolean existsByTicker(String ticker);
}
