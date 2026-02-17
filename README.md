# FDS Platform (Fraud Detection System)

쇼핑몰 결제(카드/간편결제/가상계좌)에 대해 결제 직전 리스크를 평가하고
무인증 / 인증강화 / 차단을 결정하는 리스크 결정 플랫폼입니다.

---

단순 FDS가 아니라
실무 설계 문서 + 보안 모델 + KPI 모델까지 갖춘
“아키텍처 포트폴리오 프로젝트”

1️⃣ Audit 로그 실제 DB 설계 + ERD 작성
2️⃣ Redis 기반 Feature 집계 설계
3️⃣ Idempotency 설계 문서화
4️⃣ Degrade Mode 정교화 설계
5️⃣ 멀티테넌트 확장 설계

---

## 🎯 프로젝트 목적

1. 개인 기술 역량 확장 (1순위)
2. 실무 도입 가능한 구조 설계
3. 장기적으로 SaaS 확장 가능성 고려

---

## 🏗 아키텍처 개요

- Gradle 멀티모듈
- Java 21 기반 (record, sealed, pattern matching 사용)
- Modular Monolith 구조
fds-core → 룰/스코어/정책/결정 엔진
fds-service → Spring Boot Decision API

---

## 🔎 Decision 모델

- ALLOW
- CHALLENGE_L1
- CHALLENGE_L2
- BLOCK

---

## ⏱ 타임아웃 전략

- Decision API 응답 제한: 700ms
- Timeout 발생 시 결제수단별 L2 fallback 적용

---

## 🧠 설계 철학

- Hard Rule + Score Rule 하이브리드
- 설명 가능한 결정 구조 (reason_codes 포함)
- 결제 직전 동기 판단은 가볍게 유지
- 운영/집계는 향후 비동기 확장

---

## 현재 상태
- Core RuleEngine/PolicyEngine 구현
- Timeout fallback 구현
- 기본 룰 3개 구현
- FeatureCollector는 스텁 상태

Phase 1:
- Feature 실제 집계 구현
- Audit 로그 저장
- Idempotency 캐시

Phase 2:
- 룰 DB 관리
- 운영 콘솔
- 메트릭/모니터링

Phase 3:
- 멀티테넌트
- DSL 기반 룰 정의
- ML 플러그인

--

## 🚀 실행 방법

```bash
./gradlew :fds-service:bootRun


