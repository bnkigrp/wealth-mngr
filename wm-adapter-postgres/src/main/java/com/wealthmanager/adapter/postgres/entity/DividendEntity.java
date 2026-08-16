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
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "dividend")
public class DividendEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "security_id", nullable = false)
    private Long securityId;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "amount_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "amount_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable amount;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected DividendEntity() {
    }

    public DividendEntity(
            Long id,
            Long portfolioId,
            Long securityId,
            MoneyEmbeddable amount,
            LocalDate paymentDate,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.portfolioId = portfolioId;
        this.securityId = securityId;
        this.amount = amount;
        this.paymentDate = paymentDate;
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

    public MoneyEmbeddable getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
