package com.iosys.qtisearch.bankapi.core;

import java.util.List;

public record PageResult<T>(List<T> results, int page, int size, Long totalCount, boolean hasNext) {

  public PageResult {
    results = results == null ? List.of() : List.copyOf(results);
  }

  public static <T> PageResult<T> of(
      List<T> results, int page, int size, Long totalCount, boolean hasNext) {
    return new PageResult<>(results, page, size, totalCount, hasNext);
  }
}
