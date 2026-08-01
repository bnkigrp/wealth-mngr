package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.SecurityMapper;
import com.wealthmanager.adapter.postgres.repository.SecurityRepository;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class SecurityRepositoryAdapter implements SecurityRepositoryPort {

    private final SecurityRepository repository;
    private final SecurityMapper mapper;

    public SecurityRepositoryAdapter(SecurityRepository repository, SecurityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Security save(Security security) {
        return mapper.toDomain(repository.save(mapper.toEntity(security)));
    }

    @Override
    public Optional<Security> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Security> findByIsin(String isin) {
        return repository.findByIsin(isin).map(mapper::toDomain);
    }

    @Override
    public Optional<Security> findByExchangeAndSymbol(Exchange exchange, String symbol) {
        return repository.findByExchangeAndSymbol(exchange, symbol).map(mapper::toDomain);
    }
}
