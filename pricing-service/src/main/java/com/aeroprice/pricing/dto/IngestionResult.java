
package com.aeroprice.pricing.dto;

public record IngestionResult(
        long totalRecords,
        long insertedRecords,
        long skippedRecords,
        long failedRecords,
        long durationMillis
) {

    public double recordsPerSecond() {
        return durationMillis > 0
                ? insertedRecords * 1000.0 / durationMillis
                : 0.0;
    }

    public boolean successful() {
        return failedRecords == 0
                && totalRecords == insertedRecords + skippedRecords;
    }
}
