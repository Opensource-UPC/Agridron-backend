-- Inventory & Resource Management: historial técnico de los drones (DR-005, TU-023).
-- maintenance_record y drone pertenecen al mismo bounded context, así que drone_id sí tiene FK física.
-- Al dar de baja un dron, su historial se elimina con él.

CREATE TABLE maintenance_record (
    id          BIGSERIAL PRIMARY KEY,
    drone_id    BIGINT       NOT NULL,
    date        DATE         NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    description VARCHAR(500) NOT NULL,
    technician  VARCHAR(120) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,
    version     BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_maintenance_record_drone_id FOREIGN KEY (drone_id) REFERENCES drone (id) ON DELETE CASCADE,
    CONSTRAINT ck_maintenance_record_type CHECK (type IN ('PREVENTIVE', 'CORRECTIVE'))
);

CREATE INDEX idx_maintenance_record_drone_id ON maintenance_record (drone_id);
