package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;
import java.util.List;

public class BankApiException extends RuntimeException {

  private final BankErrorCode errorCode;
  private final int httpStatus;
  private final List<String> details;

  public BankApiException(BankErrorCode errorCode, int httpStatus, String message) {
    this(errorCode, httpStatus, message, List.of());
  }

  public BankApiException(
      BankErrorCode errorCode, int httpStatus, String message, List<String> details) {
    super(message);
    this.errorCode = errorCode;
    this.httpStatus = httpStatus;
    this.details = details == null ? List.of() : List.copyOf(details);
  }

  public BankErrorCode errorCode() {
    return errorCode;
  }

  public int httpStatus() {
    return httpStatus;
  }

  public List<String> details() {
    return details;
  }
}
