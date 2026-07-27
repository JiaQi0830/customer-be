package com.customer.portal.batch;

import com.customer.portal.entity.CustomerRecord;
import com.customer.portal.service.CustomerRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomerImportRunner implements CommandLineRunner {
    private final CustomerRecordService service;

    @Override
    public void run(String... args) throws Exception {
        importFromFile();
    }

    private void importFromFile() throws IOException {
        ClassPathResource resource = new ClassPathResource("dataSource.txt");
        if (!resource.exists()) {
            return;
        }
        List<String> lines = Files.readAllLines(resource.getFile().toPath());
        List<CustomerRecord> records = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", 6);
            if (parts.length < 6) {
                continue;
            }
            records.add(CustomerRecord.builder()
                    .accountNumber(parts[0].trim())
                    .trxAmount(parts[1].trim())
                    .description(parts[2].trim())
                    .trxDate(parts[3].trim())
                    .trxTime(parts[4].trim())
                    .customerId(parts[5].trim())
                    .build());
        }
        service.importRecords(records);
    }
}
