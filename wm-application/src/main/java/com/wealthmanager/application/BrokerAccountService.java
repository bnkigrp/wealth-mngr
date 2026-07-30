package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class BrokerAccountService {

    private final UserRepositoryPort userRepositoryPort;
    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final Clock clock;

    public BrokerAccountService(
            UserRepositoryPort userRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            Clock clock) {
        this.userRepositoryPort = userRepositoryPort;
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.clock = clock;
    }

    public BrokerAccount connectBrokerAccount(
            Long userId, BrokerName broker, String clientId, BrokerAccountStatus status) {
        userRepositoryPort.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));
        if (brokerAccountRepositoryPort.findByBrokerAndClientId(broker, clientId).isPresent()) {
            throw new ConflictException("Broker account already exists for " + broker + "/" + clientId);
        }

        Instant now = clock.instant();
        return brokerAccountRepositoryPort.save(
                new BrokerAccount(null, userId, broker, clientId, status, now, now, now));
    }

    public List<BrokerAccount> listBrokerAccounts(Long userId) {
        return brokerAccountRepositoryPort.findByUserId(userId);
    }
}
