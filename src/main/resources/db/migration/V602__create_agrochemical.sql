-- Inventory & Resource Management: productos agroquímicos (DR-003, TU-022).

CREATE TABLE agrochemical (
    id                             BIGSERIAL PRIMARY KEY,
    name                           VARCHAR(120)     NOT NULL,
    type                           VARCHAR(60)      NOT NULL,
    active_ingredient              VARCHAR(120)     NOT NULL,
    recommended_dose_liters_per_ha DOUBLE PRECISION NOT NULL,
    stock_liters                   DOUBLE PRECISION NOT NULL DEFAULT 0,
    minimum_stock_liters           DOUBLE PRECISION NOT NULL DEFAULT 0,
    expiration_date                DATE             NOT NULL,
    created_at                     TIMESTAMPTZ      NOT NULL,
    updated_at                     TIMESTAMPTZ      NOT NULL,
    version                        BIGINT           NOT NULL DEFAULT 0,
    CONSTRAINT ck_agrochemical_dose_positive CHECK (recommended_dose_liters_per_ha > 0),
    CONSTRAINT ck_agrochemical_stock_non_negative CHECK (stock_liters >= 0),
    CONSTRAINT ck_agrochemical_minimum_stock_non_negative CHECK (minimum_stock_liters >= 0)
);
