package com.github.ivan_cristiuc.investtrack.service;

import com.github.ivan_cristiuc.investtrack.dto.request.CreateTransactionRequest;
import com.github.ivan_cristiuc.investtrack.dto.response.TransactionResponse;
import com.github.ivan_cristiuc.investtrack.entity.Asset;
import com.github.ivan_cristiuc.investtrack.entity.Transaction;
import com.github.ivan_cristiuc.investtrack.enums.TransactionType;
import com.github.ivan_cristiuc.investtrack.exceptions.AssetNotFoundException;
import com.github.ivan_cristiuc.investtrack.exceptions.InvalidTransactionException;
import com.github.ivan_cristiuc.investtrack.repository.AssetRepository;
import com.github.ivan_cristiuc.investtrack.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AssetRepository assetRepository;

    public TransactionService(TransactionRepository transactionRepository, AssetRepository assetRepository) {
        this.transactionRepository = transactionRepository;
        this.assetRepository = assetRepository;
    }

    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        Transaction transaction = new Transaction();
        Asset asset = findAssetById(request.getAssetId());

        if (request.getTransactionType() == TransactionType.SELL) {
            validateSellQuantity(asset.getId(), request.getQuantity());
        }

        transaction.setAsset(asset);
        transaction.setTransactionType(request.getTransactionType());
        transaction.setQuantity(request.getQuantity());
        transaction.setPrice(request.getPrice());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setCreatedAt(LocalDateTime.now());

        Transaction savedTransaction = transactionRepository.save(transaction);

        return toTransactionResponse(savedTransaction);
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream().map(this::toTransactionResponse).toList();
    }

    public List<TransactionResponse> getTransactions(LocalDate from, LocalDate to) {
        List<Transaction> transactions;

        if (from != null && to != null) {
            transactions = transactionRepository.findByTransactionDateBetween(from, to);
        } else if (from != null) {
            transactions = transactionRepository.findByTransactionDateGreaterThanEqual(from);
        } else if (to != null) {
            transactions = transactionRepository.findByTransactionDateLessThanEqual(to);
        } else {
            transactions = transactionRepository.findAll();
        }

        return transactions.stream().map(this::toTransactionResponse).toList();
    }

    public List<TransactionResponse> getTransactionsByAssetId(Long assetId) {
        findAssetById(assetId);

        return transactionRepository.findByAssetId(assetId).stream().map(this::toTransactionResponse).toList();
    }

    private Asset findAssetById(Long assetId) {
        return assetRepository.findById(assetId)
                .orElseThrow(() -> new AssetNotFoundException(assetId));
    }

    private void validateSellQuantity(Long assetId, BigDecimal requestedQuantity) {
        BigDecimal availableQuantity = calculateAvailableQuantity(assetId);

        if (availableQuantity.compareTo(requestedQuantity) < 0) {
            throw new InvalidTransactionException(
                    "Not enough quantity to sell. Available: " + availableQuantity + ", requested: " + requestedQuantity
            );
        }
    }

    private BigDecimal calculateAvailableQuantity(Long assetId) {
        return transactionRepository.findByAssetId(assetId)
                .stream()
                .map(transaction -> {
                    if (transaction.getTransactionType() == TransactionType.BUY) {
                        return transaction.getQuantity();
                    }

                    return transaction.getQuantity().negate();
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setAssetId(transaction.getAsset().getId());
        response.setTicker(transaction.getAsset().getTicker());
        response.setTransactionType(transaction.getTransactionType());
        response.setQuantity(transaction.getQuantity());
        response.setPrice(transaction.getPrice());
        response.setTransactionDate(transaction.getTransactionDate());
        response.setCreatedAt(transaction.getCreatedAt());
        return response;
    }
}
