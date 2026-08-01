package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.BrokerAccountDto;
import com.wealthmanager.adapter.rest.dto.CompleteLoginRequest;
import com.wealthmanager.adapter.rest.dto.LoginUrlResponse;
import com.wealthmanager.adapter.rest.mapper.BrokerAccountDtoMapper;
import com.wealthmanager.application.ZerodhaLoginUseCase;
import com.wealthmanager.domain.BrokerAccount;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ZerodhaController {

    private final ZerodhaLoginUseCase zerodhaLoginUseCase;
    private final BrokerAccountDtoMapper brokerAccountDtoMapper;

    public ZerodhaController(ZerodhaLoginUseCase zerodhaLoginUseCase, BrokerAccountDtoMapper brokerAccountDtoMapper) {
        this.zerodhaLoginUseCase = zerodhaLoginUseCase;
        this.brokerAccountDtoMapper = brokerAccountDtoMapper;
    }

    @GetMapping("/api/v1/zerodha/login-url")
    public ApiResponse<LoginUrlResponse> getLoginUrl() {
        return ApiResponse.success(
                new LoginUrlResponse(zerodhaLoginUseCase.buildLoginUrl()), "Login URL generated successfully.");
    }

    @PostMapping("/api/v1/zerodha/session")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BrokerAccountDto> completeLogin(@Valid @RequestBody CompleteLoginRequest request) {
        BrokerAccount brokerAccount = zerodhaLoginUseCase.completeLogin(request.userId(), request.requestToken());
        return ApiResponse.success(brokerAccountDtoMapper.toDto(brokerAccount), "Zerodha account connected successfully.");
    }
}
