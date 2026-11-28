-- Inventory & Resource Management: fallas de los drones y su reparación (DR-006, TU-027).
-- drone_incident, drone y maintenance_record pertenecen al mismo bounded context, así que sí tienen FKs físicas.
-- Un dron solo puede tener un incidente REPORTED a la vez (índice único parcial).

CREATE TABLE drone_incident (
    id               BIGSERIAL PRIMARY KEY,
    drone_id         BIGINT       NOT NULL,
    description      VARCHAR(500) NOT NULL,
    reported_at      DATE         NOT NULL,
    resolved_at      DATE,
    status           VARCHAR(20)  NOT NULL,
    repair_record_id BIGINT,
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_drone_incident_drone_id FOREIGN KEY (drone_id) REFERENCES drone (id) ON DELETE CASCADE,
    CONSTRAINT fk_drone_incident_repair_record_id FOREIGN KEY (repair_record_id)
        REFERENCES maintenance_record (id) ON DELETE SET NULL,
    CONSTRAINT ck_drone_incident_status CHECK (status IN ('REPORTED', 'RESOLVED')),
    CONSTRAINT ck_drone_incident_resolution_dates CHECK (resolved_at IS NULL OR resolved_at >= reported_at)
);

CREATE INDEX idx_drone_incident_drone_id ON drone_incident (drone_id);
CREATE UNIQUE INDEX uk_drone_incident_one_reported_per_drone ON drone_incident (drone_id) WHERE status = 'REPORTED';
