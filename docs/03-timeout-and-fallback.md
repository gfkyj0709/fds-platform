# Timeout & Fallback Strategy

## 기본 정책

- Decision API Timeout: 700ms
- Timeout 발생 시 Fail-safe 적용

## Fallback 정책

CARD:
  → L2 (3DS)

EASY_PAY:
  → L2 (결제수단 제한)

VIRTUAL_ACCOUNT:
  → L2 (본인인증)

## 향후 개선 계획

- 금액/카테고리 기반 분기 fallback
- Degrade Mode 도입
- 핵심 룰만 평가 후 L1/L2 결정
