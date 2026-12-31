CREATE TABLE IF NOT EXISTS gold_rates (
    rate_id SERIAL PRIMARY KEY,
    karat VARCHAR(10) NOT NULL CHECK (karat IN ('24K', '22K', '18K')),
    rate_per_gram NUMERIC(12, 2) NOT NULL,
    ltv_cap NUMERIC(5, 4) NOT NULL DEFAULT 0.7500,
    updated_by INT REFERENCES users(user_id),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS loan_applications (
    loan_id SERIAL PRIMARY KEY,
    loan_code VARCHAR(20) UNIQUE NOT NULL,
    customer_id INT NOT NULL REFERENCES users(user_id),
    karat VARCHAR(10) NOT NULL CHECK (karat IN ('24K', '22K', '18K')),
    net_weight_grams NUMERIC(10, 3) NOT NULL,
    principal_amount NUMERIC(14, 2) NOT NULL,
    sanctioned_rate_per_gram NUMERIC(12, 2) NOT NULL,
    sanctioned_ltv NUMERIC(5, 4) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'CLOSED', 'REJECTED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS margin_alerts (
    alert_id SERIAL PRIMARY KEY,
    loan_id INT NOT NULL REFERENCES loan_applications(loan_id),
    new_rate_per_gram NUMERIC(12, 2) NOT NULL,
    collateral_value NUMERIC(14, 2) NOT NULL,
    current_ltv NUMERIC(6, 4) NOT NULL,
    ltv_cap NUMERIC(5, 4) NOT NULL,
    shortfall_amount NUMERIC(14, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'RESOLVED')),
    triggered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP
);
