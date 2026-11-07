package com.lari.razorpaybackend.vault.controller;

import com.lari.razorpaybackend.vault.dto.request.TokenizeRequest;
import com.lari.razorpaybackend.vault.dto.response.TokenizeResponse;
import com.lari.razorpaybackend.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
public class VaultController {

    private final VaultService vaultService;
    UUID merchantId = UUID.fromString("e7f3c8b0-1d2a-4f3e-9c5b-2d6f8e9a1b2c"); // TODO: Replace with actual merchant ID

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@RequestBody TokenizeRequest request) {
        TokenizeResponse response = vaultService.tokenize(request, merchantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
