package com.github.ivan_cristiuc.investtrack.service;

import com.github.ivan_cristiuc.investtrack.dto.response.PortfolioPositionResponse;
import com.github.ivan_cristiuc.investtrack.entity.Asset;
import com.github.ivan_cristiuc.investtrack.entity.Dividend;
import com.github.ivan_cristiuc.investtrack.entity.Transaction;
import com.github.ivan_cristiuc.investtrack.enums.TransactionType;
import com.github.ivan_cristiuc.investtrack.repository.AssetRepository;
import com.github.ivan_cristiuc.investtrack.repository.DividendRepository;
import com.github.ivan_cristiuc.investtrack.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PortfolioService {

    private final AssetRepository assetRepository;
    private final TransactionRepository transactionRepository;
    private final DividendRepository dividendRepository;

    public PortfolioService(AssetRepository assetRepository, TransactionRepository transactionRepository, DividendRepository dividendRepository) {
        this.assetRepository = assetRepository;
        this.transactionRepository = transactionRepository;
        this.dividendRepository = dividendRepository;
    }

    public List<PortfolioPositionResponse> getPortfolio() {
        return assetRepository.findAll()
                .stream()
                .map(this::toPortfolioPositionResponse)
                .filter(position -> position.getQuantity().compareTo(BigDecimal.ZERO) > 0)
                .toList();
    }

    private PortfolioPositionResponse toPortfolioPositionResponse(Asset asset) {
        List<Transaction> transactions = transactionRepository.findByAssetId(asset.getId());
        List<Dividend> dividends = dividendRepository.findByAssetId(asset.getId());

        BigDecimal totalBuyQuantity = transactions.stream()
                .filter(transaction -> transaction.getTransactionType() == TransactionType.BUY)
                .map(Transaction::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBuyAmount = transactions.stream()
                .filter(transaction -> transaction.getTransactionType() == TransactionType.BUY)
                .map(transaction -> transaction.getQuantity().multiply(transaction.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal sellQuantity = transactions.stream()
                .filter(transaction -> transaction.getTransactionType() == TransactionType.SELL)
                .map(Transaction::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal quantity = totalBuyQuantity.subtract(sellQuantity);

        BigDecimal averageBuyPrice = BigDecimal.ZERO;

        if (totalBuyQuantity.compareTo(BigDecimal.ZERO) > 0) {
            averageBuyPrice = totalBuyAmount.divide(totalBuyQuantity, 2, RoundingMode.HALF_UP);
        }

        BigDecimal totalInvested = quantity.multiply(averageBuyPrice).setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalDividends = dividends.stream()
                .map(Dividend::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        PortfolioPositionResponse portfolioResponse = new PortfolioPositionResponse();
        portfolioResponse.setAssetId(asset.getId());
        portfolioResponse.setTicker(asset.getTicker());
        portfolioResponse.setName(asset.getName());
        portfolioResponse.setAssetType(asset.getAssetType());
        portfolioResponse.setCurrency(asset.getCurrency());
        portfolioResponse.setQuantity(quantity);
        portfolioResponse.setAverageBuyPrice(averageBuyPrice);
        portfolioResponse.setTotalInvested(totalInvested);
        portfolioResponse.setTotalDividends(totalDividends);

        return portfolioResponse;
    }


}
