package com.github.ivan_cristiuc.investtrack.exceptions;

public class AssetNotFoundException extends RuntimeException {
    public AssetNotFoundException(Long id) {
        super("Asset not found with id: " + id);
    }
}
