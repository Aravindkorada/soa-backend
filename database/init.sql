-- =====================================================================
-- Apothecary Express — Database Initialization Script
-- Creates individual schemas for each microservice to maintain strict bounded contexts
-- =====================================================================

CREATE DATABASE IF NOT EXISTS apothecary_users
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS apothecary_medicines
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS apothecary_orders
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Grant permissions (if running in Docker or dedicated database user)
-- GRANT ALL PRIVILEGES ON apothecary_users.* TO 'root'@'%';
-- GRANT ALL PRIVILEGES ON apothecary_medicines.* TO 'root'@'%';
-- GRANT ALL PRIVILEGES ON apothecary_orders.* TO 'root'@'%';
-- FLUSH PRIVILEGES;

SELECT 'Databases apothecary_users, apothecary_medicines, apothecary_orders initialized successfully!' AS Status;
