package com.recipientcore.service;

import com.recipientcore.dto.RecipientRecord;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvRecipientLoader {

    public List<RecipientRecord> load(InputStream inputStream) throws IOException {
        List<RecipientRecord> records = new ArrayList<>();
        try (CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .build()
                .parse(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            for (CSVRecord row : parser) {
                String name = row.get("name");
                String email = row.get("email");
                if (name != null && !name.isBlank() && email != null && !email.isBlank()) {
                    records.add(new RecipientRecord(name.trim(), email.trim().toLowerCase()));
                }
            }
        }
        return records;
    }
}
