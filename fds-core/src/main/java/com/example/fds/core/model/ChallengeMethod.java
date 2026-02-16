package com.example.fds.core.model;

public enum ChallengeMethod {
  // 카드
  THREEDS,
  CVV_RETRY,
  ACCOUNT_OTP,

  // 간편결제
  RELOGIN,
  PAYMENT_METHOD_RESTRICT,

  // 가상계좌
  ISSUE_LIMIT,
  PHONE_VERIFICATION
}
