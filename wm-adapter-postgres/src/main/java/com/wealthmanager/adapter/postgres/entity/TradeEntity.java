package com.wealthmanager.adapter.postgres.entity;

import com.wealthmanager.domain.TransactionType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "trade")
public class TradeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "security_id", nullable = false)
    private Long securityId;

    @Column(name = "broker_trade_id", nullable = false)
    private String brokerTradeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(name = "quantity", nullable = false, precision = 20, scale = 8)
    private BigDecimal quantity;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "price_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "price_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable price;

    @Column(name = "traded_at", nullable = false)
    private Instant tradedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TradeEntity() {
    }

    public TradeEntity(
            Long id,
            Long orderId,
            Long portfolioId,
            Long securityId,
            String brokerTradeId,
            TransactionType transactionType,
            BigDecimal quantity,
            MoneyEmbeddable price,
            Instant tradedAt,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.portfolioId = portfolioId;
        this.securityId = securityId;
        this.brokerTradeId = brokerTradeId;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.price = price;
        this.tradedAt = tradedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public Long getSecurityId() {
        return securityId;
    }

    public String getBrokerTradeId() {
        return brokerTradeId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public MoneyEmbeddable getPrice() {
        return price;
    }

    public Instant getTradedAt() {
        return tradedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
