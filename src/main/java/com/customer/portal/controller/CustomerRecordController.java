package com.customer.portal.controller;

import com.customer.portal.dto.CustomerRecordDto;
import com.customer.portal.entity.CustomerRecord;
import com.customer.portal.service.CustomerRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerRecordController {
    private final CustomerRecordService service;

    @GetMapping
    public Page<CustomerRecordDto> list(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.list(query, PageRequest.of(page, size));
    }

    @GetMapping("/{customerId}")
    public CustomerRecordDto get(@PathVariable String customerId) {
        return service.getByCustomerId(customerId).orElseThrow(() -> new IllegalArgumentException("Customer not found"));
    }

    @PatchMapping("/{customerId}/description")
    public CustomerRecordDto updateDescription(@PathVariable String customerId, @RequestBody DescriptionUpdateRequest request) {
        return service.updateDescription(customerId, request.description());
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<CustomerRecordDto> importRecords(@Valid @RequestBody List<CustomerRecord> records) {
        return service.importRecords(records);
    }

    public record DescriptionUpdateRequest(String description) {
    }
}
