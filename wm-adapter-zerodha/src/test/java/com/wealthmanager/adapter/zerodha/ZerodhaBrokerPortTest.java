package com.wealthmanager.adapter.zerodha;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.BrokerFunds;
import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.BrokerOrder;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.BrokerProfile;
import com.wealthmanager.domain.BrokerQuote;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.domain.BrokerTrade;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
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

    @Test
    void shouldFetchOrders() {
        mockServer
                .expect(requestTo("https://api.kite.trade/orders"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":["
                                + "{\"order_id\":\"230101000000001\",\"tradingsymbol\":\"INFY\",\"exchange\":\"NSE\","
                                + "\"transaction_type\":\"BUY\",\"order_type\":\"SL-M\",\"quantity\":10,"
                                + "\"price\":0,\"status\":\"COMPLETE\",\"order_timestamp\":\"2026-01-15 09:30:00\"},"
                                + "{\"order_id\":\"230101000000002\",\"tradingsymbol\":\"TCS\",\"exchange\":\"NSE\","
                                + "\"transaction_type\":\"SELL\",\"order_type\":\"LIMIT\",\"quantity\":5,"
                                + "\"price\":3400.5,\"status\":\"TRIGGER PENDING\","
                                + "\"order_timestamp\":\"2026-01-15 10:00:00\"}"
                                + "]}",
                        MediaType.APPLICATION_JSON));

        List<BrokerOrder> orders = zerodhaBrokerPort.fetchOrders("abc-token");

        assertThat(orders).hasSize(2);
        BrokerOrder first = orders.get(0);
        assertThat(first.brokerOrderId()).isEqualTo("230101000000001");
        assertThat(first.orderType()).isEqualTo(OrderType.SL_M);
        assertThat(first.transactionType()).isEqualTo(TransactionType.BUY);
        assertThat(first.status()).isEqualTo(OrderStatus.COMPLETE);
        assertThat(first.price()).isNull();
        assertThat(first.placedAt()).isEqualTo(Instant.parse("2026-01-15T04:00:00Z"));

        BrokerOrder second = orders.get(1);
        assertThat(second.status()).isEqualTo(OrderStatus.OPEN);
        assertThat(second.price().amount()).isEqualByComparingTo(new BigDecimal("3400.5"));
        assertThat(second.price().currency()).isEqualTo("INR");
    }

    @Test
    void shouldFetchTrades() {
        mockServer
                .expect(requestTo("https://api.kite.trade/trades"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":["
                                + "{\"trade_id\":\"1001\",\"order_id\":\"230101000000001\",\"tradingsymbol\":\"INFY\","
                                + "\"exchange\":\"NSE\",\"transaction_type\":\"BUY\",\"quantity\":10,"
                                + "\"average_price\":1500.5,\"fill_timestamp\":\"2026-01-15 09:30:00\"}"
                                + "]}",
                        MediaType.APPLICATION_JSON));

        List<BrokerTrade> trades = zerodhaBrokerPort.fetchTrades("abc-token");

        assertThat(trades).hasSize(1);
        BrokerTrade trade = trades.get(0);
        assertThat(trade.brokerTradeId()).isEqualTo("1001");
        assertThat(trade.brokerOrderId()).isEqualTo("230101000000001");
        assertThat(trade.tradingSymbol()).isEqualTo("INFY");
        assertThat(trade.exchange()).isEqualTo(Exchange.NSE);
        assertThat(trade.transactionType()).isEqualTo(TransactionType.BUY);
        assertThat(trade.quantity()).isEqualByComparingTo(new BigDecimal("10"));
        assertThat(trade.price().amount()).isEqualByComparingTo(new BigDecimal("1500.5"));
        assertThat(trade.price().currency()).isEqualTo("INR");
        assertThat(trade.tradedAt()).isEqualTo(Instant.parse("2026-01-15T04:00:00Z"));
    }

    @Test
    void shouldFetchFunds() {
        mockServer
                .expect(requestTo("https://api.kite.trade/user/margins"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":{"
                                + "\"equity\":{\"net\":100000.5,\"available\":{\"cash\":100000.5},"
                                + "\"utilised\":{\"debits\":0}},"
                                + "\"commodity\":{\"net\":5000,\"available\":{\"cash\":5000},"
                                + "\"utilised\":{\"debits\":250.5}}}}",
                        MediaType.APPLICATION_JSON));

        List<BrokerFunds> funds = zerodhaBrokerPort.fetchFunds("abc-token");

        assertThat(funds).hasSize(2);
        BrokerFunds equity = funds.stream().filter(f -> f.segment().equals("equity")).findFirst().orElseThrow();
        assertThat(equity.net().amount()).isEqualByComparingTo(new BigDecimal("100000.5"));
        assertThat(equity.net().currency()).isEqualTo("INR");
        assertThat(equity.availableCash().amount()).isEqualByComparingTo(new BigDecimal("100000.5"));
        assertThat(equity.utilisedDebits().amount()).isEqualByComparingTo(BigDecimal.ZERO);

        BrokerFunds commodity = funds.stream().filter(f -> f.segment().equals("commodity")).findFirst().orElseThrow();
        assertThat(commodity.net().amount()).isEqualByComparingTo(new BigDecimal("5000"));
        assertThat(commodity.utilisedDebits().amount()).isEqualByComparingTo(new BigDecimal("250.5"));
    }

    @Test
    void shouldFetchProfile() {
        mockServer
                .expect(requestTo("https://api.kite.trade/user/profile"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":{\"user_id\":\"AB1234\",\"user_name\":\"John Doe\","
                                + "\"email\":\"john@example.com\"}}",
                        MediaType.APPLICATION_JSON));

        BrokerProfile profile = zerodhaBrokerPort.fetchProfile("abc-token");

        assertThat(profile.brokerClientId()).isEqualTo("AB1234");
        assertThat(profile.userName()).isEqualTo("John Doe");
        assertThat(profile.email()).isEqualTo("john@example.com");
    }

    @Test
    void shouldFetchQuotes() {
        Security infy = new Security(1L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, Instant.EPOCH, Instant.EPOCH);
        Security tcs = new Security(2L, "INE467B01029", "TCS", Exchange.NSE, "TCS", AssetClass.EQUITY, Instant.EPOCH, Instant.EPOCH);

        mockServer
                .expect(requestTo("https://api.kite.trade/quote?i=NSE:INFY&i=NSE:TCS"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "token test-api-key:abc-token"))
                .andRespond(withSuccess(
                        "{\"status\":\"success\",\"data\":{"
                                + "\"NSE:INFY\":{\"timestamp\":\"2026-01-15 15:30:00\",\"last_price\":1550.75,"
                                + "\"ohlc\":{\"open\":1500,\"high\":1560,\"low\":1495,\"close\":1520.5}},"
                                + "\"NSE:TCS\":{\"timestamp\":\"2026-01-15 15:30:00\",\"last_price\":3420.25,"
                                + "\"ohlc\":{\"open\":3400,\"high\":3450,\"low\":3390,\"close\":3410}}}}",
                        MediaType.APPLICATION_JSON));

        List<BrokerQuote> quotes = zerodhaBrokerPort.fetchQuotes("abc-token", List.of(infy, tcs));

        assertThat(quotes).hasSize(2);
        BrokerQuote infyQuote = quotes.stream().filter(q -> q.tradingSymbol().equals("INFY")).findFirst().orElseThrow();
        assertThat(infyQuote.exchange()).isEqualTo(Exchange.NSE);
        assertThat(infyQuote.lastPrice().amount()).isEqualByComparingTo(new BigDecimal("1550.75"));
        assertThat(infyQuote.lastPrice().currency()).isEqualTo("INR");
        assertThat(infyQuote.previousClose().amount()).isEqualByComparingTo(new BigDecimal("1520.5"));
        assertThat(infyQuote.asOf()).isEqualTo(Instant.parse("2026-01-15T10:00:00Z"));

        BrokerQuote tcsQuote = quotes.stream().filter(q -> q.tradingSymbol().equals("TCS")).findFirst().orElseThrow();
        assertThat(tcsQuote.lastPrice().amount()).isEqualByComparingTo(new BigDecimal("3420.25"));
    }

    @Test
    void shouldReturnEmptyQuotesWhenNoSecuritiesRequested() {
        List<BrokerQuote> quotes = zerodhaBrokerPort.fetchQuotes("abc-token", List.of());

        assertThat(quotes).isEmpty();
    }
}
