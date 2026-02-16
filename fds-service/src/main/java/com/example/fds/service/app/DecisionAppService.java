package com.example.fds.service.app;

import com.example.fds.core.engine.RuleEngine;
import com.example.fds.core.model.*;
import com.example.fds.core.policy.ChallengeMapper;
import com.example.fds.core.policy.PolicyAction;
import com.example.fds.core.policy.PolicyEngine;
import com.example.fds.service.api.DecisionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

@Service
public class DecisionAppService {

  private final int timeoutMs;
  private final String policyVersion;
  private final String ruleVersion;
  private final int ttlSeconds;

  private final RuleEngine ruleEngine;
  private final PolicyEngine policyEngine;
  private final ChallengeMapper challengeMapper;

  private final Executor executor = Executors.newVirtualThreadPerTaskExecutor();

  public DecisionAppService(
      @Value("${fds.decision.timeout-ms:700}") int timeoutMs,
      @Value("${fds.decision.policy-version:policy-v1}") String policyVersion,
      @Value("${fds.decision.rule-version:rules-v1}") String ruleVersion,
      @Value("${fds.decision.ttl-seconds:600}") int ttlSeconds
  ) {
    this.timeoutMs = timeoutMs;
    this.policyVersion = policyVersion;
    this.ruleVersion = ruleVersion;
    this.ttlSeconds = ttlSeconds;

    this.ruleEngine = new RuleEngine(List.of(
        new com.example.fds.core.rule.impl.BlacklistIpHardRule(Set.of("10.0.0.1")),
        new com.example.fds.core.rule.impl.NewDeviceHighAmountScoreRule(new java.math.BigDecimal("300000")),
        new com.example.fds.core.rule.impl.LongTermMemberExemptionRule()
    ));
    this.policyEngine = new PolicyEngine();
    this.challengeMapper = new ChallengeMapper();
  }

  public Decision decide(DecisionRequest req) {
    var ctx = new DecisionContext(
        req.paymentAttemptId(),
        req.userId(),
        req.paymentMethodType(),
        req.amount(),
        req.currency(),
        req.deviceId(),
        req.ip(),
        req.country(),
        req.shippingAddressHash(),
        Instant.now()
    );

    Callable<Decision> work = () -> {
      var fx = collectFeatures(ctx);
      var er = ruleEngine.evaluate(ctx, fx);
      var pd = policyEngine.decide(ctx, er);

      var triggered = er.triggeredRuleIds();
      var reasons = er.reasonCodes();
      int score = er.riskScore();

      return switch (pd.action()) {
        case ALLOW -> new Decision.Allow(score, reasons, triggered, policyVersion, ruleVersion, ttlSeconds);
        case BLOCK -> new Decision.Block(score, reasons, triggered, policyVersion, ruleVersion);
        case CHALLENGE_L1 -> {
          var method = challengeMapper.map(ctx.paymentMethodType(), ChallengeLevel.L1);
          yield new Decision.Challenge(ChallengeLevel.L1, method, score, reasons, triggered, policyVersion, ruleVersion, ttlSeconds);
        }
        case CHALLENGE_L2 -> {
          var method = challengeMapper.map(ctx.paymentMethodType(), ChallengeLevel.L2);
          yield new Decision.Challenge(ChallengeLevel.L2, method, score, reasons, triggered, policyVersion, ruleVersion, ttlSeconds);
        }
      };
    };

    try {
      return CompletableFuture.supplyAsync(() -> {
            try { return work.call(); } catch (Exception e) { throw new CompletionException(e); }
          }, executor)
          .orTimeout(timeoutMs, TimeUnit.MILLISECONDS)
          .join();
    } catch (Exception e) {
      return timeoutFallback(ctx);
    }
  }

  private FeatureSnapshot collectFeatures(DecisionContext ctx) {
    // TODO: Redis/DB 집계로 대체 (지금은 스텁)
    boolean newDevice = true;
    boolean newAddr = true;
    boolean foreignIp = !"KR".equalsIgnoreCase(ctx.country());
    int failCnt = 0;
    var avg = new java.math.BigDecimal("120000");
    int accountAgeDays = 30;

    return new FeatureSnapshot(newDevice, newAddr, foreignIp, failCnt, avg, accountAgeDays);
  }

  private Decision timeoutFallback(DecisionContext ctx) {
    var triggered = List.of("FALLBACK_TIMEOUT");
    var reasons = List.of("FDS_TIMEOUT_OR_ERROR");
    int score = 100;

    return switch (ctx.paymentMethodType()) {
      case CARD -> new Decision.Challenge(
          ChallengeLevel.L2, ChallengeMethod.THREEDS,
          score, reasons, triggered, policyVersion, ruleVersion, ttlSeconds
      );
      case EASY_PAY -> new Decision.Challenge(
          ChallengeLevel.L2, ChallengeMethod.PAYMENT_METHOD_RESTRICT,
          score, reasons, triggered, policyVersion, ruleVersion, ttlSeconds
      );
      case VIRTUAL_ACCOUNT -> new Decision.Challenge(
          ChallengeLevel.L2, ChallengeMethod.PHONE_VERIFICATION,
          score, reasons, triggered, policyVersion, ruleVersion, ttlSeconds
      );
    };
  }
}
