package com.wealthmanager.adapter.postgres.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "generated_report")
public class GeneratedReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "report_type", nullable = false)
    private String reportType;

    @Column(name = "filename", nullable = false)
    private String filename;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "content", nullable = false)
    private byte[] content;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    protected GeneratedReportEntity() {
    }

    public GeneratedReportEntity(
            Long id, Long portfolioId, String reportType, String filename, byte[] content, Instant generatedAt) {
        this.id = id;
        this.portfolioId = portfolioId;
        this.reportType = reportType;
        this.filename = filename;
        this.content = content;
        this.generatedAt = generatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public String getReportType() {
        return reportType;
    }

    public String getFilename() {
        return filename;
    }

    public byte[] getContent() {
        return content;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
