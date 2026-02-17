# Decision Flow

1. 쇼핑몰 → FDS /decision 호출
2. FeatureSnapshot 수집
3. RuleEngine 평가
   - HARD
   - SCORE
   - EXEMPTION
4. PolicyEngine 액션 결정
   - ALLOW
   - CHALLENGE_L1
   - CHALLENGE_L2
   - BLOCK
5. ChallengeMapping (결제수단별 인증 방법 선택)
6. 결과 반환

---

## 알고리즘 요약

IF HardRule 존재 → 즉시 처리

ELSE
  riskScore 계산
  score 기반 액션 결정
  rule 권장 레벨과 비교
  더 강한 액션 채택

RETURN DecisionResult
