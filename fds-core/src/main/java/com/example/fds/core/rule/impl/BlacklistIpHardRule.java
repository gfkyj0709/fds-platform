package com.example.fds.core.rule.impl;

import com.example.fds.core.model.DecisionContext;
import com.example.fds.core.model.FeatureSnapshot;
import com.example.fds.core.rule.*;

import java.util.Optional;
import java.util.Set;

public final class BlacklistIpHardRule implements Rule {
  private final Set<String> blacklistedIps;

  public BlacklistIpHardRule(Set<String> blacklistedIps) {
    this.blacklistedIps = Set.copyOf(blacklistedIps);
  }

  @Override public String id() { return "HARD-001"; }
  @Override public RuleType type() { return RuleType.HARD; }
  @Override public int priority() { return 1000; }

  @Override
  public Optional<RuleMatch> evaluate(DecisionContext ctx, FeatureSnapshot fx) {
    if (blacklistedIps.contains(ctx.ip())) {
      return Optional.of(new RuleMatch(id(), type(), priority(), 0, null, "BLACKLIST_IP"));
    }
    return Optional.empty();
  }
}
