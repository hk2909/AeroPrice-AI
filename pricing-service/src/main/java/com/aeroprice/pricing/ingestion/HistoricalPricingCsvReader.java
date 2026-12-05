
package com.aeroprice.pricing.ingestion;

import com.aeroprice.pricing.dto.HistoricalPricingRecord;
import com.aeroprice.pricing.exception.DataIngestionException;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

@Component
public class HistoricalPricingCsvReader {

    private static final List<String> EXPECTED_HEADERS = List.of(
            "travel_date",
            "aircraft_id",
            "cabin_type",
            "destination",
            "base_price",
            "day_of_week",
            "month",
            "is_weekend",
            "is_holiday",
            "demand_forecast",
            "aircraft_availability",
            "fuel_cost_index",
            "approved_adjustment_pct",
            "final_price"
    );

    private final HistoricalPricingValidator validator;

    public HistoricalPricingCsvReader(
            HistoricalPricingValidator validator) {
        this.validator = validator;
    }

    public long read(
            Path filePath,
            Consumer<HistoricalPricingRecord> consumer) {

        long count = 0;

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get();

        try (Reader reader = Files.newBufferedReader(
                     filePath, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {

            validateHeaders(parser);

            for (CSVRecord csvRecord : parser) {

                HistoricalPricingRecord record;

                try {
                    record = mapRecord(csvRecord);
                    validator.validate(record);

                } catch (RuntimeException e) {
                    throw new DataIngestionException(
                            "Invalid CSV record number "
                                    + csvRecord.getRecordNumber()
                                    + ": " + e.getMessage(),
                            e
                    );
                }

                consumer.accept(record);
                count++;
            }

        } catch (IOException e) {
            throw new DataIngestionException(
                    "Unable to read CSV file: " + filePath,
                    e
            );
        }

        return count;
    }

    private void validateHeaders(CSVParser parser) {

        if (!EXPECTED_HEADERS.equals(parser.getHeaderNames())) {
            throw new DataIngestionException(
                    "Unexpected CSV headers: "
                            + parser.getHeaderNames()
            );
        }
    }

    private HistoricalPricingRecord mapRecord(CSVRecord row) {

        if (!row.isConsistent()) {
            throw new IllegalArgumentException(
                    "Incorrect number of columns");
        }

        return new HistoricalPricingRecord(
                LocalDate.parse(row.get("travel_date")),
                row.get("aircraft_id"),
                row.get("cabin_type"),
                row.get("destination"),
                decimal(row, "base_price"),
                integer(row, "day_of_week"),
                integer(row, "month"),
                booleanValue(row, "is_weekend"),
                booleanValue(row, "is_holiday"),
                decimal(row, "demand_forecast"),
                decimal(row, "aircraft_availability"),
                decimal(row, "fuel_cost_index"),
                decimal(row, "approved_adjustment_pct"),
                decimal(row, "final_price")
        );
    }

    private BigDecimal decimal(
            CSVRecord row, String column) {
        return new BigDecimal(row.get(column));
    }

    private int integer(
            CSVRecord row, String column) {
        return Integer.parseInt(row.get(column));
    }

    private boolean booleanValue(
            CSVRecord row, String column) {

        return switch (row.get(column)) {
            case "1" -> true;
            case "0" -> false;
            default -> throw new IllegalArgumentException(
                    "Invalid boolean value for " + column
            );
        };
    }
}
