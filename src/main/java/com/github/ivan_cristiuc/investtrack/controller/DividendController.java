package com.github.ivan_cristiuc.investtrack.controller;

import com.github.ivan_cristiuc.investtrack.dto.request.CreateDividendRequest;
import com.github.ivan_cristiuc.investtrack.dto.response.DividendResponse;
import com.github.ivan_cristiuc.investtrack.service.DividendService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
public class DividendController {

    private final DividendService dividendService;

    public DividendController(DividendService dividendService) {
        this.dividendService = dividendService;
    }

    @PostMapping("/api/dividends")
    public DividendResponse createDividend (@Valid @RequestBody CreateDividendRequest request) {
        return dividendService.createDividend(request);
    }

    @GetMapping("/api/dividends")
    public List<DividendResponse> getDividends(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return dividendService.getDividends(from, to);
    }

    @GetMapping("/api/assets/{assetId}/dividends")
    public List<DividendResponse> getDividendsByAssetId(@PathVariable Long assetId) {
        return dividendService.getDividendsByAssetId(assetId);
    }

}
