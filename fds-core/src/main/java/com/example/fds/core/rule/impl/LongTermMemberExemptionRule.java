package com.example.fds.core.rule.impl;

import com.example.fds.core.model.DecisionContext;
import com.example.fds.core.model.FeatureSnapshot;
import com.example.fds.core.rule.*;

import java.util.Optional;

public final class LongTermMemberExemptionRule implements Rule {

  @Override public String id() { return "EXM-100"; }
  @Override public RuleType type() { return RuleType.EXEMPTION; }
  @Override public int priority() { return 100; }

  @Override
  public Optional<RuleMatch> evaluate(DecisionContext ctx, FeatureSnapshot fx) {
    if (fx.accountAgeDays() >= 180 && !fx.isNewDevice()) {
      return Optional.of(new RuleMatch(
          id(), type(), priority(),
          -20, null,
          "TRUSTED_LONG_TERM_MEMBER"
      ));
    }
    return Optional.empty();
  }
}
