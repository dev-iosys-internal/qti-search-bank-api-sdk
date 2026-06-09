package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;

public class BankUnauthorizedException extends BankApiException {

  public BankUnauthorizedException(String message) {
    super(BankErrorCode.UNAUTHORIZED, 401, message);
  }
}
