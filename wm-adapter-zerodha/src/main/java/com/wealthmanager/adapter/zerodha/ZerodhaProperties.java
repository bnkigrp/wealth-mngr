package com.wealthmanager.adapter.zerodha;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "zerodha")
public record ZerodhaProperties(
        String apiKey,
        String apiSecret,
        String apiBaseUrl,
        String loginBaseUrl) {

    public ZerodhaProperties {
        if (apiBaseUrl == null) {
            apiBaseUrl = "https://api.kite.trade";
        }
        if (loginBaseUrl == null) {
            loginBaseUrl = "https://kite.zerodha.com/connect/login";
        }
    }
}
