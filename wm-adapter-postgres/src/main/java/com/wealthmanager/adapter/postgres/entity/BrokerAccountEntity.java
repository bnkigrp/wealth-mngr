package com.wealthmanager.adapter.postgres.entity;

import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "broker_account")
public class BrokerAccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "broker", nullable = false)
    private BrokerName broker;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BrokerAccountStatus status;

    @Column(name = "access_token")
    private String accessToken;

    @Column(name = "connected_at", nullable = false)
    private Instant connectedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected BrokerAccountEntity() {
    }

    public BrokerAccountEntity(
            Long id,
            Long userId,
            BrokerName broker,
            String clientId,
            BrokerAccountStatus status,
            String accessToken,
            Instant connectedAt,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.broker = broker;
        this.clientId = clientId;
        this.status = status;
        this.accessToken = accessToken;
        this.connectedAt = connectedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public BrokerName getBroker() {
        return broker;
    }

    public String getClientId() {
        return clientId;
    }

    public BrokerAccountStatus getStatus() {
        return status;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public Instant getConnectedAt() {
        return connectedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
