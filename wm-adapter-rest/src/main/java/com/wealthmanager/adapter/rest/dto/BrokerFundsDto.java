package com.wealthmanager.adapter.rest.dto;

public record BrokerFundsDto(String segment, MoneyDto net, MoneyDto availableCash, MoneyDto utilisedDebits) {
}
