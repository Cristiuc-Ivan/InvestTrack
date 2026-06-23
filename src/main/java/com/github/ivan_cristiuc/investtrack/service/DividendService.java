package com.github.ivan_cristiuc.investtrack.service;

import com.github.ivan_cristiuc.investtrack.dto.request.CreateDividendRequest;
import com.github.ivan_cristiuc.investtrack.dto.response.DividendResponse;
import com.github.ivan_cristiuc.investtrack.entity.Asset;
import com.github.ivan_cristiuc.investtrack.entity.Dividend;
import com.github.ivan_cristiuc.investtrack.exceptions.AssetNotFoundException;
import com.github.ivan_cristiuc.investtrack.repository.AssetRepository;
import com.github.ivan_cristiuc.investtrack.repository.DividendRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DividendService {

    private final DividendRepository dividendRepository;
    private final AssetRepository assetRepository;

    public DividendService(DividendRepository dividendRepository, AssetRepository assetRepository) {
        this.dividendRepository = dividendRepository;
        this.assetRepository = assetRepository;
    }

    public DividendResponse createDividend (CreateDividendRequest request) {
        Dividend dividend = new Dividend();

        dividend.setAsset(findAssetById(request.getAssetId()));
        dividend.setAmount(request.getAmount());
        dividend.setCreatedAt(LocalDateTime.now());
        dividend.setPaymentDate(request.getPaymentDate());

        Dividend savedDividend = dividendRepository.save(dividend);
        return toDividendResponse(savedDividend);
    }

    public List<DividendResponse> getAllDividends() {
        return dividendRepository.findAll().stream().map(this::toDividendResponse).toList();
    }

    public List<DividendResponse> getDividends(LocalDate from, LocalDate to) {
        List<Dividend> dividends;

        if (from != null && to != null) {
            dividends = dividendRepository.findByPaymentDateBetween(from, to);
        } else if (from != null) {
            dividends = dividendRepository.findByPaymentDateGreaterThanEqual(from);
        } else if (to != null) {
            dividends = dividendRepository.findByPaymentDateLessThanEqual(to);
        } else {
            dividends = dividendRepository.findAll();
        }

        return dividends.stream().map(this::toDividendResponse).toList();
    }

    public List<DividendResponse> getDividendsByAssetId(Long assetId) {
        findAssetById(assetId);

        return dividendRepository.findByAssetId(assetId).stream().map(this::toDividendResponse).toList();
    }

    private Asset findAssetById(Long assetId) {
        return assetRepository.findById(assetId)
                .orElseThrow(() -> new AssetNotFoundException(assetId));
    }

    private DividendResponse toDividendResponse(Dividend dividend) {
        DividendResponse response = new DividendResponse();

        response.setId(dividend.getId());
        response.setAssetId(dividend.getAsset().getId());
        response.setAmount(dividend.getAmount());
        response.setCreatedAt(dividend.getCreatedAt());
        response.setPaymentDate(dividend.getPaymentDate());
        response.setTicker(dividend.getAsset().getTicker());

        return response;
    }
}
