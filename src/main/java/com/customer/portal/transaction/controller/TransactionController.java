package com.customer.portal.transaction.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.customer.portal.transaction.dto.TransactionDto;
import com.customer.portal.transaction.entity.Transaction;
import com.customer.portal.transaction.service.TransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    public record DescriptionUpdateRequest(String description) {
    }

    private final TransactionService service;

    @GetMapping
    public Page<TransactionDto> list(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.list(query, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public TransactionDto get(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/description")
    public TransactionDto updateDescription(@PathVariable UUID id,
            @RequestBody DescriptionUpdateRequest request) {
        return service.updateDescription(id, request.description());
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<TransactionDto> importTransactions(@Valid @RequestBody List<Transaction> transactions) {
        return service.importTransactions(transactions);
    }
}
