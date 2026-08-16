CREATE TABLE dividend (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY,
    portfolio_id       BIGINT                    NOT NULL,
    security_id        BIGINT                    NOT NULL,
    amount_amount      NUMERIC(20, 8)            NOT NULL,
    amount_currency    CHAR(3)                   NOT NULL,
    payment_date       DATE                      NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_dividend PRIMARY KEY (id),
    CONSTRAINT fk_dividend_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id),
    CONSTRAINT fk_dividend_security FOREIGN KEY (security_id) REFERENCES security (id)
);

CREATE INDEX idx_dividend_portfolio_id ON dividend (portfolio_id);
CREATE INDEX idx_dividend_security_id ON dividend (security_id);
CREATE INDEX idx_dividend_payment_date ON dividend (payment_date);
