package com.lari.razorpaybackend.common.enums;

/**
 * PaymentStatus
 */
public enum PaymentStatus {
    CREATED,
    AUTHORIZING,
    AUTHORIZED,
    CAPTURING,
    CAPTURED,
    REFUNDING,
    REFUNDED,
    FAILED,
    CANCELLED,
    PARTIALLY_REFUNDED,
    SETTLED,
    AUTH_EXPIRED,
}
