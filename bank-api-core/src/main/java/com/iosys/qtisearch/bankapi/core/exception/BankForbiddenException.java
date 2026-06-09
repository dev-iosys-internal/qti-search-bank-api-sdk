package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;

public class BankForbiddenException extends BankApiException {

  public BankForbiddenException(String message) {
    super(BankErrorCode.FORBIDDEN, 403, message);
  }
}
