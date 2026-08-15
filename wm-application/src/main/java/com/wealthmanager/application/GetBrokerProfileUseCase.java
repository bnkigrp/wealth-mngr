package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerProfile;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;

public class GetBrokerProfileUseCase {

    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final BrokerPort brokerPort;

    public GetBrokerProfileUseCase(BrokerAccountRepositoryPort brokerAccountRepositoryPort, BrokerPort brokerPort) {
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.brokerPort = brokerPort;
    }

    public BrokerProfile getProfile(Long brokerAccountId) {
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }
        return brokerPort.fetchProfile(brokerAccount.accessToken());
    }
}
