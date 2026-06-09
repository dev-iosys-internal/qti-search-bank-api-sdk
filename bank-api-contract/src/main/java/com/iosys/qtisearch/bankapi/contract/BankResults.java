package com.iosys.qtisearch.bankapi.contract;

import java.util.List;

public record BankResults<T>(List<T> results) {

  public BankResults {
    results = results == null ? List.of() : List.copyOf(results);
  }
}
