DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS rental_extras;
DROP TABLE IF EXISTS rentals;
DROP TABLE IF EXISTS extras;
DROP TABLE IF EXISTS cars;
DROP TABLE IF EXISTS branches;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS driving_licenses;

CREATE TABLE driving_licenses (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    license_number VARCHAR(20) NOT NULL UNIQUE,
    issue_date     DATE        NOT NULL,
    expiry_date    DATE        NOT NULL
);

CREATE TABLE customers (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name         VARCHAR(50)  NOT NULL,
    last_name          VARCHAR(50)  NOT NULL,
    email              VARCHAR(100) NOT NULL UNIQUE,
    phone              VARCHAR(20)  NOT NULL,
    birth_date         DATE         NOT NULL,
    driving_license_id BIGINT       NOT NULL UNIQUE,
    CONSTRAINT fk_customer_license FOREIGN KEY (driving_license_id) REFERENCES driving_licenses (id)
);

CREATE TABLE branches (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL UNIQUE,
    city    VARCHAR(50)  NOT NULL,
    address VARCHAR(200) NOT NULL
);

CREATE TABLE cars (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate_number VARCHAR(10)    NOT NULL UNIQUE,
    brand        VARCHAR(50)    NOT NULL,
    model        VARCHAR(50)    NOT NULL,
    category     VARCHAR(20)    NOT NULL,
    daily_rate   DECIMAL(10, 2) NOT NULL,
    mileage      INT            NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    branch_id    BIGINT         NOT NULL,
    CONSTRAINT fk_car_branch FOREIGN KEY (branch_id) REFERENCES branches (id)
);

CREATE TABLE extras (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50)    NOT NULL UNIQUE,
    price_per_day DECIMAL(10, 2) NOT NULL
);

CREATE TABLE rentals (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id        BIGINT         NOT NULL,
    car_id             BIGINT         NOT NULL,
    pickup_branch_id   BIGINT         NOT NULL,
    return_branch_id   BIGINT         NOT NULL,
    start_date         DATE           NOT NULL,
    end_date           DATE           NOT NULL,
    actual_return_date DATE,
    status             VARCHAR(20)    NOT NULL,
    total_price        DECIMAL(10, 2) NOT NULL,
    late_fee           DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_rental_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT fk_rental_car FOREIGN KEY (car_id) REFERENCES cars (id),
    CONSTRAINT fk_rental_pickup_branch FOREIGN KEY (pickup_branch_id) REFERENCES branches (id),
    CONSTRAINT fk_rental_return_branch FOREIGN KEY (return_branch_id) REFERENCES branches (id)
);

CREATE TABLE rental_extras (
    rental_id BIGINT NOT NULL,
    extra_id  BIGINT NOT NULL,
    PRIMARY KEY (rental_id, extra_id),
    CONSTRAINT fk_rental_extras_rental FOREIGN KEY (rental_id) REFERENCES rentals (id),
    CONSTRAINT fk_rental_extras_extra FOREIGN KEY (extra_id) REFERENCES extras (id)
);

CREATE TABLE payments (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    rental_id    BIGINT         NOT NULL UNIQUE,
    amount       DECIMAL(10, 2) NOT NULL,
    method       VARCHAR(10)    NOT NULL,
    payment_date DATE           NOT NULL,
    CONSTRAINT fk_payment_rental FOREIGN KEY (rental_id) REFERENCES rentals (id)
);

CREATE TABLE reviews (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    rental_id   BIGINT       NOT NULL UNIQUE,
    rating      INT          NOT NULL,
    comment     VARCHAR(500),
    review_date DATE         NOT NULL,
    CONSTRAINT fk_review_rental FOREIGN KEY (rental_id) REFERENCES rentals (id)
);
