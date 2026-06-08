-- =============================================================
-- V2__seed_data.sql  –  Initial seed data
-- =============================================================

-- Roles
INSERT INTO roles (name, description) VALUES
    ('ADMIN',    'Administrator – full CRUD access'),
    ('EXTERNAL', 'External user – read-only access');

-- Users (BCrypt strength 12)
-- admin@inventory.com   password: admin123
-- user1@inventory.com   password: user1_123
-- user2@inventory.com   password: user2_123
INSERT INTO users (email, password, name, role_id) VALUES
    ('admin@inventory.com',
     '$2a$12$oFKmiuLlbC62LUWF8kcaiuinAJFpr.xL3AUTh2gZ49cdRaLS1YI8q',
     'System Administrator',
     (SELECT id FROM roles WHERE name = 'ADMIN')),
    ('user1@inventory.com',
     '$2a$12$ffPhtpZ.Ah6o129k9BM1OOWovC6oci6tODmCmGSoYpxIDZo3GG1Fq',
     'External User 1',
     (SELECT id FROM roles WHERE name = 'EXTERNAL')),
    ('user2@inventory.com',
     '$2a$12$nOvEWhO6xiIMxJ.LsxdJiOQdyIAtvHXqH0WNQ09VSoGYatdOGkZhe',
     'External User 2',
     (SELECT id FROM roles WHERE name = 'EXTERNAL'));

-- Default categories
INSERT INTO categories (name, description) VALUES
    ('Electronics',     'Electronic devices and accessories'),
    ('Office Supplies', 'Office and stationery items'),
    ('Furniture',       'Office and home furniture'),
    ('Software',        'Software licenses and subscriptions'),
    ('Services',        'Professional services'),
    ('Raw Materials',   'Raw materials for production'),
    ('Food & Beverage', 'Food and beverage products');

-- Sample company
INSERT INTO companies (nit, name, address, phone, created_by) VALUES
    ('900123456-1',
     'TechCorp S.A.S',
     'Calle 100 #15-20, Bogotá, Colombia',
     '+57 1 234 5678',
     (SELECT id FROM users WHERE email = 'admin@inventory.com'));

-- Sample products
INSERT INTO products (code, name, characteristics, price_cop, price_usd, price_eur, company_nit) VALUES
    ('TECH-001', 'Laptop Pro 15"',   'Intel i7, 16GB RAM, 512GB SSD, 15" FHD',    4500000, 1125.00, 1035.00, '900123456-1'),
    ('TECH-002', 'Wireless Mouse',   'Ergonomic, 2.4GHz, 3-year battery life',       85000,   21.25,   19.55, '900123456-1'),
    ('TECH-003', 'USB-C Hub 7-in-1', '7 ports: HDMI, USB-A x3, SD, MicroSD, PD',   165000,   41.25,   37.95, '900123456-1');

-- Product categories
INSERT INTO product_categories (product_id, category_id)
SELECT p.id, c.id FROM products p, categories c
WHERE p.code = 'TECH-001' AND c.name = 'Electronics';

INSERT INTO product_categories (product_id, category_id)
SELECT p.id, c.id FROM products p, categories c
WHERE p.code = 'TECH-002' AND c.name = 'Electronics';

INSERT INTO product_categories (product_id, category_id)
SELECT p.id, c.id FROM products p, categories c
WHERE p.code = 'TECH-003' AND c.name = 'Electronics';

-- Sample inventory
INSERT INTO inventory (product_id, company_nit, quantity, min_stock)
SELECT id, '900123456-1', 25, 5  FROM products WHERE code = 'TECH-001';
INSERT INTO inventory (product_id, company_nit, quantity, min_stock)
SELECT id, '900123456-1', 50, 10 FROM products WHERE code = 'TECH-002';
INSERT INTO inventory (product_id, company_nit, quantity, min_stock)
SELECT id, '900123456-1', 30, 8  FROM products WHERE code = 'TECH-003';

-- Sample customer
INSERT INTO customers (document_number, document_type, first_name, last_name, email, phone, address)
VALUES ('1234567890', 'CC', 'Juan', 'Pérez', 'juan.perez@email.com', '+57 300 123 4567', 'Carrera 7 #45-30, Bogotá');
