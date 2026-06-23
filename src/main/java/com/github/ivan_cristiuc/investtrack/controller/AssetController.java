package com.github.ivan_cristiuc.investtrack.controller;

import com.github.ivan_cristiuc.investtrack.dto.request.CreateAssetRequest;
import com.github.ivan_cristiuc.investtrack.dto.request.UpdateAssetRequest;
import com.github.ivan_cristiuc.investtrack.dto.response.AssetResponse;
import com.github.ivan_cristiuc.investtrack.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @PostMapping
    public AssetResponse createAsset(@Valid @RequestBody CreateAssetRequest request) {
        return assetService.createAsset(request);
    }

    @GetMapping
    public List<AssetResponse> getAllAssets() {
        return assetService.getAllAssets();
    }

    @GetMapping("/{assetId}")
    public AssetResponse getAssetById (@PathVariable Long assetId) {
        return assetService.getAssetById(assetId);
    }

    @PutMapping("/{assetId}")
    public AssetResponse updateAsset(@PathVariable Long assetId, @Valid @RequestBody UpdateAssetRequest request) {
        return assetService.updateAsset(assetId, request);
    }

    @DeleteMapping("/{assetId}")
    public void deleteAsset(@PathVariable Long assetId) {
        assetService.deleteAsset(assetId);
    }
}
