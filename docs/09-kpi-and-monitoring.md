# KPI & Monitoring Design

## 핵심 KPI

1. 인증율 (%)
2. 차단율 (%)
3. 결제 전환율
4. 차지백율
5. Timeout 비율
6. 평균 응답 시간 (P95, P99)

---

## 운영 지표

| 지표 | 목표 |
|------|------|
| P95 응답시간 | < 300ms |
| Timeout율 | < 1% |
| 인증율 | 5~15% |
| 차단율 | 1~3% |

---

## 모니터링 항목

- Decision API latency
- Rule match distribution
- L1/L2 분포
- 결제수단별 인증율
- Fallback 발생 횟수
- Error rate

---

## 경보 조건 (Alerting)

- Timeout율 3% 초과
- L2 비율 급증
- 특정 룰 매칭 비율 급증
- API 응답시간 2배 이상 증가

---

## 향후 확장

- Prometheus + Grafana 대시보드
- 실시간 인증율 대시보드
- 차지백 데이터 연동
