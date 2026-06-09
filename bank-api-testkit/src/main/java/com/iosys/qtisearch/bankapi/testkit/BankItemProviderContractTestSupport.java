package com.iosys.qtisearch.bankapi.testkit;

import static org.assertj.core.api.Assertions.assertThat;

import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankItemProvider;
import com.iosys.qtisearch.bankapi.core.BankItemQuery;
import java.time.Instant;
import org.junit.jupiter.api.Test;

public abstract class BankItemProviderContractTestSupport {

  protected abstract BankItemProvider provider();

  protected abstract String existingItemId();

  protected Instant windowStart() {
    return Instant.parse("2026-01-01T00:00:00Z");
  }

  protected Instant windowEnd() {
    return Instant.parse("2027-01-01T00:00:00Z");
  }

  @Test
  void listItemsReturnsContractCompliantPage() {
    var page = provider().listItems(new BankItemQuery(1, 10));

    assertThat(page).isNotNull();
    assertThat(page.page()).isEqualTo(1);
    assertThat(page.size()).isEqualTo(10);
    assertThat(page.results()).isNotNull();
    page.results().forEach(BankApiContractAssertions::assertValidItemSummary);
  }

  @Test
  void listChangedItemsReturnsContractCompliantPage() {
    var page = provider().listChangedItems(new BankChangeQuery(1, 10, windowStart(), windowEnd()));

    assertThat(page).isNotNull();
    page.results().forEach(BankApiContractAssertions::assertValidItemSummary);
  }

  @Test
  void listDeletedItemsReturnsContractCompliantPage() {
    var page = provider().listDeletedItems(new BankDeletedQuery(1, 10, windowStart(), windowEnd()));

    assertThat(page).isNotNull();
    page.results().forEach(BankApiContractAssertions::assertValidDeletedItem);
  }

  @Test
  void getItemReturnsContractCompliantDetail() {
    var item = provider().getItem(existingItemId());

    assertThat(item).isPresent();
    BankApiContractAssertions.assertValidItem(item.orElseThrow());
  }
}
