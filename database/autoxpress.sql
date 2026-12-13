-- =====================================================================
-- AutoXpress Uganda Limited: database script
-- Run the WHOLE file in MySQL Workbench (lightning bolt icon).
-- WARNING: it drops and recreates the "autoxpress" database,
-- so running it again resets all data to the sample data below.
-- =====================================================================

DROP DATABASE IF EXISTS autoxpress;
CREATE DATABASE autoxpress CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE autoxpress;

-- ---------------------------------------------------------------------
-- 1. TABLES
-- ---------------------------------------------------------------------

-- Staff who can log in (role decides what they may do)
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password       VARCHAR(100) NOT NULL,            -- plain text (testing only, no hashing)
    full_name      VARCHAR(100) NOT NULL,
    role           ENUM('admin','cashier') NOT NULL
);

-- Who the shop imports from
CREATE TABLE supplier (
    supplier_id    INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    country        ENUM('Italy','Germany','Japan','Kenya','China','Other') NOT NULL,
    phone          VARCHAR(30)  NOT NULL
);

-- Groups of products (Tires, Brakes, ...)
CREATE TABLE category (
    category_id    INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(60) NOT NULL UNIQUE
);

-- The kind of item the shop sells
CREATE TABLE product (
    product_id      INT AUTO_INCREMENT PRIMARY KEY,
    category_id     INT NOT NULL,
    name            VARCHAR(120) NOT NULL,
    brand           VARCHAR(60)  NOT NULL,
    item_condition  ENUM('New','Used') NOT NULL,
    FOREIGN KEY (category_id) REFERENCES category(category_id)
);

