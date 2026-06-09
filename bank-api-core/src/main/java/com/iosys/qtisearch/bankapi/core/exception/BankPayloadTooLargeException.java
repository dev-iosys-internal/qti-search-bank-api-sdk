package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;

public class BankPayloadTooLargeException extends BankApiException {

  public BankPayloadTooLargeException(String message) {
    super(BankErrorCode.INTERNAL_ERROR, 500, message);
  }
}
