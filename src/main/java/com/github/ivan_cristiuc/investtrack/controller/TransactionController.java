package com.github.ivan_cristiuc.investtrack.controller;

import com.github.ivan_cristiuc.investtrack.dto.request.CreateTransactionRequest;
import com.github.ivan_cristiuc.investtrack.dto.response.TransactionResponse;
import com.github.ivan_cristiuc.investtrack.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/api/transactions")
    public TransactionResponse createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.createTransaction(request);
    }

    @GetMapping("/api/transactions")
    public List<TransactionResponse> getTransactions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return transactionService.getTransactions(from, to);
    }

    @GetMapping("/api/assets/{assetId}/transactions")
    public List<TransactionResponse> getTransactionsByAssetId(@PathVariable Long assetId) {
        return  transactionService.getTransactionsByAssetId(assetId);
    }
}
