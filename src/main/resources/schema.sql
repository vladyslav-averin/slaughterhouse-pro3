CREATE TABLE IF NOT EXISTS animals (
      registration_number TEXT PRIMARY KEY NOT NULL,
      arrival_date TEXT NOT NULL,
      weight REAL NOT NULL CHECK (weight > 0),
      origin TEXT NOT NULL
  );

  CREATE TABLE IF NOT EXISTS trays (
      tray_number TEXT PRIMARY KEY NOT NULL,
      maximum_weight REAL NOT NULL CHECK (maximum_weight > 0)
  );

CREATE TABLE IF NOT EXISTS parts (
      registration_number TEXT PRIMARY KEY NOT NULL,
      weight REAL NOT NULL CHECK (weight > 0),
      part_type TEXT NOT NULL,
      animal_registration_number TEXT NOT NULL,
      tray_number TEXT,
      FOREIGN KEY (animal_registration_number)
          REFERENCES animals (registration_number),
      FOREIGN KEY (tray_number)
          REFERENCES trays (tray_number)
  );

CREATE TABLE IF NOT EXISTS products (
      registration_number TEXT PRIMARY KEY NOT NULL,
      product_type TEXT NOT NULL
  );

  CREATE TABLE IF NOT EXISTS product_trays (
      product_registration_number TEXT NOT NULL,
      tray_number TEXT NOT NULL,
      PRIMARY KEY (product_registration_number, tray_number),
      FOREIGN KEY (product_registration_number)
          REFERENCES products (registration_number),
      FOREIGN KEY (tray_number)
          REFERENCES trays (tray_number)
  );