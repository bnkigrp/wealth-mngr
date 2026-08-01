package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerFunds;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import java.util.List;

public class GetBrokerFundsUseCase {

    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final BrokerPort brokerPort;

    public GetBrokerFundsUseCase(BrokerAccountRepositoryPort brokerAccountRepositoryPort, BrokerPort brokerPort) {
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.brokerPort = brokerPort;
    }

    public List<BrokerFunds> getFunds(Long brokerAccountId) {
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }
        return brokerPort.fetchFunds(brokerAccount.accessToken());
    }
}
