# Security & Privacy Policy

## 1. 데이터 최소 수집 원칙

FDS는 다음 데이터만 사용:
- user_id
- payment_attempt_id
- device_id
- IP
- country
- shipping_address_hash
- 금액/통화

원문 주소, 카드번호, 주민번호 등은 저장하지 않음.

---

## 2. 데이터 저장 정책

| 데이터 | 저장 여부 | 보관 기간 |
|--------|----------|----------|
| DecisionResult | 저장 | 90일 |
| FeatureSnapshot | 저장 | 30일 |
| IP | 마스킹 후 저장 | 30일 |
| Audit 로그 | 저장 | 1년 |

---

## 3. 접근 통제

- Admin API RBAC 적용
- 운영자 접근 로그 기록
- 최소 권한 원칙

---

## 4. 암호화

- HTTPS 필수
- DB at-rest encryption 고려
- 민감 필드는 해시 또는 암호화 저장

---

## 5. 로그 정책

- PII 로그 출력 금지
- DEBUG 환경에서만 상세 로그
- 운영환경에서는 최소 로그
