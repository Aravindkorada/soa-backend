-- =====================================================================
-- Apothecary Express — Sample Data Insertion for `orders` and `order_items`
-- Run this script inside MySQL Workbench
-- =====================================================================

-- Step 1: Switch to the order microservice database
CREATE DATABASE IF NOT EXISTS apothecary_orders
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE apothecary_orders;

-- Step 2: Ensure tables exist (in case the Spring Boot service has not run ddl-auto yet)
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_date DATETIME NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    shipping_address TEXT NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_user (user_id),
    INDEX idx_order_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    medicine_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    INDEX idx_item_order (order_id),
    INDEX idx_item_med (medicine_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Step 3: Insert Orders
-- Order 1: Delivered order for User 2 (Jane Customer)
INSERT INTO orders (id, user_id, order_date, total_amount, status, shipping_address, payment_status, created_at, updated_at)
VALUES (
    1,
    2,
    NOW() - INTERVAL 5 DAY,
    61.00,
    'DELIVERED',
    '742 Evergreen Terrace, Sector 4, Springfield',
    'PAID',
    NOW() - INTERVAL 5 DAY,
    NOW() - INTERVAL 4 DAY
) ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), status=VALUES(status);

-- Order 2: Shipped order for User 2
INSERT INTO orders (id, user_id, order_date, total_amount, status, shipping_address, payment_status, created_at, updated_at)
VALUES (
    2,
    2,
    NOW() - INTERVAL 2 DAY,
    45.00,
    'SHIPPED',
    '742 Evergreen Terrace, Sector 4, Springfield',
    'PAID',
    NOW() - INTERVAL 2 DAY,
    NOW() - INTERVAL 1 DAY
) ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), status=VALUES(status);

-- Order 3: Processing order for User 1 (Admin/Staff order)
INSERT INTO orders (id, user_id, order_date, total_amount, status, shipping_address, payment_status, created_at, updated_at)
VALUES (
    3,
    1,
    NOW() - INTERVAL 1 DAY,
    80.75,
    'PROCESSING',
    '10 Downing Street, Health Annex, London',
    'PAID',
    NOW() - INTERVAL 1 DAY,
    NOW() - INTERVAL 1 DAY
) ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), status=VALUES(status);

-- Order 4: Newly placed pending payment order
INSERT INTO orders (id, user_id, order_date, total_amount, status, shipping_address, payment_status, created_at, updated_at)
VALUES (
    4,
    2,
    NOW(),
    25.00,
    'PLACED',
    '742 Evergreen Terrace, Sector 4, Springfield',
    'PENDING',
    NOW(),
    NOW()
) ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), status=VALUES(status);

-- Step 4: Insert Corresponding Order Items
-- Items for Order 1: 2x Paracetamol (12.50 ea = 25.00) + 2x Cetirizine (18.00 ea = 36.00) = 61.00
INSERT INTO order_items (id, order_id, medicine_id, medicine_name, quantity, unit_price, subtotal)
VALUES 
    (1, 1, 1, 'Paracetamol 500mg Tablets', 2, 12.50, 25.00),
    (2, 1, 3, 'Cetirizine 10mg Tablets', 2, 18.00, 36.00)
ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal);

-- Items for Order 2: 1x Amoxicillin 250mg Capsules = 45.00
INSERT INTO order_items (id, order_id, medicine_id, medicine_name, quantity, unit_price, subtotal)
VALUES 
    (3, 2, 2, 'Amoxicillin 250mg Capsules', 1, 45.00, 45.00)
ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal);

-- Items for Order 3: 1x Omeprazole 20mg (32.00) + 1x Metformin 500mg (28.75) + 1x Cetirizine (18.00) = 78.75 (~80.75 with tax/charges)
INSERT INTO order_items (id, order_id, medicine_id, medicine_name, quantity, unit_price, subtotal)
VALUES 
    (4, 3, 6, 'Omeprazole 20mg Delayed-Release', 1, 32.00, 32.00),
    (5, 3, 7, 'Metformin 500mg Extended Release', 1, 28.75, 28.75),
    (6, 3, 5, 'Ibuprofen 400mg Film-Coated Tablets', 1, 20.00, 20.00)
ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal);

-- Items for Order 4: 2x Paracetamol 500mg Tablets = 25.00
INSERT INTO order_items (id, order_id, medicine_id, medicine_name, quantity, unit_price, subtotal)
VALUES 
    (7, 4, 1, 'Paracetamol 500mg Tablets', 2, 12.50, 25.00)
ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal);

-- Step 5: Verification Queries
SELECT * FROM orders;
SELECT * FROM order_items;

-- Step 6: Detailed Join View
SELECT 
    o.id AS order_id,
    o.user_id,
    o.status AS order_status,
    o.payment_status,
    o.total_amount,
    oi.medicine_name,
    oi.quantity,
    oi.unit_price,
    oi.subtotal,
    o.shipping_address,
    o.order_date
FROM orders o
JOIN order_items oi ON o.id = oi.order_id
ORDER BY o.id DESC;
