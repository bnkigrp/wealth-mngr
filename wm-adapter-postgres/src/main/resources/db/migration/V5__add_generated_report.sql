CREATE TABLE generated_report (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY,
    portfolio_id       BIGINT                    NOT NULL,
    report_type        VARCHAR(50)               NOT NULL,
    filename           VARCHAR(255)              NOT NULL,
    content            BYTEA                     NOT NULL,
    generated_at       TIMESTAMP WITH TIME ZONE  NOT NULL,
    CONSTRAINT pk_generated_report PRIMARY KEY (id),
    CONSTRAINT fk_generated_report_portfolio FOREIGN KEY (portfolio_id) REFERENCES portfolio (id)
);

CREATE INDEX idx_generated_report_portfolio_id ON generated_report (portfolio_id);
