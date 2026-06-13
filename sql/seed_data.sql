-- Seed Roles
INSERT INTO roles (role_name) VALUES ('Admin') ON CONFLICT DO NOTHING;
INSERT INTO roles (role_name) VALUES ('Operator') ON CONFLICT DO NOTHING;

-- Seed Admin User (password is 'admin123')
INSERT INTO users (username, password_hash, email, role_id)
VALUES (
    'admin', 
    '$2a$10$N9qo8uLOtvq8N6JtZ.aT6uPZ6aVvVzV7g.g2B8t7qY6O5b8hYh4Xq', 
    'admin@telecom.local', 
    (SELECT role_id FROM roles WHERE role_name = 'Admin')
) ON CONFLICT DO NOTHING;

-- Seed Operator User (password is 'operator123')
INSERT INTO users (username, password_hash, email, role_id)
VALUES (
    'operator', 
    '$2a$10$eH4K07X38iG9H1e3o8u.NuQ6aVvVzV7g.g2B8t7qY6O5b8hYh4Xq', 
    'operator@telecom.local', 
    (SELECT role_id FROM roles WHERE role_name = 'Operator')
) ON CONFLICT DO NOTHING;

-- Seed Sample Customers
INSERT INTO customers (first_name, last_name, email, phone_number) VALUES
('John', 'Doe', 'john.doe@gmail.com', '+1234567890'),
('Jane', 'Smith', 'jane.smith@yahoo.com', '+1987654321'),
('Robert', 'Johnson', 'robert.j@outlook.com', '+1122334455')
ON CONFLICT DO NOTHING;

-- Seed Sample Service Catalog
INSERT INTO service_catalog (service_name, description, monthly_price, status) VALUES
('Fiber Internet 100Mbps', 'High speed fiber broadband internet with unlimited download/upload.', 30.00, 'ACTIVE'),
('Fiber Internet 1Gbps', 'Ultra-fast gigabit fiber broadband for power users and smart homes.', 75.00, 'ACTIVE'),
('5G Mobile Premium', 'Unlimited 5G mobile data, calls, and SMS with high speed roaming.', 45.00, 'ACTIVE'),
('4G Mobile Starter', 'Basic 4G mobile plan with 10GB data and 500 minutes.', 15.00, 'ACTIVE'),
('IPTV Premium HD', '150+ HD channels including sports, news, and entertainment with catch-up.', 25.00, 'ACTIVE')
ON CONFLICT DO NOTHING;
