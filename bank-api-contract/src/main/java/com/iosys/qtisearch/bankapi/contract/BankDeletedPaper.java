package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record BankDeletedPaper(
    @JsonProperty("paper_id") String paperId, @JsonProperty("deleted_at") Instant deletedAt) {}
