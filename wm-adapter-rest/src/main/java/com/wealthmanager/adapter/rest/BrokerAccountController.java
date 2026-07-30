package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.BrokerAccountDto;
import com.wealthmanager.adapter.rest.dto.ConnectBrokerAccountRequest;
import com.wealthmanager.adapter.rest.mapper.BrokerAccountDtoMapper;
import com.wealthmanager.application.BrokerAccountService;
import com.wealthmanager.domain.BrokerAccount;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BrokerAccountController {

    private final BrokerAccountService brokerAccountService;
    private final BrokerAccountDtoMapper brokerAccountDtoMapper;

    public BrokerAccountController(
            BrokerAccountService brokerAccountService, BrokerAccountDtoMapper brokerAccountDtoMapper) {
        this.brokerAccountService = brokerAccountService;
        this.brokerAccountDtoMapper = brokerAccountDtoMapper;
    }

    @PostMapping("/api/v1/broker-accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BrokerAccountDto> connectBrokerAccount(@Valid @RequestBody ConnectBrokerAccountRequest request) {
        BrokerAccount brokerAccount = brokerAccountService.connectBrokerAccount(
                request.userId(), request.broker(), request.clientId(), request.status());
        return ApiResponse.success(brokerAccountDtoMapper.toDto(brokerAccount), "Broker account connected successfully.");
    }

    @GetMapping("/api/v1/broker-accounts")
    public ApiResponse<List<BrokerAccountDto>> listBrokerAccounts(@RequestParam Long userId) {
        List<BrokerAccountDto> brokerAccounts = brokerAccountService.listBrokerAccounts(userId).stream()
                .map(brokerAccountDtoMapper::toDto)
                .toList();
        return ApiResponse.success(brokerAccounts, "Broker accounts retrieved successfully.");
    }
}
