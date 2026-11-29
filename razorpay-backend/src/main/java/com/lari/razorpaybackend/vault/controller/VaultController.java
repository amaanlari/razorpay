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
    UUID merchantId = UUID.fromString("4781c3a4-6e41-41a6-b825-e4788c95b5a6"); // TODO: Replace with actual merchant ID

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@RequestBody TokenizeRequest request) {
        TokenizeResponse response = vaultService.tokenize(request, merchantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
