package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;
import java.util.List;

public class BankValidationException extends BankApiException {

  public BankValidationException(String message) {
    super(BankErrorCode.VALIDATION_ERROR, 400, message);
  }

  public BankValidationException(String message, List<String> details) {
    super(BankErrorCode.VALIDATION_ERROR, 400, message, details);
  }
}
