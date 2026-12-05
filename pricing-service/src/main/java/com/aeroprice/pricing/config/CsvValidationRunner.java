
package com.aeroprice.pricing.config;

import com.aeroprice.pricing.ingestion.HistoricalPricingCsvReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(
        name = "app.csv.validation.enabled",
        havingValue = "true"
)
public class CsvValidationRunner implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(CsvValidationRunner.class);

    private final HistoricalPricingCsvReader csvReader;
    private final String csvPath;

    public CsvValidationRunner(
            HistoricalPricingCsvReader csvReader,
            @Value("${app.csv.path}") String csvPath) {

        this.csvReader = csvReader;
        this.csvPath = csvPath;
    }

    @Override
    public void run(String... args) {

        Path path = Path.of(csvPath)
                .toAbsolutePath()
                .normalize();

        log.info("Starting CSV validation: {}", path);

        long start = System.nanoTime();

        long count = csvReader.read(path, record -> {
            // Validation only. No database writes.
        });

        long duration = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - start
        );

        double throughput = count * 1000.0
                / Math.max(duration, 1);

        log.info("CSV validation completed successfully");
        log.info("Total validated records: {}", count);
        log.info("Duration: {} ms", duration);
        log.info("Records per second: {}",
                Math.round(throughput));
    }
}
