package com.wealthmanager.application;

import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.ports.BrokerPort;

public class ZerodhaLoginUseCase {

    private final BrokerPort brokerPort;
    private final BrokerAccountService brokerAccountService;

    public ZerodhaLoginUseCase(BrokerPort brokerPort, BrokerAccountService brokerAccountService) {
        this.brokerPort = brokerPort;
        this.brokerAccountService = brokerAccountService;
    }

    public String buildLoginUrl() {
        return brokerPort.buildLoginUrl();
    }

    public BrokerAccount completeLogin(Long userId, String requestToken) {
        BrokerSession session = brokerPort.exchangeRequestToken(requestToken);
        return brokerAccountService.recordBrokerSession(userId, BrokerName.ZERODHA, session);
    }
}
