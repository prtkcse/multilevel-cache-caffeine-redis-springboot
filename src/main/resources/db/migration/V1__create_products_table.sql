CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(12, 2) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO products (name, description, price)
VALUES
(
    'MacBook Pro',
    'Apple MacBook Pro with M-series processor',
    1999.00
),
(
    'Dell XPS 15',
    'Premium laptop for professional developers',
    1799.00
),
(
    'Samsung Galaxy S25',
    'Samsung flagship Android smartphone',
    999.00
),
(
    'Sony WH-1000XM6',
    'Wireless noise cancelling headphones',
    449.00
),
(
    'Logitech MX Master 4',
    'Advanced wireless productivity mouse',
    119.00
);
