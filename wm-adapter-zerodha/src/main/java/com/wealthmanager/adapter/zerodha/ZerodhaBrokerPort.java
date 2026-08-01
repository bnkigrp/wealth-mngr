package com.wealthmanager.adapter.zerodha;

import com.wealthmanager.adapter.zerodha.dto.KiteHoldingsResponse;
import com.wealthmanager.adapter.zerodha.dto.KitePositionsResponse;
import com.wealthmanager.adapter.zerodha.dto.KiteSessionResponse;
import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.ports.BrokerPort;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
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
