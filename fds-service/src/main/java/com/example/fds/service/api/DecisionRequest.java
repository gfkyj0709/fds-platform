package com.example.fds.service.api;

import com.example.fds.core.model.PaymentMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DecisionRequest(
    @NotBlank String paymentAttemptId,
    @NotBlank String userId,
    @NotNull PaymentMethodType paymentMethodType,
    @NotNull BigDecimal amount,
    @NotBlank String currency,
    @NotBlank String deviceId,
    @NotBlank String ip,
    @NotBlank String country,
    @NotBlank String shippingAddressHash
) { }
