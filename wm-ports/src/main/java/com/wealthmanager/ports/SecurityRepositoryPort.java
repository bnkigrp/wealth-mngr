package com.wealthmanager.ports;

import com.wealthmanager.domain.Security;
import java.util.Optional;

public interface SecurityRepositoryPort {

    Security save(Security security);

    Optional<Security> findById(Long id);

    Optional<Security> findByIsin(String isin);
}
