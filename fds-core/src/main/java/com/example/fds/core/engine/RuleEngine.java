package com.example.fds.core.engine;

import com.example.fds.core.model.DecisionContext;
import com.example.fds.core.model.FeatureSnapshot;
import com.example.fds.core.rule.Rule;
import com.example.fds.core.rule.RuleMatch;
import com.example.fds.core.rule.RuleType;

import java.util.*;
import java.util.stream.Collectors;

public final class RuleEngine {
  private final List<Rule> rules;

  public RuleEngine(List<Rule> rules) {
    this.rules = List.copyOf(rules);
  }

  public EvaluationResult evaluate(DecisionContext ctx, FeatureSnapshot fx) {
    var matches = rules.stream()
        .map(r -> r.evaluate(ctx, fx))
        .flatMap(Optional::stream)
        .sorted(Comparator.comparingInt(RuleMatch::priority).reversed())
        .toList();

    var hard = matches.stream().filter(m -> m.type() == RuleType.HARD).toList();
    var score = matches.stream().filter(m -> m.type() == RuleType.SCORE).toList();
    var exemption = matches.stream().filter(m -> m.type() == RuleType.EXEMPTION).toList();

    int scoreSum = score.stream().mapToInt(RuleMatch::scoreDelta).sum();
    int exemptionSum = exemption.stream().mapToInt(RuleMatch::scoreDelta).sum();
    int total = clamp(scoreSum + exemptionSum, 0, 100);

    return new EvaluationResult(hard, score, exemption, total);
  }

  private static int clamp(int v, int min, int max) {
    return Math.max(min, Math.min(max, v));
  }

  public record EvaluationResult(
      List<RuleMatch> hardMatches,
      List<RuleMatch> scoreMatches,
      List<RuleMatch> exemptionMatches,
      int riskScore
  ) {
    public List<String> triggeredRuleIds() {
      return allMatches().stream().map(RuleMatch::ruleId).distinct().toList();
    }

    public List<String> reasonCodes() {
      return allMatches().stream().map(RuleMatch::reasonCode).distinct().toList();
    }

    public List<RuleMatch> allMatches() {
      return new ArrayList<RuleMatch>() {{
        addAll(hardMatches);
        addAll(scoreMatches);
        addAll(exemptionMatches);
      }}.stream()
        .sorted(Comparator.comparingInt(RuleMatch::priority).reversed())
        .collect(Collectors.toList());
    }
  }
}
