# Architecture Overview

## 구조 유형
Modular Monolith (멀티모듈 Gradle)

## 모듈 구성

fds-core:
- Rule Engine
- Policy Engine
- Challenge Mapping
- Decision Model

fds-service:
- REST API (/fds/decision)
- Timeout 처리
- Fallback 전략
- (향후) Audit/Redis/DB

## 설계 원칙

1. Decision Path는 최대한 가볍게 유지
2. 룰과 정책은 분리
3. 결제수단별 인증 매핑은 Policy Layer에서 수행
4. 향후 서비스 분리 가능한 경계 유지