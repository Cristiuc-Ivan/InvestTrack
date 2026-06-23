package com.github.ivan_cristiuc.investtrack.controller;

import com.github.ivan_cristiuc.investtrack.dto.response.PortfolioPositionResponse;
import com.github.ivan_cristiuc.investtrack.service.PortfolioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    public List<PortfolioPositionResponse> getPortfolio() {
        return portfolioService.getPortfolio();
    }
}
