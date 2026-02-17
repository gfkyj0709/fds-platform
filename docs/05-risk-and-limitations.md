# Known Risks & Limitations

## 현재 한계

1. FeatureCollector 스텁 구현
2. Audit 로그 미구현
3. 룰 DB 관리 미구현
4. Idempotency 미구현
5. Timeout fallback 단순화

## 기술적 리스크

- 장애 시 인증 폭증 가능성
- 룰 하드코딩으로 운영 불가
- 멱등성 미보장
- 실시간 집계 미구현

## 개선 방향

- Redis 기반 집계
- decision_audit 테이블 도입
- payment_attempt_id 캐시
- 룰 버전 관리
