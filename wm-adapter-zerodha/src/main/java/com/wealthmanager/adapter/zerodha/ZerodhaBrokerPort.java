package com.wealthmanager.adapter.zerodha;

import com.wealthmanager.adapter.zerodha.dto.KiteHoldingsResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteMarginsResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteOrdersResponse;
import com.wealthmanager.adapter.zerodha.dto.KitePositionsResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteProfileResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteQuoteResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteSessionResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteTradesResponse;
import com.wealthmanager.domain.BrokerFunds;
import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.BrokerOrder;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.BrokerProfile;
import com.wealthmanager.domain.BrokerQuote;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.domain.BrokerTrade;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.ports.BrokerPort;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
@EnableConfigurationProperties(ZerodhaProperties.class)
public class ZerodhaBrokerPort implements BrokerPort {

    private static final String KITE_VERSION = "3";
    private static final DateTimeFormatter KITE_TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId KITE_ZONE = ZoneId.of("Asia/Kolkata");

    private final RestClient restClient;
    private final ZerodhaProperties properties;

    public ZerodhaBrokerPort(RestClient.Builder restClientBuilder, ZerodhaProperties properties) {
        this.restClient = restClientBuilder.baseUrl(properties.apiBaseUrl()).build();
        this.properties = properties;
    }

    @Override
    public String buildLoginUrl() {
        return properties.loginBaseUrl() + "?v=" + KITE_VERSION + "&api_key=" + properties.apiKey();
    }

    @Override
    public BrokerSession exchangeRequestToken(String requestToken) {
        String checksum = sha256Hex(properties.apiKey() + requestToken + properties.apiSecret());

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("api_key", properties.apiKey());
        form.add("request_token", requestToken);
        form.add("checksum", checksum);

        KiteSessionResponse response = restClient
                .post()
                .uri("/session/token")
                .header("X-Kite-Version", KITE_VERSION)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(KiteSessionResponse.class);

        return new BrokerSession(response.data().userId(), response.data().accessToken());
    }

    @Override
    public List<BrokerHolding> fetchHoldings(String accessToken) {
        KiteHoldingsResponse response = restClient
                .get()
                .uri("/portfolio/holdings")
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KiteHoldingsResponse.class);

