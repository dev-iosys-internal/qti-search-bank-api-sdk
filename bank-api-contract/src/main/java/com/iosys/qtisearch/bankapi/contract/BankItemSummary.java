package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record BankItemSummary(
    @JsonProperty("item_id") String itemId,
    @JsonProperty("item_code") String itemCode,
    @JsonProperty("source_updated_at") Instant sourceUpdatedAt) {}
