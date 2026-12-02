# FDS Platform (Fraud Detection System)

쇼핑몰 결제(카드 / 간편결제 / 가상계좌)에 대해 **결제 직전 리스크를 700ms 안에 판정**하고
승인 · 인증 강화 · 차단을 결정하는 리스크 결정 플랫폼입니다.

단순한 FDS 구현이 아니라 **실무 설계 문서 + 보안 모델 + KPI 모델**까지 갖춘 아키텍처 포트폴리오입니다.

> ### 이 저장소의 성격
> **"설계 문서 9종 + ADR 4종 + 실행 가능한 멀티모듈 스켈레톤"** 입니다.
> 본체는 `docs/`의 설계 문서이고, `fds-core` · `fds-service` 코드는 그 설계가 실제로 성립하는지
> 검증하기 위한 최소 구현입니다.
>
> | 구분 | 상태 |
> | --- | --- |
> | 룰 엔진(Hard/Score Rule) · 정책 엔진 · Challenge 매핑 | 구현 |
> | 결정 API · 700ms 타임아웃 · 결제수단별 폴백 | 구현 |
> | Feature 집계(신규 기기/주소, 실패 횟수, 평균 금액) | **스텁** (고정값 반환) |
> | Audit 로그 · Idempotency 캐시 · 룰 DB 관리 · 운영 콘솔 | 미구현 (Phase 1~2) |

---

## 문서

| # | 문서 | 내용 |
| --- | --- | --- |
| 01 | [architecture-overview](docs/01-architecture-overview.md) | 모듈 경계, 설계 원칙 |
| 02 | [decision-flow](docs/02-decision-flow.md) | 결제 시점 판정 흐름 |
| 03 | [timeout-and-fallback](docs/03-timeout-and-fallback.md) | 응답 제한 시간과 폴백 |
| 04 | [rule-and-policy-design](docs/04-rule-and-policy-design.md) | Hard Rule + Score Rule, 정책 계층 |
| 05 | [risk-and-limitations](docs/05-risk-and-limitations.md) | 리스크와 한계 |
| 06 | [sequence-diagram-detailed](docs/06-sequence-diagram-detailed.md) | 상세 시퀀스 다이어그램 |
| 07 | [threat-modeling](docs/07-threat-modeling.md) | 위협 모델링 |
| 08 | [security-and-privacy-policy](docs/08-security-and-privacy-policy.md) | 보안·개인정보 정책 |
| 09 | [kpi-and-monitoring](docs/09-kpi-and-monitoring.md) | KPI와 모니터링 |

ADR: [0001 모듈러 모놀리스](docs/adr/0001-modular-monolith.md) ·
[0002 하이브리드 결정 모델](docs/adr/0002-hybrid-decision-model.md) ·
[0003 타임아웃 전략](docs/adr/0003-timeout-strategy.md) ·
[0004 Challenge 매핑](docs/adr/0004-challenge-mapping.md)

---

## 아키텍처

- Gradle **멀티모듈**(`fds-core`, `fds-service`) 기반 **모듈러 모놀리스**
- Java 21 (record, sealed interface, pattern matching, virtual thread)
- Spring Boot 4.x

```
fds-service ── POST /fds/decision ──▶ DecisionAppService
   │                                     │
   │                                     ├─ Feature 수집 (FeatureSnapshot)   ← 현재 스텁
   │                                     ├─ RuleEngine  (Hard Rule + Score Rule)
   │                                     ├─ PolicyEngine (승인/인증/차단 판단)
   │                                     └─ ChallengeMapper (결제수단별 인증 수단)
   │
   └─ 700ms 타임아웃 시 결제수단별 L2 폴백

fds-core ── RuleEngine / PolicyEngine / ChallengeMapper / Decision 모델
```

### 결정 모델

`Decision`은 sealed interface로, 세 가지 결과만 존재합니다.

| 결과 | 의미 | 포함 정보 |
| --- | --- | --- |
| `Allow` | 승인 | riskScore, reasonCodes, triggeredRules, 버전, ttlSeconds |
| `Challenge` | 인증 강화 (`L1`, `L2` + 인증 수단) | level, method, riskScore, reasonCodes, … |
| `Block` | 차단 | riskScore, reasonCodes, triggeredRules, … |

- `reasonCodes` · `triggeredRules`를 항상 함께 돌려주는 **설명 가능한 결정** 구조입니다.
- 인증 수단(`ChallengeMethod`)은 결제수단에 따라 매핑합니다:
  `CARD → 3DS`, `EASY_PAY → 결제수단 제한(타 수단 유도)`, `VIRTUAL_ACCOUNT → 휴대폰 인증`.

### 타임아웃 전략

- Decision API 응답 제한: **700ms** (`fds.decision.timeout-ms`)
- 판정은 virtual thread에서 수행하고 `orTimeout`으로 제한합니다.
- 시간 초과 또는 예외 발생 시 **결제수단별 L2 폴백**으로 내려갑니다 (`FALLBACK_TIMEOUT`, `FDS_TIMEOUT_OR_ERROR`).
  판정 불가 상태에서 결제를 그대로 통과시키지 않고, 차단 대신 인증을 요구하는 쪽을 기본값으로 둡니다.

### 설계 철학

- Hard Rule + Score Rule 하이브리드
- 결제 직전 동기 판단은 가볍게 유지, 운영·집계는 향후 비동기 확장
- 룰과 정책의 분리 (정책 계층에서 결제수단별 인증 매핑)
- 향후 서비스 분리가 가능한 경계 유지

---

## 실행 방법

```bash
# JDK 21 필요
./gradlew :fds-service:bootRun
```

기본 포트는 `8080`이고, `http://localhost:8080/actuator/health`로 상태를 확인할 수 있습니다.
(`health`, `info`, `metrics` 노출)

### 판정 API

```bash
curl -X POST http://localhost:8080/fds/decision \
  -H 'Content-Type: application/json' \
  -d '{
    "paymentAttemptId": "pa-0001",
    "userId": "user-1",
    "paymentMethodType": "CARD",
    "amount": 350000,
    "currency": "KRW",
    "deviceId": "device-1",
    "ip": "203.0.113.10",
    "country": "KR",
    "shippingAddressHash": "hash-1"
  }'
```

- `paymentMethodType`: `CARD` | `EASY_PAY` | `VIRTUAL_ACCOUNT`
- `amount`, `currency`, `deviceId`, `ip`, `country`, `shippingAddressHash`는 필수입니다.
- 응답은 `Allow` / `Challenge` / `Block` 중 하나이며, `riskScore`·`reasonCodes`·`triggeredRules`가 함께 옵니다.

### 설정

`fds-service/src/main/resources/application.yml`

```yaml
fds:
  decision:
    timeout-ms: 700
    policy-version: "policy-v1"
    rule-version: "rules-v1"
    ttl-seconds: 600
```

---

## 현재 상태와 로드맵

**구현됨**
- Core RuleEngine / PolicyEngine, 기본 룰 3종
  (IP 블랙리스트 Hard Rule, 신규 기기 고액 Score Rule, 장기 회원 예외 Rule)
- 700ms 타임아웃과 결제수단별 L2 폴백
- 결정 API와 Actuator

**Phase 1** — Feature 실제 집계(Redis/DB), Audit 로그 저장, Idempotency 캐시
**Phase 2** — 룰 DB 관리, 운영 콘솔, 메트릭/모니터링
**Phase 3** — 멀티테넌트, DSL 기반 룰 정의, ML 플러그인

---

개인 아키텍처 포트폴리오 프로젝트입니다. 코드와 문서 열람은 환영하지만 재배포는 문의해 주세요.
