package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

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
                new BrokerAccount(null, userId, broker, clientId, status, null, now, now, now));
    }

    public List<BrokerAccount> listBrokerAccounts(Long userId) {
        return brokerAccountRepositoryPort.findByUserId(userId);
    }

    public BrokerAccount recordBrokerSession(Long userId, BrokerName broker, BrokerSession session) {
        userRepositoryPort.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Instant now = clock.instant();
        Optional<BrokerAccount> existing =
                brokerAccountRepositoryPort.findByBrokerAndClientId(broker, session.brokerClientId());
        BrokerAccount toSave = existing
                .map(current -> new BrokerAccount(
                        current.id(),
                        current.userId(),
                        current.broker(),
                        current.clientId(),
                        BrokerAccountStatus.ACTIVE,
                        session.accessToken(),
                        now,
                        current.createdAt(),
                        now))
                .orElseGet(() -> new BrokerAccount(
                        null,
                        userId,
                        broker,
                        session.brokerClientId(),
                        BrokerAccountStatus.ACTIVE,
                        session.accessToken(),
                        now,
                        now,
                        now));
        return brokerAccountRepositoryPort.save(toSave);
    }
}
