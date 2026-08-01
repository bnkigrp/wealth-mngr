package com.wealthmanager.domain;

public record BrokerFunds(String segment, Money net, Money availableCash, Money utilisedDebits) {
}
