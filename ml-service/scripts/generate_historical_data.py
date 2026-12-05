
from pathlib import Path

import numpy as np
import pandas as pd

# Reproducible synthetic data
rng = np.random.default_rng(42)

NUM_DAYS = 730
NUM_AIRCRAFT = 20

CABIN_PRICES = {
    "LIGHT": 8000,
    "MIDSIZE": 12000,
    "SUPER_MIDSIZE": 18000,
    "LARGE": 25000,
}

DESTINATIONS = [
    "New York",
    "Miami",
    "Los Angeles",
    "Las Vegas",
    "Chicago",
    "Dallas",
    "Boston",
    "San Francisco",
    "Aspen",
    "Seattle",
]

DESTINATION_PREMIUM = {
    "New York": 0.8,
    "Miami": 0.7,
    "Los Angeles": 0.5,
    "Las Vegas": 0.6,
    "Aspen": 1.2,
}

# Assign each aircraft a cabin type
cabins = list(CABIN_PRICES.keys())

aircraft = [
    {
        "aircraft_id": f"AC-{i + 1:03d}",
        "cabin_type": cabins[i % len(cabins)],
    }
    for i in range(NUM_AIRCRAFT)
]

# Generate two years of historical dates
dates = pd.date_range(
    start="2024-12-04",
    periods=NUM_DAYS,
    freq="D",
)

rows = []

for date in dates:

    day_of_week = date.dayofweek
    month = date.month
    is_weekend = int(day_of_week >= 5)

    # Simplified holiday calendar
    is_holiday = int(
        (month, date.day) in [
            (1, 1),
            (7, 4),
            (12, 24),
            (12, 25),
            (12, 31),
        ]
        or (
            month == 11
            and day_of_week == 3
            and 22 <= date.day <= 28
        )
    )

    # Higher demand during summer and December
    seasonal_effect = (
        0.10 if month in [6, 7, 8, 12] else 0.0
    )

    fuel_cost_index = round(
        rng.uniform(0.85, 1.25), 4
    )

    for ac in aircraft:

        cabin_type = ac["cabin_type"]
        base_price = CABIN_PRICES[cabin_type]

        for destination in DESTINATIONS:

            premium = DESTINATION_PREMIUM.get(
                destination, 0.0
            )

            # Generate demand forecast
            demand = np.clip(
                rng.normal(0.55, 0.15)
                + is_weekend * 0.08
                + is_holiday * 0.15
                + seasonal_effect
                + premium * 0.04,
                0.05,
                1.0,
            )

            # Generate aircraft availability
            availability = np.clip(
                1.0 - demand
                + rng.normal(0.15, 0.12),
                0.05,
                1.0,
            )

            # Simulate historical business pricing decisions
            adjustment = (
                (demand - 0.50) * 12
                + (0.50 - availability) * 8
                + (fuel_cost_index - 1.0) * 5
                + is_weekend * 0.5
                + is_holiday * 1.5
                + premium
                + rng.normal(0, 0.75)
            )

            # Restrict adjustment to -10% through +15%
            adjustment = round(
                float(np.clip(adjustment, -10, 15)),
                2,
            )

            final_price = round(
                base_price * (1 + adjustment / 100),
                2,
            )

            rows.append({
                "travel_date": date.strftime("%Y-%m-%d"),
                "aircraft_id": ac["aircraft_id"],
                "cabin_type": cabin_type,
                "destination": destination,
                "base_price": base_price,
                "day_of_week": day_of_week,
                "month": month,
                "is_weekend": is_weekend,
                "is_holiday": is_holiday,
                "demand_forecast": round(float(demand), 4),
                "aircraft_availability": round(
                    float(availability), 4
                ),
                "fuel_cost_index": fuel_cost_index,
                "approved_adjustment_pct": adjustment,
                "final_price": final_price,
            })

# Convert records into a Pandas DataFrame
df = pd.DataFrame(rows)

# Determine output directory
output_dir = (
    Path(__file__).resolve().parents[1] / "data"
)

output_dir.mkdir(parents=True, exist_ok=True)

output_file = output_dir / "historical_pricing.csv"

# Save generated historical data
df.to_csv(output_file, index=False)

# Display generation summary
print("Historical pricing data generated successfully")
print(f"Total records: {len(df):,}")
print(f"Total columns: {len(df.columns)}")
print(f"Output file: {output_file}")

print("\n=== SAMPLE RECORDS ===")
print(df.head())

print("\n=== PRICING ADJUSTMENT STATISTICS ===")
print(df["approved_adjustment_pct"].describe())

print("\n=== MISSING VALUES ===")
print(df.isnull().sum())
