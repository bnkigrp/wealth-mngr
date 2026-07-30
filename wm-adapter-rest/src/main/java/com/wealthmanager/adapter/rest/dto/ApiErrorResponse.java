package com.wealthmanager.adapter.rest.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        boolean success, String errorCode, String message, List<String> details, Instant timestamp, String path) {

    public static ApiErrorResponse of(String errorCode, String message, List<String> details, String path) {
        return new ApiErrorResponse(false, errorCode, message, details, Instant.now(), path);
    }
}
