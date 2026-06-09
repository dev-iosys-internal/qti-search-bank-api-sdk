package com.iosys.qtisearch.bankapi.testkit;

import static org.assertj.core.api.Assertions.assertThat;

import com.iosys.qtisearch.bankapi.contract.BankDeletedItem;
import com.iosys.qtisearch.bankapi.contract.BankDeletedPaper;
import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankItemSummary;
import com.iosys.qtisearch.bankapi.contract.BankPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaperIncludedItem;
import com.iosys.qtisearch.bankapi.contract.BankPaperSummary;
import com.iosys.qtisearch.bankapi.contract.BankQtiInput;

public final class BankApiContractAssertions {

  private BankApiContractAssertions() {}

  public static void assertValidItemSummary(BankItemSummary summary) {
    assertThat(summary).isNotNull();
    assertThat(summary.itemId()).isNotBlank();
    assertThat(summary.itemCode()).isNotBlank();
    assertThat(summary.sourceUpdatedAt()).isNotNull();
  }

  public static void assertValidDeletedItem(BankDeletedItem deleted) {
    assertThat(deleted).isNotNull();
    assertThat(deleted.itemId()).isNotBlank();
    assertThat(deleted.deletedAt()).isNotNull();
  }

  public static void assertValidItem(BankItem item) {
    assertThat(item).isNotNull();
    assertThat(item.itemId()).isNotBlank();
    assertThat(item.itemCode()).isNotBlank();
    assertThat(item.qtiReferenceId()).isNotBlank();
    assertThat(item.sourceUpdatedAt()).isNotNull();
    assertThat(item.qtiInput()).isNotNull();
    assertThat(item.qtiInput().type())
        .isIn(BankQtiInput.TYPE_EXTRACTED, BankQtiInput.TYPE_QTI_XML);
    if (BankQtiInput.TYPE_EXTRACTED.equals(item.qtiInput().type())) {
      assertThat(item.qtiInput().content()).isNullOrEmpty();
    }
    assertThat(item.texts()).isNotNull();
    assertThat(item.metadata()).isNotNull();
  }

  public static void assertValidPaperSummary(BankPaperSummary summary) {
    assertThat(summary).isNotNull();
    assertThat(summary.paperId()).isNotBlank();
    assertThat(summary.paperCode()).isNotBlank();
    assertThat(summary.sourceUpdatedAt()).isNotNull();
  }

  public static void assertValidDeletedPaper(BankDeletedPaper deleted) {
    assertThat(deleted).isNotNull();
    assertThat(deleted.paperId()).isNotBlank();
    assertThat(deleted.deletedAt()).isNotNull();
  }

  public static void assertValidPaper(BankPaper paper) {
    assertThat(paper).isNotNull();
    assertThat(paper.paperId()).isNotBlank();
    assertThat(paper.paperCode()).isNotBlank();
    assertThat(paper.paperReferenceId()).isNotBlank();
    assertThat(paper.sourceUpdatedAt()).isNotNull();
    assertThat(paper.includedItems()).isNotNull();
    for (BankPaperIncludedItem item : paper.includedItems()) {
      assertThat(item.itemId()).isNotBlank();
      assertThat(item.itemCode()).isNotBlank();
    }
    assertThat(paper.texts()).isNotNull();
    assertThat(paper.metadata()).isNotNull();
  }
}
