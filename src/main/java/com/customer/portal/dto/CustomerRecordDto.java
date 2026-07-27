package com.customer.portal.dto;

import com.customer.portal.entity.CustomerRecord;

import java.time.Instant;

public record CustomerRecordDto(
        Long id,
        String accountNumber,
        String trxAmount,
        String description,
        String trxDate,
        String trxTime,
        String customerId,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
    public static CustomerRecordDto from(CustomerRecord entity) {
        return new CustomerRecordDto(
                entity.getId(),
                entity.getAccountNumber(),
                entity.getTrxAmount(),
                entity.getDescription(),
                entity.getTrxDate(),
                entity.getTrxTime(),
                entity.getCustomerId(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
