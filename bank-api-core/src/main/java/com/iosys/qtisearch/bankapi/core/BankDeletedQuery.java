package com.iosys.qtisearch.bankapi.core;

import java.time.Instant;

public record BankDeletedQuery(int page, int size, Instant deletedFrom, Instant deletedTo) {}
