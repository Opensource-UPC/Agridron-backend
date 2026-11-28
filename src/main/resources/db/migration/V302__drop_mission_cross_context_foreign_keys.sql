-- Flight Operations: mission table (block V300–V399)
-- mission ya no declara FKs fisicas hacia otros bounded contexts (Field, Inventory):
-- solo se guardan IDs opacos (parcel_id, drone_id, nozzle_id), ver backend-conventions.md §5.4.

ALTER TABLE mission DROP CONSTRAINT IF EXISTS fk_mission_parcel_id;
ALTER TABLE mission DROP CONSTRAINT IF EXISTS fk_mission_drone_id;
ALTER TABLE mission DROP CONSTRAINT IF EXISTS fk_mission_nozzle_id;
