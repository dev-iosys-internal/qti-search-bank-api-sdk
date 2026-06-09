package com.iosys.qtisearch.bankapi.sample;

import com.iosys.qtisearch.bankapi.contract.BankDeletedItem;
import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankItemSummary;
import com.iosys.qtisearch.bankapi.contract.BankQtiInput;
import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankItemProvider;
import com.iosys.qtisearch.bankapi.core.BankItemQuery;
import com.iosys.qtisearch.bankapi.core.PageResult;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class SampleBankItemProvider implements BankItemProvider {

  private static final Instant UPDATED_AT = Instant.parse("2026-06-09T01:00:00Z");

  @Override
  public PageResult<BankItemSummary> listItems(BankItemQuery query) {
    return PageResult.of(List.of(summary()), query.page(), query.size(), 1L, false);
  }

  @Override
  public PageResult<BankItemSummary> listChangedItems(BankChangeQuery query) {
    return PageResult.of(List.of(summary()), query.page(), query.size(), 1L, false);
  }

  @Override
  public PageResult<BankDeletedItem> listDeletedItems(BankDeletedQuery query) {
    return PageResult.of(
        List.of(new BankDeletedItem("ITEM-DEL-001", Instant.parse("2026-06-09T02:00:00Z"))),
        query.page(),
        query.size(),
        1L,
        false);
  }

  @Override
  public Optional<BankItem> getItem(String itemId) {
    if (!"ITEM-001".equals(itemId)) {
      return Optional.empty();
    }
    return Optional.of(
        new BankItem(
            "ITEM-001",
            "ITEM-CODE-001",
            "QTI-REF-001",
            UPDATED_AT,
            BankQtiInput.extracted(),
            Map.of(
                "title", "Sample item",
                "stem", "검색용 문항 본문",
                "choices", List.of("보기 1", "보기 2"),
                "explanation", "검색용 해설"),
            Map.of(
                "taxonomy",
                    Map.of(
                        "schcd", "KNOU",
                        "cspcd", "LMSBASIC",
                        "class_codes", List.of("KNOU", "LMSBASIC", "0")),
                "exam_type", "기말고사",
                "item_type", "선다형",
                "difficulty", "중",
                "status", "사용가능")));
  }

  private BankItemSummary summary() {
    return new BankItemSummary("ITEM-001", "ITEM-CODE-001", UPDATED_AT);
  }
}
