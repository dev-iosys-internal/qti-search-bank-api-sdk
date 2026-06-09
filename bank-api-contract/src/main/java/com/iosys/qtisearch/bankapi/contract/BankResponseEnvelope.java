package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record BankResponseEnvelope<T>(boolean success, T data, BankPage page, BankError error) {

  public static <T> BankResponseEnvelope<T> success(T data) {
    return new BankResponseEnvelope<>(true, data, null, null);
  }

  public static <T> BankResponseEnvelope<T> page(T data, BankPage page) {
    return new BankResponseEnvelope<>(true, data, page, null);
  }

  public static BankResponseEnvelope<Void> failure(BankError error) {
    return new BankResponseEnvelope<>(false, null, null, error);
  }
}
