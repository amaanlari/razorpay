package com.lari.razorpaybackend.vault.service.impl;

import com.lari.razorpaybackend.common.constant.ResourceName;
import com.lari.razorpaybackend.common.entity.Money;
import com.lari.razorpaybackend.common.enums.CardBrand;
import com.lari.razorpaybackend.common.exception.ResourceNotFoundException;
import com.lari.razorpaybackend.common.exception.handler.ErrorCode;
import com.lari.razorpaybackend.payment.processor.PaymentProcessorRouter;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorRequest;
import com.lari.razorpaybackend.payment.processor.dto.PaymentProcessorResponse;
import com.lari.razorpaybackend.vault.config.VaultEncryptionConfig;
import com.lari.razorpaybackend.vault.dto.request.TokenizeRequest;
import com.lari.razorpaybackend.vault.dto.response.TokenizeResponse;
import com.lari.razorpaybackend.vault.entity.CardToken;
import com.lari.razorpaybackend.vault.entity.VaultCard;
import com.lari.razorpaybackend.vault.repository.CardTokenRepository;
import com.lari.razorpaybackend.vault.repository.VaultCardRepository;
import com.lari.razorpaybackend.vault.service.VaultService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.LuhnCheck;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultServiceImpl implements VaultService {
    private final CardTokenRepository cardTokenRepository;
    private final VaultCardRepository vaultCardRepository;
    private final BytesEncryptor dekEncryptor;
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {
        String lastFour = request.pan().substring(request.pan().length() - 4);
        String bin = request.pan().substring(0, 6);
        CardBrand cardBrand = detectBrand(bin);

        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek)
                .encrypt(request.pan().getBytes(StandardCharsets.UTF_8));

        byte[] encryptedDek = dekEncryptor.encrypt(dek);

        VaultCard vaultCard = vaultCardRepository.save(VaultCard.builder()
                .brand(cardBrand)
                .expiryYear(request.expiryYear())
                .expiryMonth((request.expiryMonth()))
                .bin(bin)
                .lastFour(lastFour)
                .encryptedDek(encryptedDek)
                .encryptedPan(encryptedPan)
                .cardHolderName(request.cardHolderName())
                .build());

        String token = "tok_" + UUID.randomUUID().toString();

        cardTokenRepository.save(CardToken.builder()
                .token(token)
                .vaultCard(vaultCard)
                .merchant(merchantId)
                .customer(request.customerId())
                .build());

        return new TokenizeResponse(token, lastFour, cardBrand, request.expiryMonth(), request.expiryYear());
    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails) {
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull((token))
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.NOT_FOUND, ResourceName.CARD_TOKEN, "token", token));

        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;

        try {
            byte[] dek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());

            String pan = new String(panBytes, StandardCharsets.UTF_8);
            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.card(
                    paymentId,
                    pan,
                    expiry,
                    amount,
                    methodDetails
            );

            PaymentProcessorResponse response = paymentProcessorRouter.charge(paymentProcessorRequest);

            log.info("Vault charge registered, token = {}", token.substring(0, 4));


            return response;
        } catch (Exception e) {
            log.error("Vault charge failed for token: {}***", token.substring(0, 4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", e.getMessage());
        } finally {
            Arrays.fill(panBytes, (byte) 0);
        }
    }

    private CardBrand detectBrand(String bin) {
        if (bin.startsWith("4")) return CardBrand.VISA;
        if (bin.startsWith("5") || bin.startsWith("2")) return CardBrand.MASTERCARD;
        if (bin.startsWith("34") || bin.startsWith("37")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
