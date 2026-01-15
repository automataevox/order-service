-- Sample seed data for Order Management Microservice
-- Orders
INSERT INTO orders (id, status, customer_email, total_amount, created_at)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'PENDING', 'alice@example.com', 59.98, '2025-12-15 10:00:00'),
    ('22222222-2222-2222-2222-222222222222', 'PAID', 'bob@example.com', 129.97, '2025-12-16 11:30:00'),
    ('33333333-3333-3333-3333-333333333333', 'SHIPPED', 'carol@example.com', 24.99, '2025-12-17 09:15:00');

-- Order Items for Alice
INSERT INTO order_items (id, product_name, quantity, price, order_id)
VALUES
    ('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'Wireless Mouse', 1, 29.99, '11111111-1111-1111-1111-111111111111'),
    ('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'Mechanical Keyboard', 1, 29.99, '11111111-1111-1111-1111-111111111111');

-- Order Items for Bob
INSERT INTO order_items (id, product_name, quantity, price, order_id)
VALUES
    ('bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1', '27-inch Monitor', 1, 129.97, '22222222-2222-2222-2222-222222222222');

-- Order Items for Carol
INSERT INTO order_items (id, product_name, quantity, price, order_id)
VALUES
    ('ccccccc1-cccc-cccc-cccc-ccccccccccc1', 'USB-C Dock', 1, 24.99, '33333333-3333-3333-3333-333333333333');
