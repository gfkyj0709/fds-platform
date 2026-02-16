package com.example.fds.core.rule;

import com.example.fds.core.model.ChallengeLevel;

public record RuleMatch(
    String ruleId,
    RuleType type,
    int priority,
    int scoreDelta,
    ChallengeLevel recommendedLevel,
    String reasonCode
) { }
