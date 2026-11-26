INSERT INTO animals (
    registration_number, arrival_date, weight, origin, version
) VALUES
    ('A001', '2026-10-01', 100, 'Farm A', 0),
    ('A002', '2026-10-02', 120, 'Farm B', 0)
ON CONFLICT DO NOTHING;

INSERT INTO trays (tray_number, maximum_weight) VALUES
    ('T001', 20),
    ('T002', 20)
ON CONFLICT DO NOTHING;

INSERT INTO parts (
    registration_number, weight, part_type,
    animal_registration_number, tray_number
) VALUES
    ('PT001', 2, 'loin', 'A001', 'T001'),
    ('PT002', 3, 'loin', 'A002', 'T001'),
    ('PT003', 2, 'loin', 'A001', 'T001'),
    ('PT004', 4, 'ham',  'A001', 'T002')
ON CONFLICT DO NOTHING;

INSERT INTO products (registration_number, product_type) VALUES
    ('P001', 'mixed_box'),
    ('P002', 'loin_pack')
ON CONFLICT DO NOTHING;

INSERT INTO product_trays (
      product_registration_number, tray_number
) VALUES
    ('P001', 'T001'),
    ('P001', 'T002'),
    ('P002', 'T001')
ON CONFLICT DO NOTHING;
