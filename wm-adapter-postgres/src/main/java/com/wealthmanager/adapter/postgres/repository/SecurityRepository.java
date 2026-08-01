package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.SecurityEntity;
import com.wealthmanager.domain.Exchange;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityRepository extends JpaRepository<SecurityEntity, Long> {

    Optional<SecurityEntity> findByIsin(String isin);

    Optional<SecurityEntity> findByExchangeAndSymbol(Exchange exchange, String symbol);
}
