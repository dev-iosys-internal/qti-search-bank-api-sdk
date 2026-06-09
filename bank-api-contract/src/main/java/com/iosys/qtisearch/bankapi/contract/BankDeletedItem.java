package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record BankDeletedItem(
    @JsonProperty("item_id") String itemId, @JsonProperty("deleted_at") Instant deletedAt) {}
