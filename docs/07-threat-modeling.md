# Threat Modeling (FDS Platform)

## 분석 방법
STRIDE 기반 위협 분류

---

## 1. Spoofing (신원 위조)

위협:
- IP 위조
- 디바이스 ID 위조
- 세션 탈취

대응:
- 디바이스 fingerprint 강화
- JWT 서명 검증
- HTTPS/TLS 필수

---

## 2. Tampering (데이터 변조)

위협:
- Decision API 요청 위변조
- 룰 DB 조작

대응:
- 요청 서명 검증 (HMAC 고려)
- DB 접근권한 최소화
- Admin API RBAC 적용

---

## 3. Repudiation (부인)

위협:
- "왜 인증 떴냐" 분쟁
- 차단 근거 부인

대응:
- decision_audit 테이블
- reason_codes 저장
- rule_version 저장

---

## 4. Information Disclosure (정보 노출)

위협:
- PII 노출
- 로그에 민감정보 저장

대응:
- 주소는 hash만 사용
- IP 보관기간 정책 수립
- Audit 데이터 마스킹

---

## 5. Denial of Service (서비스 거부)

위협:
- FDS 과부하
- 타임아웃 유발 공격

대응:
- Rate limit
- Circuit breaker
- Timeout fallback 전략
- Degrade Mode

---

## 6. Elevation of Privilege

위협:
- Admin API 권한 상승

대응:
- RBAC
- 감사 로그
- 접근 토큰 만료 정책
