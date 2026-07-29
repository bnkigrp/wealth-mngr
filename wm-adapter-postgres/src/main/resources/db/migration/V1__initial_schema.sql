CREATE TABLE user_account (
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    email          VARCHAR(255)              NOT NULL,
    display_name   VARCHAR(255)              NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_user_account PRIMARY KEY (id),
    CONSTRAINT uk_user_account_email UNIQUE (email)
);

CREATE TABLE broker_account (
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    user_id        BIGINT                    NOT NULL,
    broker         VARCHAR(30)               NOT NULL,
    client_id      VARCHAR(50)               NOT NULL,
    status         VARCHAR(30)               NOT NULL,
    connected_at   TIMESTAMP WITH TIME ZONE  NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_broker_account PRIMARY KEY (id),
    CONSTRAINT fk_broker_account_user FOREIGN KEY (user_id) REFERENCES user_account (id),
    CONSTRAINT uk_broker_account_broker_client UNIQUE (broker, client_id)
);

CREATE INDEX idx_broker_account_user_id ON broker_account (user_id);

CREATE TABLE security (
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    isin           VARCHAR(12)               NOT NULL,
    symbol         VARCHAR(50)               NOT NULL,
    exchange       VARCHAR(10)               NOT NULL,
    name           VARCHAR(255)              NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_security PRIMARY KEY (id),
    CONSTRAINT uk_security_isin UNIQUE (isin),
    CONSTRAINT uk_security_exchange_symbol UNIQUE (exchange, symbol)
);

CREATE TABLE portfolio (
    id             BIGINT GENERATED ALWAYS AS IDENTITY,
    user_id        BIGINT                    NOT NULL,
    name           VARCHAR(100)              NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_portfolio PRIMARY KEY (id),
    CONSTRAINT fk_portfolio_user FOREIGN KEY (user_id) REFERENCES user_account (id),
    CONSTRAINT uk_portfolio_user_name UNIQUE (user_id, name)
);

CREATE INDEX idx_portfolio_user_id ON portfolio (user_id);

CREATE TABLE holding (
    id                       BIGINT GENERATED ALWAYS AS IDENTITY,
    portfolio_id             BIGINT                    NOT NULL,
    security_id              BIGINT                    NOT NULL,
    quantity                 NUMERIC(20, 8)            NOT NULL,
    average_price_amount     NUMERIC(20, 8)            NOT NULL,
    average_price_currency   CHAR(3)                   NOT NULL,
    last_price_amount        NUMERIC(20, 8)            NOT NULL,
    last_price_currency      CHAR(3)                   NOT NULL,
    created_at               TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at               TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_holding PRIMARY KEY (id),
    CONSTRAINT fk_holding_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id),
    CONSTRAINT fk_holding_security FOREIGN KEY (security_id) REFERENCES security (id),
    CONSTRAINT uk_holding_portfolio_security UNIQUE (portfolio_id, security_id)
);

CREATE INDEX idx_holding_portfolio_id ON holding (portfolio_id);
CREATE INDEX idx_holding_security_id ON holding (security_id);

CREATE TABLE position (
    id                       BIGINT GENERATED ALWAYS AS IDENTITY,
    portfolio_id             BIGINT                    NOT NULL,
    security_id              BIGINT                    NOT NULL,
    position_type            VARCHAR(10)               NOT NULL,
    quantity                 NUMERIC(20, 8)            NOT NULL,
    average_price_amount     NUMERIC(20, 8)            NOT NULL,
    average_price_currency   CHAR(3)                   NOT NULL,
    last_price_amount        NUMERIC(20, 8)            NOT NULL,
    last_price_currency      CHAR(3)                   NOT NULL,
    created_at               TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at               TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_position PRIMARY KEY (id),
    CONSTRAINT fk_position_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id),
    CONSTRAINT fk_position_security FOREIGN KEY (security_id) REFERENCES security (id),
    CONSTRAINT uk_position_portfolio_security_type UNIQUE (portfolio_id, security_id, position_type)
);

CREATE INDEX idx_position_portfolio_id ON position (portfolio_id);
CREATE INDEX idx_position_security_id ON position (security_id);

CREATE TABLE order_history (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY,
    portfolio_id       BIGINT                    NOT NULL,
    security_id        BIGINT                    NOT NULL,
    broker_order_id    VARCHAR(50)               NOT NULL,
    transaction_type   VARCHAR(10)               NOT NULL,
    order_type         VARCHAR(10)               NOT NULL,
    quantity           NUMERIC(20, 8)            NOT NULL,
    price_amount       NUMERIC(20, 8),
    price_currency     CHAR(3),
    status             VARCHAR(20)               NOT NULL,
    placed_at          TIMESTAMP WITH TIME ZONE  NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_order_history PRIMARY KEY (id),
    CONSTRAINT fk_order_history_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id),
    CONSTRAINT fk_order_history_security FOREIGN KEY (security_id) REFERENCES security (id),
    CONSTRAINT uk_order_history_broker_order_id UNIQUE (broker_order_id)
);

CREATE INDEX idx_order_history_portfolio_id ON order_history (portfolio_id);
CREATE INDEX idx_order_history_security_id ON order_history (security_id);
CREATE INDEX idx_order_history_status ON order_history (status);

CREATE TABLE trade (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY,
    order_id           BIGINT,
    portfolio_id       BIGINT                    NOT NULL,
    security_id        BIGINT                    NOT NULL,
    broker_trade_id    VARCHAR(50)               NOT NULL,
    transaction_type   VARCHAR(10)               NOT NULL,
    quantity           NUMERIC(20, 8)            NOT NULL,
    price_amount       NUMERIC(20, 8)            NOT NULL,
    price_currency     CHAR(3)                   NOT NULL,
    traded_at          TIMESTAMP WITH TIME ZONE  NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_trade PRIMARY KEY (id),
    CONSTRAINT fk_trade_order FOREIGN KEY (order_id) REFERENCES order_history (id),
    CONSTRAINT fk_trade_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id),
    CONSTRAINT fk_trade_security FOREIGN KEY (security_id) REFERENCES security (id),
    CONSTRAINT uk_trade_broker_trade_id UNIQUE (broker_trade_id)
);

CREATE INDEX idx_trade_order_id ON trade (order_id);
CREATE INDEX idx_trade_portfolio_id ON trade (portfolio_id);
CREATE INDEX idx_trade_security_id ON trade (security_id);
CREATE INDEX idx_trade_traded_at ON trade (traded_at);

CREATE TABLE portfolio_snapshot (
    id                            BIGINT GENERATED ALWAYS AS IDENTITY,
    portfolio_id                  BIGINT                    NOT NULL,
    snapshot_date                 DATE                      NOT NULL,
    total_value_amount            NUMERIC(20, 8)            NOT NULL,
    total_value_currency          CHAR(3)                   NOT NULL,
    total_investment_amount       NUMERIC(20, 8)            NOT NULL,
    total_investment_currency     CHAR(3)                   NOT NULL,
    total_pnl_amount              NUMERIC(20, 8)            NOT NULL,
    total_pnl_currency            CHAR(3)                   NOT NULL,
    created_at                    TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_portfolio_snapshot PRIMARY KEY (id),
    CONSTRAINT fk_portfolio_snapshot_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id),
    CONSTRAINT uk_portfolio_snapshot_portfolio_date UNIQUE (portfolio_id, snapshot_date)
);

CREATE INDEX idx_portfolio_snapshot_portfolio_id ON portfolio_snapshot (portfolio_id);
CREATE INDEX idx_portfolio_snapshot_date ON portfolio_snapshot (snapshot_date);
