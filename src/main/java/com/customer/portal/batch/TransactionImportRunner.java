package com.customer.portal.batch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.customer.portal.transaction.entity.Transaction;
import com.customer.portal.transaction.service.TransactionService;

import lombok.RequiredArgsConstructor;

@Component
@ConditionalOnProperty(prefix = "customer.import", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class TransactionImportRunner implements CommandLineRunner {
    private final TransactionService transactionService;

    @Override
    public void run(String... args) throws Exception {
        importFromFile();
    }

    private void importFromFile() throws IOException {
        ClassPathResource resource = new ClassPathResource("dataSource.txt");
        if (!resource.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            List<Transaction> transactions = reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isBlank())
                    .skip(1)
                    .map(this::parseTransaction)
                    .filter(tx -> tx != null)
                    .toList();
            transactionService.importTransactions(transactions.stream());
        }
    }

    private Transaction parseTransaction(String line) {
        String[] parts = line.split("\\|", 6);
        if (parts.length < 6) {
            return null;
        }

        String accountNumber = parts[0].trim();
        String customerId = parts[5].trim();

        return Transaction.builder()
                .accountNumber(accountNumber)
                .trxAmount(parts[1].trim())
                .description(parts[2].trim())
                .trxDate(parts[3].trim())
                .trxTime(parts[4].trim())
                .customerId(customerId)
                .build();
    }
}
