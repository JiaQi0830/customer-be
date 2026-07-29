package com.customer.portal.transaction.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.customer.portal.transaction.dto.TransactionDto;
import com.customer.portal.transaction.entity.Transaction;
import com.customer.portal.transaction.repository.TransactionRepository;

import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private static final int IMPORT_BATCH_SIZE = 1000;
    private final TransactionRepository repository;

    @Transactional(readOnly = true)
    public Page<TransactionDto> list(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return repository.findAll(pageable).map(TransactionDto::from);
        }
        return repository.search(query, pageable).map(TransactionDto::from);
    }

    @Transactional(readOnly = true)
    public TransactionDto getById(UUID id) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        return TransactionDto.from(transaction);
    }

    @Transactional
    public TransactionDto updateDescription(UUID id, String description) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        transaction.setDescription(description);
        try {
            return TransactionDto.from(repository.save(transaction));
        } catch (OptimisticLockException ex) {
            throw new IllegalStateException("The record was updated by another request. Please try again.", ex);
        }
    }

    @Transactional
    public List<TransactionDto> importTransactions(List<Transaction> transactions) {
        return importTransactions(transactions.stream());
    }

    @Transactional
    public List<TransactionDto> importTransactions(Stream<Transaction> transactions) {
        List<TransactionDto> results = new ArrayList<>();
        Iterator<Transaction> iterator = transactions.iterator();
        while (iterator.hasNext()) {
            List<Transaction> batch = new ArrayList<>(IMPORT_BATCH_SIZE);
            for (int i = 0; i < IMPORT_BATCH_SIZE && iterator.hasNext(); i++) {
                batch.add(iterator.next());
            }
            results.addAll(repository.saveAll(batch).stream().map(TransactionDto::from).toList());
            repository.flush();
        }
        return results;
    }
}
