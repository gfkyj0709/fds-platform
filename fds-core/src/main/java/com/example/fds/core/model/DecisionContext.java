package com.example.fds.core.model;

import java.math.BigDecimal;
import java.time.Instant;

public record DecisionContext(
    String paymentAttemptId,
    String userId,
    PaymentMethodType paymentMethodType,
    BigDecimal amount,
    String currency,
    String deviceId,
    String ip,
    String country,
    String shippingAddressHash,
    Instant requestTime
) { }
