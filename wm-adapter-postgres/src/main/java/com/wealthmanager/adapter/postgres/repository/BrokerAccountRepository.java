package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.BrokerAccountEntity;
import com.wealthmanager.domain.BrokerName;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrokerAccountRepository extends JpaRepository<BrokerAccountEntity, Long> {

    List<BrokerAccountEntity> findByUserId(Long userId);

    Optional<BrokerAccountEntity> findByBrokerAndClientId(BrokerName broker, String clientId);

    List<BrokerAccountEntity> findByAccessTokenIsNotNull();
}
