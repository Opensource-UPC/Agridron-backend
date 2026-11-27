-- Flight Operations: mission table (block V300–V399)
CREATE TABLE mission (
    id                      BIGSERIAL     PRIMARY KEY,
    parcel_id               BIGINT        NOT NULL,
    drone_id                BIGINT        NOT NULL,
    nozzle_id               BIGINT        NOT NULL,
    title                   VARCHAR(200)  NOT NULL,
    description             VARCHAR(2000),
    scheduled_at            TIMESTAMPTZ   NOT NULL,
    started_at              TIMESTAMPTZ,
    completed_at            TIMESTAMPTZ,
    area_sprayed_hectares   NUMERIC(12,4),
    incident_description    VARCHAR(2000),
    status                  VARCHAR(20)   NOT NULL DEFAULT 'SCHEDULED',
    created_at              TIMESTAMPTZ   NOT NULL,
    updated_at              TIMESTAMPTZ   NOT NULL,
    version                 BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT ck_mission_status CHECK (
        status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')
    ),
    CONSTRAINT ck_mission_area_positive CHECK (
        area_sprayed_hectares IS NULL OR area_sprayed_hectares > 0
    ),
    CONSTRAINT fk_mission_parcel_id  FOREIGN KEY (parcel_id)  REFERENCES parcel(id),
    CONSTRAINT fk_mission_drone_id   FOREIGN KEY (drone_id)   REFERENCES drone(id),
    CONSTRAINT fk_mission_nozzle_id  FOREIGN KEY (nozzle_id)  REFERENCES nozzle(id)
);

CREATE INDEX idx_mission_parcel_id  ON mission (parcel_id);
CREATE INDEX idx_mission_drone_id   ON mission (drone_id);
CREATE INDEX idx_mission_status     ON mission (status);
CREATE INDEX idx_mission_scheduled  ON mission (scheduled_at DESC);
