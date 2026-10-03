INSERT INTO animals (
    registration_number, arrival_date, weight, origin
) VALUES
      ('A001', '2026-10-01', 100, 'Farm A'),
      ('A002', '2026-10-02', 120, 'Farm B');

  INSERT INTO trays (tray_number, maximum_weight) VALUES
      ('T001', 20),
      ('T002', 20);

  INSERT INTO parts (
      registration_number, weight, part_type,
      animal_registration_number, tray_number
  ) VALUES
      ('PT001', 2, 'loin', 'A001', 'T001'),
      ('PT002', 3, 'loin', 'A002', 'T001'),
      ('PT003', 2, 'loin', 'A001', 'T001'),
      ('PT004', 4, 'ham',  'A001', 'T002');

  INSERT INTO products (registration_number, product_type) VALUES
      ('P001', 'mixed_box'),
      ('P002', 'loin_pack');

  INSERT INTO product_trays (
      product_registration_number, tray_number
  ) VALUES
      ('P001', 'T001'),
      ('P001', 'T002'),
      ('P002', 'T001');