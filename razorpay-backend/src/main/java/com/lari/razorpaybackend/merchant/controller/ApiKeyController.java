package com.lari.razorpaybackend.merchant.controller;

import java.util.List;
import java.util.UUID;

import com.lari.razorpaybackend.merchant.dto.ApiKeyCreateResponse;
import com.lari.razorpaybackend.merchant.dto.ApiKeyResponse;
import com.lari.razorpaybackend.merchant.security.MerchantContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.lari.razorpaybackend.merchant.dto.CreateApiKeyRequest;
import com.lari.razorpaybackend.merchant.service.ApiKeyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/merchants/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<ApiKeyCreateResponse> create(@Valid @RequestBody CreateApiKeyRequest request) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(apiKeyService.create(merchantContext.getMerchantId(), request));
    }

    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> list() {
        return ResponseEntity.ok(apiKeyService.listByMerchant(merchantContext.getMerchantId()));
    }

    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> revoke(@PathVariable UUID keyId) {
        apiKeyService.revoke(merchantContext.getMerchantId(), keyId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{keyId}")
    public ResponseEntity<ApiKeyCreateResponse> rotateKey(@PathVariable UUID keyId) {
        return ResponseEntity.ok(apiKeyService.rotateKey(merchantContext.getMerchantId(), keyId));
    }
}
