package com.wealthmanager.ports;

import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.BrokerOrder;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.BrokerSession;
import java.util.List;

public interface BrokerPort {

    String buildLoginUrl();

    BrokerSession exchangeRequestToken(String requestToken);

    List<BrokerHolding> fetchHoldings(String accessToken);

    List<BrokerPosition> fetchPositions(String accessToken);

    List<BrokerOrder> fetchOrders(String accessToken);
}
