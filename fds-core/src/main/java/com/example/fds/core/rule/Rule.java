package com.example.fds.core.rule;

import com.example.fds.core.model.DecisionContext;
import com.example.fds.core.model.FeatureSnapshot;

import java.util.Optional;

public interface Rule {
  String id();
  RuleType type();
  int priority();

  Optional<RuleMatch> evaluate(DecisionContext ctx, FeatureSnapshot fx);
}
