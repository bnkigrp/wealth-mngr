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
@Table(name = "portfolio_snapshot")
public class PortfolioSnapshotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "total_value_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "total_value_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable totalValue;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "total_investment_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "total_investment_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable totalInvestment;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "total_pnl_amount", nullable = false, precision = 20, scale = 8)),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "total_pnl_currency", nullable = false, length = 3))
    })
    private MoneyEmbeddable totalPnl;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PortfolioSnapshotEntity() {
    }

    public PortfolioSnapshotEntity(
            Long id,
            Long portfolioId,
            LocalDate snapshotDate,
            MoneyEmbeddable totalValue,
            MoneyEmbeddable totalInvestment,
            MoneyEmbeddable totalPnl,
            Instant createdAt) {
        this.id = id;
        this.portfolioId = portfolioId;
        this.snapshotDate = snapshotDate;
        this.totalValue = totalValue;
        this.totalInvestment = totalInvestment;
        this.totalPnl = totalPnl;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public LocalDate getSnapshotDate() {
        return snapshotDate;
    }

    public MoneyEmbeddable getTotalValue() {
        return totalValue;
    }

    public MoneyEmbeddable getTotalInvestment() {
        return totalInvestment;
    }

    public MoneyEmbeddable getTotalPnl() {
        return totalPnl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
