package com.iosys.qtisearch.bankapi.contract;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BankPaperIncludedItem(
    @JsonProperty("item_id") String itemId, @JsonProperty("item_code") String itemCode) {}
