# Rule & Policy Design

## Rule Types

HARD:
  즉시 BLOCK 또는 L2

SCORE:
  점수 가산 + 권장 레벨

EXEMPTION:
  감점 또는 면제 힌트

---

## Policy Decision Matrix

Score < 40 → ALLOW
40 ≤ Score < 80 → L1
Score ≥ 80 → L2

단, 룰 권장 레벨이 더 강하면 승격

---

## Challenge Mapping

CARD:
  L1 → OTP
  L2 → 3DS

EASY_PAY:
  L1 → 재로그인
  L2 → 수단 제한

VIRTUAL_ACCOUNT:
  L1 → 발급 제한
  L2 → 본인인증
