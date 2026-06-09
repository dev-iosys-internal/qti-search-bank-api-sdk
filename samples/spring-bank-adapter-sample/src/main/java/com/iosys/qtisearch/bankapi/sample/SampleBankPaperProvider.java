package com.iosys.qtisearch.bankapi.sample;

import com.iosys.qtisearch.bankapi.contract.BankDeletedPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaperIncludedItem;
import com.iosys.qtisearch.bankapi.contract.BankPaperSummary;
import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankPaperProvider;
import com.iosys.qtisearch.bankapi.core.BankPaperQuery;
import com.iosys.qtisearch.bankapi.core.PageResult;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class SampleBankPaperProvider implements BankPaperProvider {

  private static final Instant UPDATED_AT = Instant.parse("2026-06-09T01:10:00Z");

  @Override
  public PageResult<BankPaperSummary> listPapers(BankPaperQuery query) {
    return PageResult.of(List.of(summary()), query.page(), query.size(), 1L, false);
  }

  @Override
  public PageResult<BankPaperSummary> listChangedPapers(BankChangeQuery query) {
    return PageResult.of(List.of(summary()), query.page(), query.size(), 1L, false);
  }

  @Override
  public PageResult<BankDeletedPaper> listDeletedPapers(BankDeletedQuery query) {
    return PageResult.of(
        List.of(new BankDeletedPaper("PAPER-DEL-001", Instant.parse("2026-06-09T02:10:00Z"))),
        query.page(),
        query.size(),
        1L,
        false);
  }

  @Override
  public Optional<BankPaper> getPaper(String paperId) {
    if (!"PAPER-001".equals(paperId)) {
      return Optional.empty();
    }
    return Optional.of(
        new BankPaper(
            "PAPER-001",
            "PAPER-CODE-001",
            "PAPER-REF-001",
            UPDATED_AT,
            List.of(new BankPaperIncludedItem("ITEM-001", "ITEM-CODE-001")),
            Map.of("title", "Sample paper", "instructions", "시험 안내"),
            Map.of(
                "taxonomy", Map.of("schcd", "KNOU", "cspcd", "LMSBASIC"),
                "exam_type", "기말고사",
                "semester", "2026-1")));
  }

  private BankPaperSummary summary() {
    return new BankPaperSummary("PAPER-001", "PAPER-CODE-001", UPDATED_AT);
  }
}
