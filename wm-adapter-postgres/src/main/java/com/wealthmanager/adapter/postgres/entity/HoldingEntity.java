package com.wealthmanager.adapter.postgres.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "holding")
public class HoldingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "security_id", nullable = false)
    private Long securityId;

    @Column(name = "quantity", nullable = false, precision = 20, scale = 8)
    private BigDecimal quantity;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "average_price_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "average_price_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable averagePrice;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "last_price_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "last_price_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable lastPrice;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected HoldingEntity() {
    }

    public HoldingEntity(
            Long id,
            Long portfolioId,
            Long securityId,
            BigDecimal quantity,
            MoneyEmbeddable averagePrice,
            MoneyEmbeddable lastPrice,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.portfolioId = portfolioId;
        this.securityId = securityId;
        this.quantity = quantity;
        this.averagePrice = averagePrice;
        this.lastPrice = lastPrice;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public Long getSecurityId() {
        return securityId;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public MoneyEmbeddable getAveragePrice() {
        return averagePrice;
    }

    public MoneyEmbeddable getLastPrice() {
        return lastPrice;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
