package com.lari.razorpaybackend.vault.controller;

import com.lari.razorpaybackend.merchant.security.MerchantContext;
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

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
public class VaultController {

    private final VaultService vaultService;
    private final MerchantContext merchantContext;

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@RequestBody TokenizeRequest request) {
        TokenizeResponse response = vaultService.tokenize(request, merchantContext.getMerchantId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
