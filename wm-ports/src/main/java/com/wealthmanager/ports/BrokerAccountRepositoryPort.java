package com.wealthmanager.ports;

import com.wealthmanager.domain.BrokerAccount;
import java.util.List;
import java.util.Optional;

public interface BrokerAccountRepositoryPort {

    BrokerAccount save(BrokerAccount brokerAccount);

    Optional<BrokerAccount> findById(Long id);

    List<BrokerAccount> findByUserId(Long userId);
}
