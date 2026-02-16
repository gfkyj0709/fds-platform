package com.example.fds.core.model;

import java.math.BigDecimal;

public record FeatureSnapshot(
    boolean isNewDevice,
    boolean isNewShippingAddress,
    boolean isForeignIp,
    int paymentFailCountLastHour,
    BigDecimal userAvgAmount30d,
    int accountAgeDays
) { }
