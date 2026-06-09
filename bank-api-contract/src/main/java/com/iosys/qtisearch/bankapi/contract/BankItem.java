package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Map;

public record BankItem(
    @JsonProperty("item_id") String itemId,
    @JsonProperty("item_code") String itemCode,
    @JsonProperty("qti_reference_id") String qtiReferenceId,
    @JsonProperty("source_updated_at") Instant sourceUpdatedAt,
    @JsonProperty("qti_input") BankQtiInput qtiInput,
    Map<String, Object> texts,
    Map<String, Object> metadata) {

  public BankItem {
    texts = texts == null ? Map.of() : texts;
    metadata = metadata == null ? Map.of() : metadata;
  }
}
