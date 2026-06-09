package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record BankPaperSummary(
    @JsonProperty("paper_id") String paperId,
    @JsonProperty("paper_code") String paperCode,
    @JsonProperty("source_updated_at") Instant sourceUpdatedAt) {}
