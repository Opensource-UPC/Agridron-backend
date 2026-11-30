-- Inventory & Resource Management: catálogo inicial de productos agroquímicos (DR-003, TU-022).

INSERT INTO agrochemical (
    name, type, active_ingredient, recommended_dose_liters_per_ha,
    stock_liters, minimum_stock_liters, expiration_date, created_at, updated_at, version
) VALUES
    ('Glifosato 480', 'herbicide', 'Glifosato', 2.5, 120, 20, '2027-06-30', NOW(), NOW(), 0),
    ('Imidacloprid 150', 'insecticide', 'Imidacloprid', 1.5, 80, 15, '2027-06-30', NOW(), NOW(), 0),
    ('Cobre 50', 'fungicide', 'Cobre', 2.0, 60, 12, '2027-06-30', NOW(), NOW(), 0)
;
