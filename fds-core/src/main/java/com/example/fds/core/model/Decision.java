package com.example.fds.core.model;

import java.util.List;

public sealed interface Decision permits Decision.Allow, Decision.Block, Decision.Challenge {

  record Allow(
      int riskScore,
      List<String> reasonCodes,
      List<String> triggeredRules,
      String policyVersion,
      String ruleVersion,
      int ttlSeconds
  ) implements Decision { }

  record Block(
      int riskScore,
      List<String> reasonCodes,
      List<String> triggeredRules,
      String policyVersion,
      String ruleVersion
  ) implements Decision { }

  record Challenge(
      ChallengeLevel level,
      ChallengeMethod method,
      int riskScore,
      List<String> reasonCodes,
      List<String> triggeredRules,
      String policyVersion,
      String ruleVersion,
      int ttlSeconds
  ) implements Decision { }
}
