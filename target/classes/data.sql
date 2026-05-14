-- Customers
INSERT INTO customers (customer_name, mobile_number, email, address, gst_number, active, created_at, updated_at) VALUES
('Rajesh Timber Works', '9876543210', 'rajesh@timberworks.com', '123 Main Road, Chennai', '33AABCT1234F1ZV', true, NOW(), NOW()),
('Kumar Wood Industries', '9876543211', 'kumar@woodind.com', '456 Industrial Area, Coimbatore', '33BBWKT5678G2ZW', true, NOW(), NOW()),
('Priya Furniture Hub', '9876543212', 'priya@furniturehub.com', '789 Market St, Bangalore', '29CCPFH9012H3ZX', true, NOW(), NOW()),
('Chennai Plywoods Pvt Ltd', '9876543213', 'info@chennaiply.com', '321 Anna Nagar, Chennai', '33DDCPL3456I4ZY', true, NOW(), NOW()),
('Southern Wood Crafts', '9876543214', 'south@woodcrafts.com', '654 Nehru St, Madurai', '33EESWC7890J5ZZ', true, NOW(), NOW()),
('Royal Timber Agency', '9876543215', 'royal@timber.com', '987 Gandhi Rd, Salem', '33FFRTA2345K6AA', true, NOW(), NOW()),
('Metro Wood Suppliers', '9876543216', 'metro@woodsupply.com', '147 MG Road, Hyderabad', '36GGMWS6789L7BB', true, NOW(), NOW()),
('Lakshmi Saw Mill', '9876543217', 'lakshmi@sawmill.com', '258 Lake View, Trichy', '33HHLSM0123M8CC', true, NOW(), NOW()),
('Ganesh Interiors', '9876543218', 'ganesh@interiors.com', '369 Park Avenue, Pune', '27IIGNI4567N9DD', true, NOW(), NOW()),
('Sunrise Timber Depot', '9876543219', 'sunrise@timber.com', '741 Sunrise Colony, Vizag', '37JJSTD8901O0EE', true, NOW(), NOW()),
('Apex Wood Trading', '9876543220', 'apex@woodtrade.com', '852 Trade Center, Delhi', '07KKAPW2345P1FF', true, NOW(), NOW()),
('Sai Plywood House', '9876543221', 'sai@plyhouse.com', '963 Temple St, Tirupati', '37LLSPH6789Q2GG', true, NOW(), NOW()),
('New India Timbers', '9876543222', 'newIndia@timbers.com', '174 Independence Rd, Mumbai', '27MMNIT0123R3HH', true, NOW(), NOW()),
('Balu Wood Works', '9876543223', 'balu@woodworks.com', '285 Cross St, Erode', '33NNBWW4567S4II', true, NOW(), NOW()),
('Green Forest Suppliers', '9876543224', 'green@forest.com', '396 Forest Rd, Ooty', '33OOGFS8901T5JJ', true, NOW(), NOW());

-- Products
INSERT INTO products (product_name, category, unit_price, gst_percentage, stock_quantity, active, created_at, updated_at) VALUES
('Teak Wood Plank 6ft', 'Teak', 4500.00, 18.00, 100, true, NOW(), NOW()),
('Teak Wood Plank 8ft', 'Teak', 6000.00, 18.00, 80, true, NOW(), NOW()),
('Teak Wood Log', 'Teak', 12000.00, 18.00, 30, true, NOW(), NOW()),
('Rosewood Panel 4x8', 'Rosewood', 8500.00, 18.00, 50, true, NOW(), NOW()),
('Rosewood Beam 10ft', 'Rosewood', 15000.00, 18.00, 20, true, NOW(), NOW()),
('Pine Wood Plank 6ft', 'Pine', 1500.00, 12.00, 200, true, NOW(), NOW()),
('Pine Wood Board 4x4', 'Pine', 1200.00, 12.00, 150, true, NOW(), NOW()),
('Plywood Sheet 4x8 (18mm)', 'Plywood', 2200.00, 18.00, 300, true, NOW(), NOW()),
('Plywood Sheet 4x8 (12mm)', 'Plywood', 1800.00, 18.00, 250, true, NOW(), NOW()),
('Plywood Sheet 4x8 (6mm)', 'Plywood', 1200.00, 18.00, 200, true, NOW(), NOW()),
('MDF Board 4x8', 'MDF', 1600.00, 18.00, 180, true, NOW(), NOW()),
('MDF Board 4x6', 'MDF', 1200.00, 18.00, 120, true, NOW(), NOW()),
('Sal Wood Beam 8ft', 'Sal', 3500.00, 12.00, 60, true, NOW(), NOW()),
('Sal Wood Plank 6ft', 'Sal', 2500.00, 12.00, 90, true, NOW(), NOW()),
('Cedar Wood Log', 'Cedar', 9000.00, 18.00, 25, true, NOW(), NOW()),
('Cedar Wood Plank 6ft', 'Cedar', 5500.00, 18.00, 40, true, NOW(), NOW()),
('Particle Board 4x8', 'Particle Board', 900.00, 18.00, 500, true, NOW(), NOW()),
('Block Board 4x8', 'Block Board', 2800.00, 18.00, 100, true, NOW(), NOW()),
('Veneer Sheet (Teak)', 'Veneer', 600.00, 18.00, 400, true, NOW(), NOW()),
('Veneer Sheet (Walnut)', 'Veneer', 800.00, 18.00, 300, true, NOW(), NOW()),
('Bamboo Panel 4x8', 'Bamboo', 1400.00, 5.00, 150, true, NOW(), NOW()),
('Rubber Wood Plank 6ft', 'Rubber Wood', 1800.00, 12.00, 120, true, NOW(), NOW()),
('Mahogany Plank 6ft', 'Mahogany', 7000.00, 18.00, 35, true, NOW(), NOW()),
('Deodar Wood Beam 8ft', 'Deodar', 4000.00, 12.00, 45, true, NOW(), NOW()),
('Neem Wood Log', 'Neem', 2000.00, 12.00, 55, true, NOW(), NOW());

-- Reminder Config
INSERT INTO reminder_config (name, interval_days, enabled, created_at) VALUES
('First Reminder', 3, true, NOW()),
('Second Reminder', 7, true, NOW()),
('Final Reminder', 14, true, NOW());
