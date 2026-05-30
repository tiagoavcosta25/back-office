DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'user_role') THEN
    CREATE TYPE user_role AS ENUM ('ADMIN', 'READ_ONLY');
  END IF;
END;
$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'session_state') THEN
    CREATE TYPE session_state AS ENUM ('ACTIVE', 'EXPIRED');
  END IF;
END;
$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'order_state') THEN
    CREATE TYPE order_state AS ENUM ('CREATED', 'CANCELED', 'REFUNDED', 'COMPLETED');
  END IF;
END;
$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'license_state') THEN
    CREATE TYPE license_state AS ENUM ('ACTIVE', 'DISABLED');
  END IF;
END;
$$;

CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY,
  role user_role NOT NULL,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS clients (
  id UUID PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sessions (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL,
  ttl int NOT NULL,
  state session_state NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL,
  CONSTRAINT sessions_user_id_fkey
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS products (
  id UUID PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  price NUMERIC(10, 2) NOT NULL,
  currency VARCHAR(3) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS products_price_history (
  id UUID PRIMARY KEY,
  product_id UUID NOT NULL,
  updated_by UUID NOT NULL,
  old_price NUMERIC(10, 2) NOT NULL,
  new_price NUMERIC(10, 2) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  CONSTRAINT products_price_history_product_id_fkey
    FOREIGN KEY (product_id) REFERENCES products (id),
  CONSTRAINT products_price_history_updated_by_fkey
    FOREIGN KEY (updated_by) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS orders (
  id UUID PRIMARY KEY,
  client_id UUID NOT NULL,
  product_id UUID NOT NULL,
  price NUMERIC(10, 2) NOT NULL,
  currency VARCHAR(3) NOT NULL,
  state order_state NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL,
  CONSTRAINT orders_client_id_fkey
    FOREIGN KEY (client_id) REFERENCES clients (id),
  CONSTRAINT orders_product_id_fkey
    FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE TABLE IF NOT EXISTS licenses (
  id UUID PRIMARY KEY,
  order_id UUID NOT NULL UNIQUE,
  license_key UUID NOT NULL UNIQUE,
  state license_state NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL,
  CONSTRAINT licenses_order_id_fkey
    FOREIGN KEY (order_id) REFERENCES orders (id)
);

CREATE INDEX IF NOT EXISTS idx_products_price_history_product_id
  ON products_price_history (product_id);

CREATE INDEX IF NOT EXISTS idx_sessions_user_id
  ON sessions (user_id);

CREATE INDEX IF NOT EXISTS idx_products_price_history_updated_by
  ON products_price_history (updated_by);

CREATE INDEX IF NOT EXISTS idx_orders_client_id
  ON orders (client_id);

CREATE INDEX IF NOT EXISTS idx_orders_product_id
  ON orders (product_id);
