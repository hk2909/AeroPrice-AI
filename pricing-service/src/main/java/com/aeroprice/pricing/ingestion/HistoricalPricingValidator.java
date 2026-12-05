
package com.aeroprice.pricing.ingestion;

import com.aeroprice.pricing.dto.HistoricalPricingRecord;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

@Component
public class HistoricalPricingValidator {

    private static final Set<String> VALID_CABINS = Set.of(
            "LIGHT",
            "MIDSIZE",
            "SUPER_MIDSIZE",
            "LARGE"
    );

    private static final BigDecimal MIN_ADJUSTMENT =
            new BigDecimal("-10");

    private static final BigDecimal MAX_ADJUSTMENT =
            new BigDecimal("15");

    private static final BigDecimal PRICE_TOLERANCE =
            new BigDecimal("0.01");

    public void validate(HistoricalPricingRecord record) {

        require(record.travelDate() != null,
                "Travel date is required");

        require(record.aircraftId() != null
                        && !record.aircraftId().isBlank()
                        && record.aircraftId().length() <= 20,
                "Invalid aircraft ID");

        require(VALID_CABINS.contains(record.cabinType()),
                "Invalid cabin type");

        require(record.destination() != null
                        && !record.destination().isBlank()
                        && record.destination().length() <= 100,
                "Invalid destination");

        require(record.basePrice().signum() > 0,
                "Base price must be positive");

        require(record.dayOfWeek() >= 0
                        && record.dayOfWeek() <= 6,
                "Invalid day of week");

        require(record.dayOfWeek() ==
                        record.travelDate().getDayOfWeek().getValue() - 1,
                "Day of week does not match travel date");

        require(record.month() ==
                        record.travelDate().getMonthValue(),
                "Month does not match travel date");

        require(record.weekend() == (record.dayOfWeek() >= 5),
                "Weekend flag does not match travel date");

        require(isValidRatio(record.demandForecast()),
                "Demand forecast must be between 0 and 1");

        require(isValidRatio(record.aircraftAvailability()),
                "Availability must be between 0 and 1");

        require(record.fuelCostIndex().signum() > 0,
                "Fuel cost index must be positive");

        require(record.approvedAdjustmentPct()
                        .compareTo(MIN_ADJUSTMENT) >= 0
                        && record.approvedAdjustmentPct()
                        .compareTo(MAX_ADJUSTMENT) <= 0,
                "Adjustment outside synthetic dataset bounds");

        require(record.finalPrice().signum() > 0,
                "Final price must be positive");

        validateFinalPrice(record);
    }

    private boolean isValidRatio(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) >= 0
                && value.compareTo(BigDecimal.ONE) <= 0;
    }

    private void validateFinalPrice(
            HistoricalPricingRecord record) {

        BigDecimal multiplier = BigDecimal.ONE.add(
                record.approvedAdjustmentPct()
                        .movePointLeft(2)
        );

        BigDecimal expectedPrice = record.basePrice()
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal difference = expectedPrice
                .subtract(record.finalPrice())
                .abs();

        require(difference.compareTo(PRICE_TOLERANCE) <= 0,
                "Final price does not match calculated price");
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
