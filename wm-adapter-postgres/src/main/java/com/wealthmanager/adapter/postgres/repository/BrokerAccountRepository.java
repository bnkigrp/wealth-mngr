package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.BrokerAccountEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrokerAccountRepository extends JpaRepository<BrokerAccountEntity, Long> {

    List<BrokerAccountEntity> findByUserId(Long userId);
}
