package com.github.ivan_cristiuc.investtrack.service;

import com.github.ivan_cristiuc.investtrack.dto.request.CreateAssetRequest;
import com.github.ivan_cristiuc.investtrack.dto.request.UpdateAssetRequest;
import com.github.ivan_cristiuc.investtrack.dto.response.AssetResponse;
import com.github.ivan_cristiuc.investtrack.entity.Asset;
import com.github.ivan_cristiuc.investtrack.exceptions.AssetNotFoundException;
import com.github.ivan_cristiuc.investtrack.exceptions.DuplicateTickerException;
import com.github.ivan_cristiuc.investtrack.repository.AssetRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssetService {
    private final AssetRepository assetRepository;

    public AssetService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    // Add asset
    public AssetResponse createAsset(CreateAssetRequest request) {
        if (assetRepository.existsByTicker(request.getTicker())) {
            throw new DuplicateTickerException(request.getTicker());
        }

        Asset asset = new Asset();
        asset.setTicker(request.getTicker());
        asset.setName(request.getName());
        asset.setAssetType(request.getAssetType());
        asset.setCurrency(request.getCurrency());
        asset.setCreatedAt(LocalDateTime.now());
        asset.setActive(true);

        Asset savedAsset = assetRepository.save(asset);
        return toAssetResponse(savedAsset);
    }

    public List<AssetResponse> getAllAssets() {
        return assetRepository.findAll().stream().map(this::toAssetResponse).toList();
    }

    public AssetResponse getAssetById(Long id) {
        Asset asset = findAssetById(id);

        return toAssetResponse(asset);
    }

    public AssetResponse updateAsset(Long id, UpdateAssetRequest request) {
        Asset asset = findAssetById(id);

        asset.setTicker(request.getTicker());
        asset.setName(request.getName());
        asset.setAssetType(request.getAssetType());
        asset.setCurrency(request.getCurrency());

        Asset savedAsset = assetRepository.save(asset);

        return toAssetResponse(savedAsset);
    }

    public void deleteAsset(Long id) {
        Asset asset = findAssetById(id);
        asset.setActive(false);
        assetRepository.save(asset);
    }

    private Asset findAssetById(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    private AssetResponse toAssetResponse(Asset asset) {
        AssetResponse response = new AssetResponse();
        response.setId(asset.getId());
        response.setTicker(asset.getTicker());
        response.setName(asset.getName());
        response.setAssetType(asset.getAssetType());
        response.setCurrency(asset.getCurrency());
        response.setCreatedAt(asset.getCreatedAt());
        response.setActive(asset.isActive());
        return response;
    }
}
