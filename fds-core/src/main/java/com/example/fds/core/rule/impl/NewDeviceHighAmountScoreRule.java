package com.example.fds.core.rule.impl;

import com.example.fds.core.model.*;
import com.example.fds.core.rule.*;

import java.math.BigDecimal;
import java.util.Optional;

public final class NewDeviceHighAmountScoreRule implements Rule {
  private final BigDecimal threshold;

  public NewDeviceHighAmountScoreRule(BigDecimal threshold) {
    this.threshold = threshold;
  }

  @Override public String id() { return "SCORE-010"; }
  @Override public RuleType type() { return RuleType.SCORE; }
  @Override public int priority() { return 900; }

  @Override
  public Optional<RuleMatch> evaluate(DecisionContext ctx, FeatureSnapshot fx) {
    if (fx.isNewDevice() && ctx.amount().compareTo(threshold) >= 0) {
      return Optional.of(new RuleMatch(
          id(), type(), priority(),
          60, ChallengeLevel.L2,
          "NEW_DEVICE_AND_HIGH_AMOUNT"
      ));
    }
    return Optional.empty();
  }
}
