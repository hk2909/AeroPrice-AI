
CREATE TABLE aircraft (
    aircraft_id VARCHAR(20) PRIMARY KEY,
    cabin_type VARCHAR(30) NOT NULL,
    base_price DECIMAL(12,2) NOT NULL
        CHECK (base_price > 0),

    CONSTRAINT CK_aircraft_cabin
        CHECK (cabin_type IN (
            'LIGHT',
            'MIDSIZE',
            'SUPER_MIDSIZE',
            'LARGE'
        ))
);

CREATE TABLE destination (
    destination_id INT IDENTITY(1,1) PRIMARY KEY,
    destination_name VARCHAR(100) NOT NULL UNIQUE,
    region VARCHAR(50) NOT NULL DEFAULT 'US'
);

CREATE TABLE historical_pricing (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,

    travel_date DATE NOT NULL,
    aircraft_id VARCHAR(20) NOT NULL,
    destination_id INT NOT NULL,

    base_price DECIMAL(12,2) NOT NULL
        CHECK (base_price > 0),

    day_of_week TINYINT NOT NULL
        CHECK (day_of_week BETWEEN 0 AND 6),

    month TINYINT NOT NULL
        CHECK (month BETWEEN 1 AND 12),

    is_weekend BIT NOT NULL,
    is_holiday BIT NOT NULL,

    demand_forecast DECIMAL(5,4) NOT NULL
        CHECK (demand_forecast BETWEEN 0 AND 1),

    aircraft_availability DECIMAL(5,4) NOT NULL
        CHECK (aircraft_availability BETWEEN 0 AND 1),

    fuel_cost_index DECIMAL(8,4) NOT NULL
        CHECK (fuel_cost_index > 0),

    approved_adjustment_pct DECIMAL(7,4) NOT NULL,

    final_price DECIMAL(12,2) NOT NULL
        CHECK (final_price > 0),

    created_at DATETIME2 NOT NULL
        DEFAULT SYSUTCDATETIME(),

    CONSTRAINT FK_history_aircraft
        FOREIGN KEY (aircraft_id)
        REFERENCES aircraft(aircraft_id),

    CONSTRAINT FK_history_destination
        FOREIGN KEY (destination_id)
        REFERENCES destination(destination_id),

    CONSTRAINT UQ_historical_pricing
        UNIQUE (
            travel_date,
            aircraft_id,
            destination_id
        )
);

CREATE TABLE demand_forecast (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    cabin_type VARCHAR(30) NOT NULL,
    destination_id INT NOT NULL,
    travel_date DATE NOT NULL,

    forecast_value DECIMAL(5,4) NOT NULL
        CHECK (forecast_value BETWEEN 0 AND 1),

    updated_at DATETIME2 NOT NULL
        DEFAULT SYSUTCDATETIME(),

    FOREIGN KEY (destination_id)
        REFERENCES destination(destination_id),

    UNIQUE (
        cabin_type,
        destination_id,
        travel_date
    )
);

CREATE TABLE aircraft_availability (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    cabin_type VARCHAR(30) NOT NULL,
    destination_id INT NOT NULL,
    travel_date DATE NOT NULL,

    availability_value DECIMAL(5,4) NOT NULL
        CHECK (availability_value BETWEEN 0 AND 1),

    updated_at DATETIME2 NOT NULL
        DEFAULT SYSUTCDATETIME(),

    FOREIGN KEY (destination_id)
        REFERENCES destination(destination_id),

    UNIQUE (
        cabin_type,
        destination_id,
        travel_date
    )
);

CREATE TABLE base_price_factor (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,

    cabin_type VARCHAR(30) NOT NULL,
    destination_id INT NOT NULL,
    travel_date DATE NOT NULL,

    adjustment_pct DECIMAL(7,4) NOT NULL,

    version BIGINT NOT NULL DEFAULT 0,

    updated_at DATETIME2 NOT NULL
        DEFAULT SYSUTCDATETIME(),

    updated_by VARCHAR(100) NOT NULL,

    FOREIGN KEY (destination_id)
        REFERENCES destination(destination_id),

    CONSTRAINT UQ_base_price_factor
        UNIQUE (
            cabin_type,
            destination_id,
            travel_date
        )
);

CREATE INDEX IX_history_destination_date
ON historical_pricing (
    destination_id,
    travel_date
)
INCLUDE (
    aircraft_id,
    approved_adjustment_pct,
    demand_forecast,
    aircraft_availability
);

CREATE INDEX IX_aircraft_cabin
ON aircraft (cabin_type);
