
from pathlib import Path

import pandas as pd
import numpy as np

# Locate historical dataset
data_file = (
    Path(__file__).resolve().parents[1]
    / "data"
    / "historical_pricing.csv"
)

df = pd.read_csv(data_file, parse_dates=["travel_date"])

TARGET = "approved_adjustment_pct"

print("\n=== 1. DATASET OVERVIEW ===")

print(f"Total records: {len(df):,}")
print(f"Total columns: {len(df.columns)}")
print(f"Start date: {df['travel_date'].min()}")
print(f"End date: {df['travel_date'].max()}")
print(f"Unique aircraft: {df['aircraft_id'].nunique()}")
print(f"Unique cabins: {df['cabin_type'].nunique()}")
print(f"Unique destinations: {df['destination'].nunique()}")

print("\n=== 2. DATA TYPES ===")

print(df.dtypes)

print("\n=== 3. MISSING VALUES ===")

print(df.isnull().sum())

print("\n=== 4. DUPLICATE RECORDS ===")

duplicates = df.duplicated(
    subset=[
        "travel_date",
        "aircraft_id",
        "destination",
    ]
).sum()

print(f"Duplicate business keys: {duplicates}")

print("\n=== 5. PRICING ADJUSTMENT STATISTICS ===")

print(df[TARGET].describe())

print("\n=== 6. AVERAGE ADJUSTMENT BY CABIN ===")

print(
    df.groupby("cabin_type")[TARGET]
    .agg(["count", "mean", "min", "max"])
    .round(2)
)

print("\n=== 7. AVERAGE ADJUSTMENT BY DESTINATION ===")

print(
    df.groupby("destination")[TARGET]
    .agg(["count", "mean", "min", "max"])
    .sort_values("mean", ascending=False)
    .round(2)
)

print("\n=== 8. WEEKDAY VS WEEKEND PRICING ===")

print(
    df.groupby("is_weekend")[TARGET]
    .agg(["count", "mean"])
    .round(2)
)

print("\n=== 9. MONTHLY PRICING PATTERNS ===")

print(
    df.groupby("month")[TARGET]
    .mean()
    .round(2)
)

print("\n=== 10. FEATURE CORRELATIONS ===")

features = [
    "demand_forecast",
    "aircraft_availability",
    "fuel_cost_index",
    "is_weekend",
    "is_holiday",
    TARGET,
]

correlations = (
    df[features]
    .corr()[TARGET]
    .sort_values(ascending=False)
)

print(correlations.round(4))

print("\n=== 11. PRICING APPROVAL THRESHOLD ===")

requires_review = df[TARGET].abs() > 2

auto_eligible = (~requires_review).sum()
manual_review = requires_review.sum()

print(f"Within absolute threshold: {auto_eligible:,}")
print(f"Exceeds absolute threshold: {manual_review:,}")

print(
    f"Within threshold percentage: "
    f"{auto_eligible / len(df) * 100:.2f}%"
)

print(
    f"Exceeds threshold percentage: "
    f"{manual_review / len(df) * 100:.2f}%"
)

print("\n=== 12. DATA QUALITY VALIDATION ===")

expected_price = (
    df["base_price"] * (1 + df[TARGET] / 100)
).round(2)

checks = {
    "Expected record count":
        len(df) == 146000,

    "No missing values":
        df.isnull().sum().sum() == 0,

    "No duplicate business keys":
        duplicates == 0,

    "Demand within valid range":
        df["demand_forecast"].between(0, 1).all(),

    "Availability within valid range":
        df["aircraft_availability"].between(0, 1).all(),

    "Positive base prices":
        (df["base_price"] > 0).all(),

    "Adjustment within synthetic limits":
        df[TARGET].between(-10, 15).all(),

    "Final price calculation correct":
        np.isclose(
            df["final_price"],
            expected_price,
            atol=0.01,
            rtol=0
        ).all(),
}

for check, passed in checks.items():
    status = "PASS" if passed else "FAIL"
    print(f"{status}: {check}")

if not all(checks.values()):
    raise SystemExit("\nData quality validation failed")

print("\nAll data quality checks passed.")
