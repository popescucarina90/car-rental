INSERT INTO branches (id, name, city, address) VALUES
(1, 'Bucuresti Centru', 'Bucuresti', 'Bd. Unirii 10'),
(2, 'Cluj Aeroport', 'Cluj-Napoca', 'Str. Traian Vuia 149'),
(3, 'Iasi Gara', 'Iasi', 'Str. Garii 1');

INSERT INTO cars (id, plate_number, brand, model, category, daily_rate, mileage, status, branch_id) VALUES
(1, 'B 101 ABC', 'Dacia', 'Logan', 'ECONOMY', 150.00, 45000, 'AVAILABLE', 1),
(2, 'B 202 XYZ', 'Volkswagen', 'Golf', 'COMPACT', 200.00, 30000, 'AVAILABLE', 1),
(3, 'B 303 SUV', 'Dacia', 'Duster', 'SUV', 250.00, 52000, 'RENTED', 1),
(4, 'CJ 10 DEF', 'Skoda', 'Octavia', 'COMPACT', 210.00, 61000, 'AVAILABLE', 2),
(5, 'CJ 20 GHI', 'BMW', 'Seria 5', 'PREMIUM', 450.00, 22000, 'AVAILABLE', 2),
(6, 'CJ 30 JKL', 'Toyota', 'RAV4', 'SUV', 300.00, 40000, 'MAINTENANCE', 2),
(7, 'IS 11 MNO', 'Renault', 'Clio', 'ECONOMY', 140.00, 58000, 'AVAILABLE', 3),
(8, 'IS 22 PQR', 'Mercedes', 'C-Class', 'PREMIUM', 420.00, 35000, 'AVAILABLE', 3);

INSERT INTO extras (id, name, price_per_day) VALUES
(1, 'Full insurance', 30.00),
(2, 'GPS', 10.00),
(3, 'Child seat', 15.00);

-- License 2 expires soon, so rentals longer than 10 days are rejected (BR-02)
INSERT INTO driving_licenses (id, license_number, issue_date, expiry_date) VALUES
(1, 'RO1234567', '2012-03-10', '2032-03-10'),
(2, 'RO2345678', '2015-07-01', CURRENT_DATE + INTERVAL 10 DAY),
(3, 'RO3456789', '2018-01-20', '2035-01-20');

INSERT INTO customers (id, first_name, last_name, email, phone, birth_date, driving_license_id) VALUES
(1, 'Andrei', 'Popescu', 'andrei.popescu@email.com', '0722111222', '1990-05-14', 1),
(2, 'Maria', 'Ionescu', 'maria.ionescu@email.com', '0733222333', '1993-09-02', 2),
(3, 'Ion', 'Georgescu', 'ion.georgescu@email.com', '0744333444', '1985-11-30', 3);

-- 1: completed, paid and reviewed
-- 2: completed, not paid yet
-- 3: active and 2 days late (late fee on return)
-- 4: reserved in the future
INSERT INTO rentals (id, customer_id, car_id, pickup_branch_id, return_branch_id, start_date, end_date,
                     actual_return_date, status, total_price, late_fee) VALUES
(1, 1, 4, 2, 2, CURRENT_DATE - INTERVAL 30 DAY, CURRENT_DATE - INTERVAL 25 DAY,
 CURRENT_DATE - INTERVAL 25 DAY, 'COMPLETED', 1100.00, 0.00),
(2, 3, 7, 3, 3, CURRENT_DATE - INTERVAL 10 DAY, CURRENT_DATE - INTERVAL 2 DAY,
 CURRENT_DATE - INTERVAL 2 DAY, 'COMPLETED', 1224.00, 0.00),
(3, 2, 3, 1, 2, CURRENT_DATE - INTERVAL 6 DAY, CURRENT_DATE - INTERVAL 2 DAY,
 NULL, 'ACTIVE', 1060.00, 0.00),
(4, 1, 5, 2, 2, CURRENT_DATE + INTERVAL 5 DAY, CURRENT_DATE + INTERVAL 8 DAY,
 NULL, 'RESERVED', 1350.00, 0.00);

INSERT INTO rental_extras (rental_id, extra_id) VALUES
(1, 2),
(2, 1),
(3, 3);

INSERT INTO payments (id, rental_id, amount, method, payment_date) VALUES
(1, 1, 1100.00, 'CARD', CURRENT_DATE - INTERVAL 25 DAY);

INSERT INTO reviews (id, rental_id, rating, comment, review_date) VALUES
(1, 1, 5, 'Clean car and fast pickup.', CURRENT_DATE - INTERVAL 24 DAY);
