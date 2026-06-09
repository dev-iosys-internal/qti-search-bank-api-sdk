package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BankError(String code, String message, List<String> details) {

  public BankError {
    details = details == null ? List.of() : List.copyOf(details);
  }

  public static BankError of(BankErrorCode code, String message) {
    return new BankError(code.name(), message, List.of());
  }

  public static BankError of(BankErrorCode code, String message, List<String> details) {
    return new BankError(code.name(), message, details);
  }
}
