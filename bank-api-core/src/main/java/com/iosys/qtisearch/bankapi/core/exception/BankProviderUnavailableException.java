package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;

public class BankProviderUnavailableException extends BankApiException {

  public BankProviderUnavailableException(String message) {
    super(BankErrorCode.SERVICE_UNAVAILABLE, 503, message);
  }
}
