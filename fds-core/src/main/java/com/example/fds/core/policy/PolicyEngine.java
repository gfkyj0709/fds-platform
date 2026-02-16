package com.example.fds.core.policy;

import com.example.fds.core.engine.RuleEngine.EvaluationResult;
import com.example.fds.core.model.ChallengeLevel;
import com.example.fds.core.model.DecisionContext;
import com.example.fds.core.rule.RuleMatch;

import java.util.Comparator;

public final class PolicyEngine {

  public PolicyDecision decide(DecisionContext ctx, EvaluationResult er) {
    // 1) HARD 룰이 있으면 최우선 처리
    if (!er.hardMatches().isEmpty()) {
      var top = er.hardMatches().stream()
          .max(Comparator.comparingInt(RuleMatch::priority))
          .orElseThrow();
      return new PolicyDecision(PolicyAction.BLOCK, null, top.ruleId());
    }

    // 2) 점수 기반 기본 액션 (primitive는 if/else가 제일 명확)
    int score = er.riskScore();
    PolicyAction scoreAction;
    if (score >= 80) {
      scoreAction = PolicyAction.CHALLENGE_L2;
    } else if (score >= 40) {
      scoreAction = PolicyAction.CHALLENGE_L1;
    } else {
      scoreAction = PolicyAction.ALLOW;
    }

    // 3) SCORE 룰 권장 레벨이 더 강하면 승격
    var strongestHint = er.scoreMatches().stream()
        .map(RuleMatch::recommendedLevel)
        .filter(lv -> lv != null)
        .max(Comparator.naturalOrder())
        .orElse(null);

    if (strongestHint == ChallengeLevel.L2 && scoreAction != PolicyAction.BLOCK) {
      scoreAction = PolicyAction.CHALLENGE_L2;
    } else if (strongestHint == ChallengeLevel.L1 && scoreAction == PolicyAction.ALLOW) {
      scoreAction = PolicyAction.CHALLENGE_L1;
    }

    return new PolicyDecision(scoreAction, strongestHint, null);
  }

  public record PolicyDecision(PolicyAction action, ChallengeLevel hintLevel, String hardRuleId) {}
}
