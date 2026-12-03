package com.lari.razorpaybackend.common.audit;

import com.lari.razorpaybackend.merchant.security.MerchantContext;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

@Component("auditorAwareImpl")
@RequiredArgsConstructor
public class AuditorAwareImpl implements AuditorAware<String> {

    private final MerchantContext merchantContext;

    @Override
    public Optional<String> getCurrentAuditor() {
        
        String keyId = merchantContext.getKeyId();
        if (keyId != null && !keyId.isBlank()) return Optional.of(keyId);
        
        if (merchantContext.getMerchantId() != null) {
            return Optional.of("merchant_id: " + merchantContext.getMerchantId());
        }

        return Optional.of("SYSTEM");
    }

}
