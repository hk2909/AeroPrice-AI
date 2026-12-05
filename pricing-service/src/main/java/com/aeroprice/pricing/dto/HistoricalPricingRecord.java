
package com.aeroprice.pricing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HistoricalPricingRecord(
        LocalDate travelDate,
        String aircraftId,
        String cabinType,
        String destination,
        BigDecimal basePrice,
        int dayOfWeek,
        int month,
        boolean weekend,
        boolean holiday,
        BigDecimal demandForecast,
        BigDecimal aircraftAvailability,
        BigDecimal fuelCostIndex,
        BigDecimal approvedAdjustmentPct,
        BigDecimal finalPrice
) {}
