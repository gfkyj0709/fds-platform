package com.example.fds.core.policy;

import com.example.fds.core.model.*;

public final class ChallengeMapper {

  public ChallengeMethod map(PaymentMethodType type, ChallengeLevel level) {
    return switch (type) {
      case CARD -> (level == ChallengeLevel.L2) ? ChallengeMethod.THREEDS : ChallengeMethod.ACCOUNT_OTP;
      case EASY_PAY -> (level == ChallengeLevel.L2) ? ChallengeMethod.PAYMENT_METHOD_RESTRICT : ChallengeMethod.RELOGIN;
      case VIRTUAL_ACCOUNT -> (level == ChallengeLevel.L2) ? ChallengeMethod.PHONE_VERIFICATION : ChallengeMethod.ISSUE_LIMIT;
    };
  }
}
