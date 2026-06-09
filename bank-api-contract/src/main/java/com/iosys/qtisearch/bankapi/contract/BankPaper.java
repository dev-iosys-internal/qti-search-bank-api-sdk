package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record BankPaper(
    @JsonProperty("paper_id") String paperId,
    @JsonProperty("paper_code") String paperCode,
    @JsonProperty("paper_reference_id") String paperReferenceId,
    @JsonProperty("source_updated_at") Instant sourceUpdatedAt,
    @JsonProperty("included_items") List<BankPaperIncludedItem> includedItems,
    Map<String, Object> texts,
    Map<String, Object> metadata) {

  public BankPaper {
    includedItems = includedItems == null ? List.of() : includedItems;
    texts = texts == null ? Map.of() : texts;
    metadata = metadata == null ? Map.of() : metadata;
  }
}
