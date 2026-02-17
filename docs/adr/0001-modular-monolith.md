# ADR-0001: Modular Monolith 채택

Status: Accepted
Date: 2026-02-17

## Context
FDS는 실시간 결제 직전 동기 판단이 필요하며 지연시간에 민감하다.

## Decision
초기 구현은 Modular Monolith 구조로 설계한다.

## Rationale
- 개발 속도 빠름
- 지연시간 최소화
- 향후 서비스 분리 가능

## Consequences
- 확장 시 모듈 분리 필요
