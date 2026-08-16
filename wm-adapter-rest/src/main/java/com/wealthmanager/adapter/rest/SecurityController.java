package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.CreateSecurityRequest;
import com.wealthmanager.adapter.rest.dto.SecurityDto;
import com.wealthmanager.adapter.rest.mapper.SecurityDtoMapper;
import com.wealthmanager.application.SecurityService;
import com.wealthmanager.domain.Security;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecurityController {

    private final SecurityService securityService;
    private final SecurityDtoMapper securityDtoMapper;

    public SecurityController(SecurityService securityService, SecurityDtoMapper securityDtoMapper) {
        this.securityService = securityService;
        this.securityDtoMapper = securityDtoMapper;
    }

    @PostMapping("/api/v1/securities")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SecurityDto> createSecurity(@Valid @RequestBody CreateSecurityRequest request) {
        Security security = securityService.createSecurity(
                request.isin(), request.symbol(), request.exchange(), request.name(), request.assetClass());
        return ApiResponse.success(securityDtoMapper.toDto(security), "Security created successfully.");
    }

    @GetMapping("/api/v1/securities")
    public ApiResponse<SecurityDto> getSecurityByIsin(@RequestParam String isin) {
        Security security = securityService.getSecurityByIsin(isin);
        return ApiResponse.success(securityDtoMapper.toDto(security), "Security retrieved successfully.");
    }
}
