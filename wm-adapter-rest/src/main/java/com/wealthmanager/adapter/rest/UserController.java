package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.CreateUserRequest;
import com.wealthmanager.adapter.rest.dto.UserDto;
import com.wealthmanager.adapter.rest.mapper.UserDtoMapper;
import com.wealthmanager.application.UserService;
import com.wealthmanager.domain.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;
    private final UserDtoMapper userDtoMapper;

    public UserController(UserService userService, UserDtoMapper userDtoMapper) {
        this.userService = userService;
        this.userDtoMapper = userDtoMapper;
    }

    @PostMapping("/api/v1/users")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDto> createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.createUser(request.email(), request.displayName());
        return ApiResponse.success(userDtoMapper.toDto(user), "User created successfully.");
    }

    @GetMapping("/api/v1/users")
    public ApiResponse<UserDto> getUserByEmail(@RequestParam String email) {
        User user = userService.getUserByEmail(email);
        return ApiResponse.success(userDtoMapper.toDto(user), "User retrieved successfully.");
    }
}
