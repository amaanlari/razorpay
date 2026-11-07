package com.lari.razorpaybackend.vault.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.lari.razorpaybackend.common.entity.BaseEntity;
import com.lari.razorpaybackend.common.enums.CardBrand;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vault_card")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VaultCard extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 4)
    private String lastFour;

    @Column(length = 6)
    private String bin; // Bank Identification Number - first 6 digits of the card number

    @Column(nullable = false)
    private byte[] encryptedPan;

    @Column(nullable = false)
    private byte[] encryptedDek; // Data Encryption Key for decrypting the PAN

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CardBrand brand; // Visa, Mastercard, Amex, etc.

    @Column(nullable = false)
    private Integer expiryMonth;

    @Column(nullable = false)
    private Integer expiryYear;

    @Column(nullable = false)
    private String cardHolderName;

    private LocalDateTime deletedAt;
}
