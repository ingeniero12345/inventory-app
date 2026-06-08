-- =============================================================
-- V1__initial_schema.sql  –  Inventory Management System
-- =============================================================

-- ROLES
CREATE TABLE roles (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(200),
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- USERS
CREATE TABLE users (
    id         BIGSERIAL    PRIMARY KEY,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    name       VARCHAR(100) NOT NULL,
    role_id    BIGINT       NOT NULL REFERENCES roles(id),
    active     BOOLEAN      DEFAULT TRUE,
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- COMPANIES (EMPRESA)
CREATE TABLE companies (
    nit        VARCHAR(20)  PRIMARY KEY,
    name       VARCHAR(200) NOT NULL,
    address    VARCHAR(300),
    phone      VARCHAR(20),
    created_by BIGINT       REFERENCES users(id),
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- CATEGORIES
CREATE TABLE categories (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(300),
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- PRODUCTS
CREATE TABLE products (
    id               BIGSERIAL      PRIMARY KEY,
    code             VARCHAR(50)    NOT NULL UNIQUE,
    name             VARCHAR(200)   NOT NULL,
    characteristics  TEXT,
    price_cop        NUMERIC(15,2)  NOT NULL DEFAULT 0,
    price_usd        NUMERIC(15,2),
    price_eur        NUMERIC(15,2),
    price_gbp        NUMERIC(15,2),
    company_nit      VARCHAR(20)    NOT NULL REFERENCES companies(nit),
    active           BOOLEAN        DEFAULT TRUE,
    created_at       TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);

-- PRODUCT ↔ CATEGORIES  (Many-to-Many)
CREATE TABLE product_categories (
    product_id  BIGINT NOT NULL REFERENCES products(id)   ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (product_id, category_id)
);

-- INVENTORY
CREATE TABLE inventory (
    id          BIGSERIAL   PRIMARY KEY,
    product_id  BIGINT      NOT NULL REFERENCES products(id),
    company_nit VARCHAR(20) NOT NULL REFERENCES companies(nit),
    quantity    INTEGER     NOT NULL DEFAULT 0,
    min_stock   INTEGER              DEFAULT 0,
    created_at  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (product_id, company_nit)
);

-- CUSTOMERS (CLIENTES)
CREATE TABLE customers (
    id              BIGSERIAL    PRIMARY KEY,
    document_number VARCHAR(30)  NOT NULL UNIQUE,
    document_type   VARCHAR(20)  NOT NULL DEFAULT 'CC',
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(150),
    phone           VARCHAR(20),
    address         VARCHAR(300),
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ORDERS (ORDENES)  – un Cliente puede tener múltiples Órdenes
CREATE TABLE orders (
    id           BIGSERIAL      PRIMARY KEY,
    order_number VARCHAR(30)    NOT NULL UNIQUE,
    customer_id  BIGINT         NOT NULL REFERENCES customers(id),
    company_nit  VARCHAR(20)    NOT NULL REFERENCES companies(nit),
    status       VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    total_amount NUMERIC(15,2)  NOT NULL DEFAULT 0,
    currency     VARCHAR(5)     NOT NULL DEFAULT 'COP',
    notes        TEXT,
    created_by   BIGINT         REFERENCES users(id),
    created_at   TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);

-- ORDER_ITEMS  – una Orden puede tener múltiples Productos
CREATE TABLE order_items (
    id         BIGSERIAL     PRIMARY KEY,
    order_id   BIGINT        NOT NULL REFERENCES orders(id)   ON DELETE CASCADE,
    product_id BIGINT        NOT NULL REFERENCES products(id),
    quantity   INTEGER       NOT NULL,
    unit_price NUMERIC(15,2) NOT NULL,
    currency   VARCHAR(5)    NOT NULL DEFAULT 'COP',
    subtotal   NUMERIC(15,2) NOT NULL
);

-- INDEXES
CREATE INDEX idx_users_email        ON users(email);
CREATE INDEX idx_products_code      ON products(code);
CREATE INDEX idx_products_company   ON products(company_nit);
CREATE INDEX idx_inventory_company  ON inventory(company_nit);
CREATE INDEX idx_inventory_product  ON inventory(product_id);
CREATE INDEX idx_orders_customer    ON orders(customer_id);
CREATE INDEX idx_orders_company     ON orders(company_nit);
CREATE INDEX idx_orders_status      ON orders(status);
CREATE INDEX idx_order_items_order  ON order_items(order_id);