        return response.data().stream().map(ZerodhaBrokerPort::toBrokerHolding).toList();
    }

    @Override
    public List<BrokerPosition> fetchPositions(String accessToken) {
        KitePositionsResponse response = restClient
                .get()
                .uri("/portfolio/positions")
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KitePositionsResponse.class);

        List<BrokerPosition> positions = new ArrayList<>();
        response.data().net().forEach(position -> positions.add(toBrokerPosition(position, PositionType.NET)));
        response.data().day().forEach(position -> positions.add(toBrokerPosition(position, PositionType.DAY)));
        return positions;
    }

    @Override
    public List<BrokerOrder> fetchOrders(String accessToken) {
        KiteOrdersResponse response = restClient
                .get()
                .uri("/orders")
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KiteOrdersResponse.class);

        return response.data().stream().map(ZerodhaBrokerPort::toBrokerOrder).toList();
    }

    private static BrokerOrder toBrokerOrder(KiteOrdersResponse.Order order) {
        Money price = order.price() != null && order.price().compareTo(BigDecimal.ZERO) > 0
                ? new Money(order.price(), "INR")
                : null;
        Instant placedAt = LocalDateTime.parse(order.orderTimestamp(), KITE_TIMESTAMP_FORMAT)
                .atZone(KITE_ZONE)
                .toInstant();
        return new BrokerOrder(
                order.orderId(),
                order.tradingsymbol(),
                Exchange.valueOf(order.exchange()),
                TransactionType.valueOf(order.transactionType()),
                mapOrderType(order.orderType()),
                order.quantity(),
                price,
                mapOrderStatus(order.status()),
                placedAt);
    }

    private static OrderType mapOrderType(String kiteOrderType) {
        return switch (kiteOrderType) {
            case "MARKET" -> OrderType.MARKET;
            case "LIMIT" -> OrderType.LIMIT;
            case "SL" -> OrderType.SL;
            case "SL-M" -> OrderType.SL_M;
            default -> throw new IllegalArgumentException("Unknown Kite order type: " + kiteOrderType);
        };
    }

    @Override
    public List<BrokerTrade> fetchTrades(String accessToken) {
        KiteTradesResponse response = restClient
                .get()
                .uri("/trades")
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KiteTradesResponse.class);

        return response.data().stream().map(ZerodhaBrokerPort::toBrokerTrade).toList();
    }

    private static BrokerTrade toBrokerTrade(KiteTradesResponse.Trade trade) {
        Money price = new Money(trade.averagePrice(), "INR");
        Instant tradedAt = LocalDateTime.parse(trade.fillTimestamp(), KITE_TIMESTAMP_FORMAT)
                .atZone(KITE_ZONE)
                .toInstant();
        return new BrokerTrade(
                trade.tradeId(),
                trade.orderId(),
                trade.tradingsymbol(),
                Exchange.valueOf(trade.exchange()),
                TransactionType.valueOf(trade.transactionType()),
                trade.quantity(),
                price,
                tradedAt);
    }

    @Override
    public List<BrokerFunds> fetchFunds(String accessToken) {
        KiteMarginsResponse response = restClient
                .get()
                .uri("/user/margins")
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KiteMarginsResponse.class);

        List<BrokerFunds> funds = new ArrayList<>();
        if (response.data().equity() != null) {
            funds.add(toBrokerFunds("equity", response.data().equity()));
        }
        if (response.data().commodity() != null) {
            funds.add(toBrokerFunds("commodity", response.data().commodity()));
        }
        return funds;
    }

    private static BrokerFunds toBrokerFunds(String segment, KiteMarginsResponse.Segment segmentData) {
        return new BrokerFunds(
                segment,
                new Money(segmentData.net(), "INR"),
                new Money(segmentData.available().cash(), "INR"),
                new Money(segmentData.utilised().debits(), "INR"));
    }

    @Override
    public BrokerProfile fetchProfile(String accessToken) {
        KiteProfileResponse response = restClient
                .get()
                .uri("/user/profile")
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KiteProfileResponse.class);

        return new BrokerProfile(response.data().userId(), response.data().userName(), response.data().email());
    }

    @Override
    public List<BrokerQuote> fetchQuotes(String accessToken, List<Security> securities) {
        if (securities.isEmpty()) {
            return List.of();
        }
        List<String> instruments =
                securities.stream().map(security -> security.exchange() + ":" + security.symbol()).toList();

        KiteQuoteResponse response = restClient
                .get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/quote");
                    instruments.forEach(instrument -> uriBuilder.queryParam("i", instrument));
                    return uriBuilder.build();
                })
                .header("X-Kite-Version", KITE_VERSION)
                .header("Authorization", "token " + properties.apiKey() + ":" + accessToken)
                .retrieve()
                .body(KiteQuoteResponse.class);

        return securities.stream()
                .map(security -> toBrokerQuote(
                        security, response.data().get(security.exchange() + ":" + security.symbol())))
                .filter(Objects::nonNull)
                .toList();
    }

    private static BrokerQuote toBrokerQuote(Security security, KiteQuoteResponse.Quote quote) {
        if (quote == null) {
            return null;
        }
        Money lastPrice = new Money(quote.lastPrice(), "INR");
        Money previousClose = quote.ohlc() != null ? new Money(quote.ohlc().close(), "INR") : null;
        Instant asOf = LocalDateTime.parse(quote.timestamp(), KITE_TIMESTAMP_FORMAT)
                .atZone(KITE_ZONE)
                .toInstant();
        return new BrokerQuote(security.symbol(), security.exchange(), lastPrice, previousClose, asOf);
    }

    private static OrderStatus mapOrderStatus(String kiteStatus) {
        return switch (kiteStatus) {
            case "COMPLETE" -> OrderStatus.COMPLETE;
            case "REJECTED" -> OrderStatus.REJECTED;
            case "CANCELLED", "CANCELLED AMO" -> OrderStatus.CANCELLED;
            default -> OrderStatus.OPEN;
        };
    }

    private static BrokerPosition toBrokerPosition(KitePositionsResponse.Position position, PositionType positionType) {
        Money averagePrice = new Money(position.averagePrice(), "INR");
        Money lastPrice = new Money(position.lastPrice(), "INR");
        return new BrokerPosition(
                position.tradingsymbol(), Exchange.valueOf(position.exchange()), positionType, position.quantity(),
                averagePrice, lastPrice);
    }

    private static BrokerHolding toBrokerHolding(KiteHoldingsResponse.Holding holding) {
        Money averagePrice = new Money(holding.averagePrice(), "INR");
        Money lastPrice = new Money(holding.lastPrice(), "INR");
        return new BrokerHolding(
                holding.isin(),
                holding.tradingsymbol(),
                Exchange.valueOf(holding.exchange()),
                holding.quantity(),
                averagePrice,
                lastPrice);
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
