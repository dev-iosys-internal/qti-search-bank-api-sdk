package com.iosys.qtisearch.bankapi.core;

import java.time.Instant;

public record BankChangeQuery(int page, int size, Instant updatedFrom, Instant updatedTo) {}
