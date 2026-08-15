package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.BrokerAccountMapper;
import com.wealthmanager.adapter.postgres.repository.BrokerAccountRepository;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class BrokerAccountRepositoryAdapter implements BrokerAccountRepositoryPort {

    private final BrokerAccountRepository repository;
    private final BrokerAccountMapper mapper;

    public BrokerAccountRepositoryAdapter(BrokerAccountRepository repository, BrokerAccountMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public BrokerAccount save(BrokerAccount brokerAccount) {
        return mapper.toDomain(repository.save(mapper.toEntity(brokerAccount)));
    }

    @Override
    public Optional<BrokerAccount> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<BrokerAccount> findByUserId(Long userId) {
        return repository.findByUserId(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<BrokerAccount> findByBrokerAndClientId(BrokerName broker, String clientId) {
        return repository.findByBrokerAndClientId(broker, clientId).map(mapper::toDomain);
    }

    @Override
    public List<BrokerAccount> findAllConnected() {
        return repository.findByAccessTokenIsNotNull().stream().map(mapper::toDomain).toList();
    }
}
