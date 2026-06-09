package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BankPage(
    String type,
    int page,
    int size,
    @JsonProperty("total_count") Long totalCount,
    @JsonProperty("has_next") boolean hasNext) {

  public static BankPage of(int page, int size, Long totalCount, boolean hasNext) {
    return new BankPage("page", page, size, totalCount, hasNext);
  }
}
