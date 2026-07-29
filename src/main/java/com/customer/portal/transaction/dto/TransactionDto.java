package com.customer.portal.transaction.dto;

import java.time.Instant;
import java.util.UUID;

import com.customer.portal.transaction.entity.Transaction;

public record TransactionDto(
        UUID id,
        String accountNumber,
        String trxAmount,
        String description,
        String trxDate,
        String trxTime,
        String customerId,
        Long version,
        Instant createdAt,
        Instant updatedAt) {
    public static TransactionDto from(Transaction entity) {
        return new TransactionDto(
                entity.getId(),
                entity.getAccountNumber(),
                entity.getTrxAmount(),
                entity.getDescription(),
                entity.getTrxDate(),
                entity.getTrxTime(),
                entity.getCustomerId(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
