DROP DATABASE IF EXISTS autoxpress;
CREATE DATABASE autoxpress;
USE autoxpress;

CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password       VARCHAR(100) NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    role           ENUM('admin','cashier') NOT NULL
);

CREATE TABLE supplier (
    supplier_id    INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    country        ENUM('Italy','Germany','Japan','Kenya','China','Other') NOT NULL,
    phone          VARCHAR(30)  NOT NULL
);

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

CREATE TABLE sale_item (
    sale_item_id    INT AUTO_INCREMENT PRIMARY KEY,
    sale_id         INT NOT NULL,
    batch_id        INT NOT NULL,
    quantity        INT NOT NULL CHECK (quantity > 0),
    unit_price      DECIMAL(12,2) NOT NULL CHECK (unit_price >= 0),
    FOREIGN KEY (sale_id)  REFERENCES sale(sale_id) ON DELETE CASCADE,
    FOREIGN KEY (batch_id) REFERENCES stock_batch(batch_id)
);

CREATE TABLE payment (
    payment_id      INT AUTO_INCREMENT PRIMARY KEY,
    sale_id         INT NOT NULL,
    payment_date    DATE NOT NULL,
    amount          DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    FOREIGN KEY (sale_id) REFERENCES sale(sale_id) ON DELETE CASCADE
);

CREATE TABLE clinic_service (
    service_id      INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    price           DECIMAL(12,2) NOT NULL CHECK (price >= 0)
);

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

CREATE VIEW v_product_stock AS
SELECT pr.product_id,
       pr.name,
       COALESCE(SUM(b.qty_remaining), 0) AS qty_remaining
FROM product pr
LEFT JOIN stock_batch b ON b.product_id = pr.product_id
GROUP BY pr.product_id, pr.name;

INSERT INTO users (username, password, full_name, role) VALUES
('admin',   'admin123',   'Yahaya Barayavuga',    'admin'),
('cashier', 'cashier123', 'Aisha Amina', 'cashier');

INSERT INTO supplier (name, country, phone) VALUES
('Milano Tyre Exports',        'Italy',   '+39 02 5550 1100'),
('Hamburg Auto Parts GmbH',    'Germany', '+49 40 5550 2200'),
('Osaka Used Tyre Traders',    'Japan',   '+81 6 5550 3300'),
('Nairobi Auto Spares',        'Kenya',   '+254 20 555 4400'),
('Guangzhou Auto Parts Co.',   'China',   '+86 20 5550 5500');

INSERT INTO category (name) VALUES
('Tires'), ('Brakes'), ('Filters'), ('Batteries'), ('Oils & Fluids'), ('Other');

INSERT INTO product (category_id, name, brand, item_condition) VALUES
(1, 'Michelin 205/55R16',         'Michelin',   'New'),
(1, 'Bridgestone 265/65R17',      'Bridgestone','New'),
(1, 'Dunlop 195/65R15',           'Dunlop',     'Used'),
(1, 'Falken 225/45R17',           'Falken',     'Used'),
(2, 'Bosch Brake Pads (Front)',   'Bosch',      'New'),
(3, 'Toyota Hilux Oil Filter',    'Toyota',     'New'),
(4, 'Chloride Exide 70Ah Battery','Exide',      'New'),
(5, 'Castrol Edge 5W-30 4L',      'Castrol',    'New');    -- 8


INSERT INTO stock_batch (product_id, supplier_id, date_received, qty_received, qty_remaining, unit_cost, resale_price) VALUES
(1, 1, '2026-10-05', 40, 36, 380000, 450000),
(2, 3, '2026-10-12',  6,  4, 520000, 640000),
(3, 3, '2026-10-12', 60, 52,  90000, 130000),
(4, 3, '2026-11-02', 30, 26, 150000, 210000),
(5, 2, '2026-10-20', 10,  9, 120000, 180000),
(6, 5, '2026-11-10',100, 96,  28000,  45000),
(7, 4, '2026-11-15',  6,  5, 240000, 320000),
(8, 4, '2026-11-15', 40, 39,  95000, 140000),
(1, 1, '2026-11-28', 20, 20, 395000, 470000);

INSERT INTO customer (name, customer_type, phone) VALUES
('Kampala Transit Co.',     'Organization', '0772 555 101'),
('Grace Namukasa',          'Individual',   '0701 555 102'),
('Mengo Logistics Ltd.',    'Organization', '0752 555 103'),
('David Ssempijja',         'Individual',   '0782 555 104'),
('Nakawa Fleet Services',   'Organization', '0772 555 105'),
('Ronald Mugisha',          'Individual',   '0706 555 106');

INSERT INTO sale (customer_id, user_id, sale_date, payment_type, total_amount) VALUES
(1, 2, '2026-12-01 09:15:00', 'Cash',     1980000),
(2, 2, '2026-12-02 11:40:00', 'Cash',      320000),
(3, 2, '2026-12-03 14:05:00', 'Deferred', 1280000),
(4, 2, '2026-12-04 10:20:00', 'Cash',      320000),
(5, 2, '2026-12-05 15:30:00', 'Deferred', 1040000),
(1, 2, '2026-12-06 12:10:00', 'Deferred',  840000);

INSERT INTO sale_item (sale_id, batch_id, quantity, unit_price) VALUES
(1, 1, 4, 450000), (1, 6, 4, 45000),
(2, 5, 1, 180000), (2, 8, 1, 140000),
(3, 2, 2, 640000),
(4, 7, 1, 320000),
(5, 3, 8, 130000),
(6, 4, 4, 210000);

INSERT INTO payment (sale_id, payment_date, amount) VALUES
(1, '2026-12-01', 1980000),
(2, '2026-12-02',  320000),
(3, '2026-12-03',  500000),
(4, '2026-12-04',  320000),
(5, '2026-12-05',  400000),
(5, '2026-12-06',  200000);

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

SELECT * FROM v_sale_balance;
SELECT * FROM v_product_stock;
