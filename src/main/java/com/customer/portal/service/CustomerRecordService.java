package com.customer.portal.service;

import com.customer.portal.dto.CustomerRecordDto;
import com.customer.portal.entity.CustomerRecord;
import com.customer.portal.repository.CustomerRecordRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerRecordService {
    private final CustomerRecordRepository repository;

    @Transactional(readOnly = true)
    public Page<CustomerRecordDto> list(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return repository.findAll(pageable).map(CustomerRecordDto::from);
        }
        return repository.search(query, pageable).map(CustomerRecordDto::from);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerRecordDto> getByCustomerId(String customerId) {
        return repository.findByCustomerId(customerId).map(CustomerRecordDto::from);
    }

    @Transactional
    public CustomerRecordDto updateDescription(String customerId, String description) {
        CustomerRecord entity = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        entity.setDescription(description);
        try {
            repository.saveAndFlush(entity);
        } catch (OptimisticLockException ex) {
            throw new IllegalStateException("The record was updated by another request. Please try again.", ex);
        }
        return CustomerRecordDto.from(entity);
    }

    @Transactional
    public List<CustomerRecordDto> importRecords(List<CustomerRecord> records) {
        return records.stream()
                .map(this::upsert)
                .toList();
    }

    @Transactional
    public CustomerRecordDto upsert(CustomerRecord record) {
        Optional<CustomerRecord> existing = repository.findByCustomerId(record.getCustomerId());
        if (existing.isPresent()) {
            CustomerRecord entity = existing.get();
            entity.setAccountNumber(record.getAccountNumber());
            entity.setTrxAmount(record.getTrxAmount());
            entity.setDescription(record.getDescription());
            entity.setTrxDate(record.getTrxDate());
            entity.setTrxTime(record.getTrxTime());
            return CustomerRecordDto.from(repository.save(entity));
        }
        return CustomerRecordDto.from(repository.save(record));
    }
}
