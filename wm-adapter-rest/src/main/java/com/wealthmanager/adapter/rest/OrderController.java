package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.AddOrderRequest;
import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.OrderDto;
import com.wealthmanager.adapter.rest.dto.SyncOrdersRequest;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapper;
import com.wealthmanager.adapter.rest.mapper.OrderDtoMapper;
import com.wealthmanager.application.OrderService;
import com.wealthmanager.application.SyncOrdersUseCase;
import com.wealthmanager.domain.Order;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final OrderService orderService;
    private final SyncOrdersUseCase syncOrdersUseCase;
    private final OrderDtoMapper orderDtoMapper;
    private final MoneyDtoMapper moneyDtoMapper;

    public OrderController(
            OrderService orderService,
            SyncOrdersUseCase syncOrdersUseCase,
            OrderDtoMapper orderDtoMapper,
            MoneyDtoMapper moneyDtoMapper) {
        this.orderService = orderService;
        this.syncOrdersUseCase = syncOrdersUseCase;
        this.orderDtoMapper = orderDtoMapper;
        this.moneyDtoMapper = moneyDtoMapper;
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderDto> addOrder(
            @PathVariable Long portfolioId, @Valid @RequestBody AddOrderRequest request) {
        Order order = orderService.addOrder(
                portfolioId,
                request.securityId(),
                request.brokerOrderId(),
                request.transactionType(),
                request.orderType(),
                request.quantity(),
                moneyDtoMapper.toDomain(request.price()),
                request.status(),
                request.placedAt());
        return ApiResponse.success(orderDtoMapper.toDto(order), "Order added successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/orders")
    public ApiResponse<List<OrderDto>> listOrders(@PathVariable Long portfolioId) {
        List<OrderDto> orders = orderService.listOrders(portfolioId).stream().map(orderDtoMapper::toDto).toList();
        return ApiResponse.success(orders, "Orders retrieved successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/orders/sync")
    public ApiResponse<List<OrderDto>> syncOrders(
            @PathVariable Long portfolioId, @Valid @RequestBody SyncOrdersRequest request) {
        List<OrderDto> orders = syncOrdersUseCase.syncOrders(portfolioId, request.brokerAccountId()).stream()
                .map(orderDtoMapper::toDto)
                .toList();
        return ApiResponse.success(orders, "Orders synced successfully.");
    }
}
