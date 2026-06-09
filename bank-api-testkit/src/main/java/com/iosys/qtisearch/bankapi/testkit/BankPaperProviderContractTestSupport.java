package com.iosys.qtisearch.bankapi.testkit;

import static org.assertj.core.api.Assertions.assertThat;

import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankPaperProvider;
import com.iosys.qtisearch.bankapi.core.BankPaperQuery;
import java.time.Instant;
import org.junit.jupiter.api.Test;

public abstract class BankPaperProviderContractTestSupport {

  protected abstract BankPaperProvider provider();

  protected abstract String existingPaperId();

  protected Instant windowStart() {
    return Instant.parse("2026-01-01T00:00:00Z");
  }

  protected Instant windowEnd() {
    return Instant.parse("2027-01-01T00:00:00Z");
  }

  @Test
  void listPapersReturnsContractCompliantPage() {
    var page = provider().listPapers(new BankPaperQuery(1, 10));

    assertThat(page).isNotNull();
    assertThat(page.page()).isEqualTo(1);
    assertThat(page.size()).isEqualTo(10);
    assertThat(page.results()).isNotNull();
    page.results().forEach(BankApiContractAssertions::assertValidPaperSummary);
  }

  @Test
  void listChangedPapersReturnsContractCompliantPage() {
    var page = provider().listChangedPapers(new BankChangeQuery(1, 10, windowStart(), windowEnd()));

    assertThat(page).isNotNull();
    page.results().forEach(BankApiContractAssertions::assertValidPaperSummary);
  }

  @Test
  void listDeletedPapersReturnsContractCompliantPage() {
    var page = provider().listDeletedPapers(new BankDeletedQuery(1, 10, windowStart(), windowEnd()));

    assertThat(page).isNotNull();
    page.results().forEach(BankApiContractAssertions::assertValidDeletedPaper);
  }

  @Test
  void getPaperReturnsContractCompliantDetail() {
    var paper = provider().getPaper(existingPaperId());

    assertThat(paper).isPresent();
    BankApiContractAssertions.assertValidPaper(paper.orElseThrow());
  }
}
