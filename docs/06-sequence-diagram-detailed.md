# Detailed Sequence Diagram

## 1. 정상 흐름 (ALLOW)

Customer
  ↓
Shopping Mall Backend
  - payment_attempt 생성
  ↓
POST /fds/decision
  ↓
FDS Service
  ↓
FeatureCollector
  ↓
RuleEngine
  ↓
PolicyEngine
  ↓
ChallengeMapper
  ↓
DecisionResult(ALLOW)
  ↓
Shopping Mall Backend
  ↓
PG 승인 요청
  ↓
결제 완료

---

## 2. 인증 강화 흐름 (CHALLENGE_L2 - CARD)

Customer
  ↓
Shopping Mall Backend
  ↓
FDS
  ↓
DecisionResult(CHALLENGE_L2, THREEDS)
  ↓
Shopping Mall
  ↓
PG 3DS 인증 플로우
  ↓
인증 성공
  ↓
결제 승인

---

## 3. 차단 흐름 (BLOCK)

Customer
  ↓
Shopping Mall
  ↓
FDS
  ↓
DecisionResult(BLOCK)
  ↓
쇼핑몰: 결제 차단 메시지 반환

---

## 4. Timeout Fallback 흐름

Shopping Mall
  ↓
FDS 호출
  ↓
700ms 초과
  ↓
Fallback 전략 적용
  ↓
결제수단별 L2 Challenge 반환

---

## 5. 향후 확장 (Audit 비동기 이벤트)

FDS
  ↓
DecisionEvent Publish
  ↓
Kafka / MQ
  ↓
Audit Service
  ↓
DB 저장
