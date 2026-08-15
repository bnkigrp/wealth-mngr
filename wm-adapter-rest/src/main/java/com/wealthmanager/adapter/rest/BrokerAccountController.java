package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.BrokerAccountDto;
import com.wealthmanager.adapter.rest.dto.BrokerFundsDto;
import com.wealthmanager.adapter.rest.dto.BrokerProfileDto;
import com.wealthmanager.adapter.rest.dto.ConnectBrokerAccountRequest;
import com.wealthmanager.adapter.rest.mapper.BrokerAccountDtoMapper;
import com.wealthmanager.adapter.rest.mapper.BrokerFundsDtoMapper;
import com.wealthmanager.adapter.rest.mapper.BrokerProfileDtoMapper;
import com.wealthmanager.application.BrokerAccountService;
import com.wealthmanager.application.GetBrokerFundsUseCase;
import com.wealthmanager.application.GetBrokerProfileUseCase;
import com.wealthmanager.domain.BrokerAccount;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BrokerAccountController {

    private final BrokerAccountService brokerAccountService;
    private final GetBrokerFundsUseCase getBrokerFundsUseCase;
    private final GetBrokerProfileUseCase getBrokerProfileUseCase;
    private final BrokerAccountDtoMapper brokerAccountDtoMapper;
    private final BrokerFundsDtoMapper brokerFundsDtoMapper;
    private final BrokerProfileDtoMapper brokerProfileDtoMapper;

    public BrokerAccountController(
            BrokerAccountService brokerAccountService,
            GetBrokerFundsUseCase getBrokerFundsUseCase,
            GetBrokerProfileUseCase getBrokerProfileUseCase,
            BrokerAccountDtoMapper brokerAccountDtoMapper,
            BrokerFundsDtoMapper brokerFundsDtoMapper,
            BrokerProfileDtoMapper brokerProfileDtoMapper) {
        this.brokerAccountService = brokerAccountService;
        this.getBrokerFundsUseCase = getBrokerFundsUseCase;
        this.getBrokerProfileUseCase = getBrokerProfileUseCase;
        this.brokerAccountDtoMapper = brokerAccountDtoMapper;
        this.brokerFundsDtoMapper = brokerFundsDtoMapper;
        this.brokerProfileDtoMapper = brokerProfileDtoMapper;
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

    @GetMapping("/api/v1/broker-accounts/{brokerAccountId}/funds")
    public ApiResponse<List<BrokerFundsDto>> getFunds(@PathVariable Long brokerAccountId) {
        List<BrokerFundsDto> funds = getBrokerFundsUseCase.getFunds(brokerAccountId).stream()
                .map(brokerFundsDtoMapper::toDto)
                .toList();
        return ApiResponse.success(funds, "Funds retrieved successfully.");
    }

    @GetMapping("/api/v1/broker-accounts/{brokerAccountId}/profile")
    public ApiResponse<BrokerProfileDto> getProfile(@PathVariable Long brokerAccountId) {
        BrokerProfileDto profile = brokerProfileDtoMapper.toDto(getBrokerProfileUseCase.getProfile(brokerAccountId));
        return ApiResponse.success(profile, "Profile retrieved successfully.");
    }
}
