package com.github.ivan_cristiuc.investtrack.dto.request;

import com.github.ivan_cristiuc.investtrack.enums.AssetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateAssetRequest {
    @NotBlank
    @Size(max = 30)
    private String ticker;

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotNull
    private AssetType assetType;

    @NotBlank @Size(min = 3, max = 3)
    private String currency;

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
