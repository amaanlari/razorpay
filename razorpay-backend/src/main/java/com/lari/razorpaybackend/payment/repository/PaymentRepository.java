package com.lari.razorpaybackend.payment.repository;

import com.lari.razorpaybackend.common.enums.PaymentStatus;
import com.lari.razorpaybackend.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByOrder_Id(UUID orderId);

    Optional<Payment> findByIdAndMerchantId(UUID id, UUID merchantId);

    List<Payment> findByStatusAndCreatedAtBefore(PaymentStatus status, LocalDateTime createdAtBefore);
}