-- One delivery of a product (replaces the "4quire" book)
CREATE TABLE stock_batch (
    batch_id        INT AUTO_INCREMENT PRIMARY KEY,
    product_id      INT NOT NULL,
    supplier_id     INT NOT NULL,
    date_received   DATE NOT NULL,
    qty_received    INT NOT NULL CHECK (qty_received > 0),
    qty_remaining   INT NOT NULL CHECK (qty_remaining >= 0),
    unit_cost       DECIMAL(12,2) NOT NULL CHECK (unit_cost >= 0),
    resale_price    DECIMAL(12,2) NOT NULL CHECK (resale_price >= 0),
    FOREIGN KEY (product_id)  REFERENCES product(product_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
);

CREATE TABLE customer (
    customer_id     INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(120) NOT NULL,
    customer_type   ENUM('Individual','Organization') NOT NULL,
    phone           VARCHAR(30)  NOT NULL
);

-- Receipt header (replaces the sales book)
CREATE TABLE sale (
    sale_id         INT AUTO_INCREMENT PRIMARY KEY,
    customer_id     INT NOT NULL,
    user_id         INT NOT NULL,
    sale_date       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_type    ENUM('Cash','Deferred') NOT NULL,
    total_amount    DECIMAL(12,2) NOT NULL CHECK (total_amount >= 0),
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    FOREIGN KEY (user_id)     REFERENCES users(user_id)
);

-- Lines on a receipt: which batch, how many, at what price
CREATE TABLE sale_item (
    sale_item_id    INT AUTO_INCREMENT PRIMARY KEY,
    sale_id         INT NOT NULL,
    batch_id        INT NOT NULL,
    quantity        INT NOT NULL CHECK (quantity > 0),
    unit_price      DECIMAL(12,2) NOT NULL CHECK (unit_price >= 0),
    FOREIGN KEY (sale_id)  REFERENCES sale(sale_id) ON DELETE CASCADE,
    FOREIGN KEY (batch_id) REFERENCES stock_batch(batch_id)
);

-- Money received against a sale (deposit, installments, or full cash payment)
CREATE TABLE payment (
    payment_id      INT AUTO_INCREMENT PRIMARY KEY,
    sale_id         INT NOT NULL,
    payment_date    DATE NOT NULL,
    amount          DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    FOREIGN KEY (sale_id) REFERENCES sale(sale_id) ON DELETE CASCADE
);

-- Tire clinic price list
CREATE TABLE clinic_service (
    service_id      INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    price           DECIMAL(12,2) NOT NULL CHECK (price >= 0)
);

-- Tire clinic jobs (replaces the clinic book)
CREATE TABLE clinic_job (
    job_id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id     INT NOT NULL,
    service_id      INT NOT NULL,
    vehicle_reg     VARCHAR(20) NOT NULL,
    job_date        DATE NOT NULL,
    status          ENUM('Pending','In progress','Completed') NOT NULL DEFAULT 'Pending',
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    FOREIGN KEY (service_id)  REFERENCES clinic_service(service_id)
);

-- ---------------------------------------------------------------------
-- 2. VIEWS (saved queries the Java backend can reuse)
-- ---------------------------------------------------------------------

-- Balance is calculated, never stored, so it can never go out of sync.
CREATE VIEW v_sale_balance AS
SELECT s.sale_id,
       s.customer_id,
       s.sale_date,
       s.payment_type,
       s.total_amount,
       COALESCE(SUM(p.amount), 0)                    AS amount_paid,
       s.total_amount - COALESCE(SUM(p.amount), 0)   AS balance
FROM sale s
LEFT JOIN payment p ON p.sale_id = s.sale_id
GROUP BY s.sale_id, s.customer_id, s.sale_date, s.payment_type, s.total_amount;

-- Total quantity left per product, across all its batches.
CREATE VIEW v_product_stock AS
SELECT pr.product_id,
       pr.name,
       COALESCE(SUM(b.qty_remaining), 0) AS qty_remaining
FROM product pr
LEFT JOIN stock_batch b ON b.product_id = pr.product_id
GROUP BY pr.product_id, pr.name;

-- ---------------------------------------------------------------------
-- 3. SAMPLE DATA
-- ---------------------------------------------------------------------

-- Demo logins:  admin / admin123   and   cashier / cashier123
INSERT INTO users (username, password, full_name, role) VALUES
('admin',   'admin123',   'Shop Manager',    'admin'),
('cashier', 'cashier123', 'Counter Cashier', 'cashier');

INSERT INTO supplier (name, country, phone) VALUES
('Milano Tyre Exports',        'Italy',   '+39 02 5550 1100'),
('Hamburg Auto Parts GmbH',    'Germany', '+49 40 5550 2200'),
('Osaka Used Tyre Traders',    'Japan',   '+81 6 5550 3300'),
('Nairobi Auto Spares',        'Kenya',   '+254 20 555 4400'),
('Guangzhou Auto Parts Co.',   'China',   '+86 20 5550 5500');

INSERT INTO category (name) VALUES
('Tires'), ('Brakes'), ('Filters'), ('Batteries'), ('Oils & Fluids'), ('Other');

INSERT INTO product (category_id, name, brand, item_condition) VALUES
(1, 'Michelin 205/55R16',         'Michelin',   'New'),    -- 1
(1, 'Bridgestone 265/65R17',      'Bridgestone','New'),    -- 2
(1, 'Dunlop 195/65R15',           'Dunlop',     'Used'),   -- 3
(1, 'Falken 225/45R17',           'Falken',     'Used'),   -- 4
(2, 'Bosch Brake Pads (Front)',   'Bosch',      'New'),    -- 5
(3, 'Toyota Hilux Oil Filter',    'Toyota',     'New'),    -- 6
(4, 'Chloride Exide 70Ah Battery','Exide',      'New'),    -- 7
(5, 'Castrol Edge 5W-30 4L',      'Castrol',    'New');    -- 8

-- qty_remaining already reflects the sample sales further below
INSERT INTO stock_batch (product_id, supplier_id, date_received, qty_received, qty_remaining, unit_cost, resale_price) VALUES
(1, 1, '2026-10-05', 40, 36, 380000, 450000),   -- batch 1
(2, 3, '2026-10-12',  6,  4, 520000, 640000),   -- batch 2
(3, 3, '2026-10-12', 60, 52,  90000, 130000),   -- batch 3
(4, 3, '2026-11-02', 30, 26, 150000, 210000),   -- batch 4
(5, 2, '2026-10-20', 10,  9, 120000, 180000),   -- batch 5
(6, 5, '2026-11-10',100, 96,  28000,  45000),   -- batch 6
(7, 4, '2026-11-15',  6,  5, 240000, 320000),   -- batch 7
(8, 4, '2026-11-15', 40, 39,  95000, 140000),   -- batch 8
(1, 1, '2026-11-28', 20, 20, 395000, 470000);   -- batch 9 (same product, newer price)

INSERT INTO customer (name, customer_type, phone) VALUES
('Kampala Transit Co.',     'Organization', '0772 555 101'),   -- 1
('Grace Namukasa',          'Individual',   '0701 555 102'),   -- 2
('Mengo Logistics Ltd.',    'Organization', '0752 555 103'),   -- 3
('David Ssempijja',         'Individual',   '0782 555 104'),   -- 4
('Nakawa Fleet Services',   'Organization', '0772 555 105'),   -- 5
('Ronald Mugisha',          'Individual',   '0706 555 106');   -- 6

-- Sales (user 2 = cashier)
INSERT INTO sale (customer_id, user_id, sale_date, payment_type, total_amount) VALUES
(1, 2, '2026-12-01 09:15:00', 'Cash',     1980000),  -- sale 1
(2, 2, '2026-12-02 11:40:00', 'Cash',      320000),  -- sale 2
(3, 2, '2026-12-03 14:05:00', 'Deferred', 1280000),  -- sale 3
(4, 2, '2026-12-04 10:20:00', 'Cash',      320000),  -- sale 4
(5, 2, '2026-12-05 15:30:00', 'Deferred', 1040000),  -- sale 5
(1, 2, '2026-12-06 12:10:00', 'Deferred',  840000);  -- sale 6

INSERT INTO sale_item (sale_id, batch_id, quantity, unit_price) VALUES
(1, 1, 4, 450000), (1, 6, 4, 45000),     -- 1,800,000 + 180,000
(2, 5, 1, 180000), (2, 8, 1, 140000),    -- 180,000 + 140,000
(3, 2, 2, 640000),                       -- 1,280,000
(4, 7, 1, 320000),                       -- 320,000
(5, 3, 8, 130000),                       -- 1,040,000
(6, 4, 4, 210000);                       -- 840,000

INSERT INTO payment (sale_id, payment_date, amount) VALUES
(1, '2026-12-01', 1980000),   -- cash, paid in full
(2, '2026-12-02',  320000),
(3, '2026-12-03',  500000),   -- deposit, balance 780,000
(4, '2026-12-04',  320000),
(5, '2026-12-05',  400000),   -- deposit
(5, '2026-12-06',  200000);   -- installment, balance 440,000
-- sale 6 has no payment yet: balance 840,000

INSERT INTO clinic_service (name, price) VALUES
('Puncture repair',   10000),
('Tire fitting',      15000),
('Wheel balancing',   20000),
('Wheel alignment',   50000),
('Tire rotation',     15000);

INSERT INTO clinic_job (customer_id, service_id, vehicle_reg, job_date, status) VALUES
(2, 1, 'UBA 123K', '2026-12-05', 'Completed'),
(4, 3, 'UBF 456M', '2026-12-06', 'In progress'),
(1, 4, 'UAX 789P', '2026-12-06', 'Pending'),
(6, 2, 'UBB 321T', '2026-12-07', 'Pending');

-- ---------------------------------------------------------------------
-- 4. QUICK CHECKS (run these to confirm everything worked)
-- ---------------------------------------------------------------------
-- SELECT * FROM v_sale_balance;
-- SELECT * FROM v_product_stock;
