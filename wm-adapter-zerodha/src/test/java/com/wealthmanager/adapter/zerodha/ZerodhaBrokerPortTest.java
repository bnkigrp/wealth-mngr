package com.wealthmanager.adapter.zerodha;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.PositionType;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ZerodhaBrokerPortTest {

    private MockRestServiceServer mockServer;
    private ZerodhaBrokerPort zerodhaBrokerPort;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        ZerodhaProperties properties =
                new ZerodhaProperties("test-api-key", "test-api-secret", "https://api.kite.trade", null);
        zerodhaBrokerPort = new ZerodhaBrokerPort(builder, properties);
    }

    @Test
    void shouldBuildLoginUrl() {
        assertThat(zerodhaBrokerPort.buildLoginUrl())
                .isEqualTo("https://kite.zerodha.com/connect/login?v=3&api_key=test-api-key");
    }

    @Test
    void shouldExchangeRequestTokenForSession() {
        mockServer
                .expect(requestTo("https://api.kite.trade/session/token"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":{\"user_id\":\"AB1234\",\"access_token\":\"abc-token\"}}",
                        MediaType.APPLICATION_JSON));

        BrokerSession session = zerodhaBrokerPort.exchangeRequestToken("request-token-value");

        assertThat(session.brokerClientId()).isEqualTo("AB1234");
        assertThat(session.accessToken()).isEqualTo("abc-token");
    }

    @Test
    void shouldFetchHoldings() {
        mockServer
                .expect(requestTo("https://api.kite.trade/portfolio/holdings"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":[{\"tradingsymbol\":\"INFY\",\"exchange\":\"NSE\","
                                + "\"isin\":\"INE009A01021\",\"quantity\":10,\"average_price\":1500.5,"
                                + "\"last_price\":1550.75}]}",
                        MediaType.APPLICATION_JSON));

        List<BrokerHolding> holdings = zerodhaBrokerPort.fetchHoldings("abc-token");

        assertThat(holdings).hasSize(1);
        BrokerHolding holding = holdings.get(0);
        assertThat(holding.isin()).isEqualTo("INE009A01021");
        assertThat(holding.tradingSymbol()).isEqualTo("INFY");
        assertThat(holding.exchange()).isEqualTo(Exchange.NSE);
        assertThat(holding.quantity()).isEqualByComparingTo(new BigDecimal("10"));
        assertThat(holding.averagePrice().amount()).isEqualByComparingTo(new BigDecimal("1500.5"));
        assertThat(holding.averagePrice().currency()).isEqualTo("INR");
        assertThat(holding.lastPrice().amount()).isEqualByComparingTo(new BigDecimal("1550.75"));
    }

    @Test
    void shouldFetchPositions() {
        mockServer
                .expect(requestTo("https://api.kite.trade/portfolio/positions"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":{"
                                + "\"net\":[{\"tradingsymbol\":\"INFY\",\"exchange\":\"NSE\",\"quantity\":10,"
                                + "\"average_price\":1500.5,\"last_price\":1550.75}],"
                                + "\"day\":[{\"tradingsymbol\":\"TCS\",\"exchange\":\"NSE\",\"quantity\":5,"
                                + "\"average_price\":3400,\"last_price\":3420.25}]}}",
                        MediaType.APPLICATION_JSON));

        List<BrokerPosition> positions = zerodhaBrokerPort.fetchPositions("abc-token");

        assertThat(positions).hasSize(2);
        BrokerPosition net = positions.stream().filter(p -> p.positionType() == PositionType.NET).findFirst().orElseThrow();
        assertThat(net.tradingSymbol()).isEqualTo("INFY");
        assertThat(net.quantity()).isEqualByComparingTo(new BigDecimal("10"));

        BrokerPosition day = positions.stream().filter(p -> p.positionType() == PositionType.DAY).findFirst().orElseThrow();
        assertThat(day.tradingSymbol()).isEqualTo("TCS");
        assertThat(day.averagePrice().amount()).isEqualByComparingTo(new BigDecimal("3400"));
        assertThat(day.averagePrice().currency()).isEqualTo("INR");
    }
}
