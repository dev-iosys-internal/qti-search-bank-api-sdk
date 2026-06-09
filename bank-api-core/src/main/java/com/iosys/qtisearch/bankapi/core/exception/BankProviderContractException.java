package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;
import java.util.List;

public class BankProviderContractException extends BankApiException {

  public BankProviderContractException(String message) {
    super(BankErrorCode.INTERNAL_ERROR, 500, message);
  }

  public BankProviderContractException(String message, List<String> details) {
    super(BankErrorCode.INTERNAL_ERROR, 500, message, details);
  }
}
