package com.iosys.qtisearch.bankapi.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaperIncludedItem;
import com.iosys.qtisearch.bankapi.contract.BankQtiInput;
import com.iosys.qtisearch.bankapi.core.exception.BankPayloadTooLargeException;
import com.iosys.qtisearch.bankapi.core.exception.BankProviderContractException;
import com.iosys.qtisearch.bankapi.core.exception.BankValidationException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BankPayloadValidatorTest {

  private final BankPayloadValidator validator =
      new BankPayloadValidator(1000, 1024, 1024, 2048, false, true);

  @Test
  void rejectsInvalidPage() {
    assertThatThrownBy(() -> validator.validatePage(0, 10))
        .isInstanceOf(BankValidationException.class)
        .hasMessageContaining("page");
  }

  @Test
  void rejectsForbiddenMetadataFields() {
    BankItem item =
        validItemWithMetadata(Map.of("embedding_vector", java.util.List.of(0.1, 0.2)));

    assertThatThrownBy(() -> validator.validateItem(item))
        .isInstanceOf(BankProviderContractException.class)
        .hasMessageContaining("forbidden");
  }

  @Test
  void rejectsForbiddenCamelCaseFieldsInsidePojoValues() {
    BankItem item = validItemWithMetadata(Map.of("nested", new UnsafeMetadata(List.of(0.1, 0.2))));

    assertThatThrownBy(() -> validator.validateItem(item))
        .isInstanceOf(BankProviderContractException.class)
        .hasMessageContaining("embeddingVector");
  }

  @Test
  void rejectsQtiXmlWhenDisabled() {
    BankItem item =
        new BankItem(
            "ITEM-001",
            "ITEM-CODE-001",
            "QTI-REF-001",
            Instant.parse("2026-06-09T01:00:00Z"),
            BankQtiInput.qtiXml("<assessmentItem/>"),
            Map.of("title", "Sample"),
            Map.of());

    assertThatThrownBy(() -> validator.validateItem(item))
        .isInstanceOf(BankProviderContractException.class)
        .hasMessageContaining("qti_xml is disabled");
  }

  @Test
  void rejectsOversizedTexts() {
    BankPayloadValidator smallValidator = new BankPayloadValidator(1000, 16, 1024, 2048, false, true);
    BankItem item = validItemWithTexts(Map.of("stem", "012345678901234567890123456789"));

    assertThatThrownBy(() -> smallValidator.validateItem(item))
        .isInstanceOf(BankPayloadTooLargeException.class)
        .hasMessageContaining("texts");
  }

  @Test
  void stripsForbiddenFieldsWhenConfiguredNotToFail() {
    BankPayloadValidator stripValidator =
        new BankPayloadValidator(1000, 1024, 1024, 2048, false, false);
    BankItem item =
        validItemWithMetadata(Map.of("difficulty", "medium", "nested", new UnsafeMetadata(List.of(0.1, 0.2))));
    BankPaper paper =
        new BankPaper(
            "PAPER-001",
            "PAPER-CODE-001",
            "PAPER-REF-001",
            Instant.parse("2026-06-09T01:00:00Z"),
            List.of(new BankPaperIncludedItem("ITEM-001", "ITEM-CODE-001")),
            Map.of("title", "Paper", "raw_payload", "secret"),
            Map.of("metadata_score", 0.9, "exam_type", "midterm"));

    BankItem sanitizedItem = stripValidator.sanitizeItem(item);
    BankPaper sanitizedPaper = stripValidator.sanitizePaper(paper);

    assertThat(sanitizedItem.metadata()).containsEntry("difficulty", "medium");
    assertThat(sanitizedItem.metadata().toString()).doesNotContain("embeddingVector");
    assertThat(sanitizedPaper.texts()).containsEntry("title", "Paper");
    assertThat(sanitizedPaper.texts()).doesNotContainKey("raw_payload");
    assertThat(sanitizedPaper.metadata()).containsEntry("exam_type", "midterm");
    assertThat(sanitizedPaper.metadata()).doesNotContainKey("metadata_score");
  }

  private BankItem validItemWithMetadata(Map<String, Object> metadata) {
    return new BankItem(
        "ITEM-001",
        "ITEM-CODE-001",
        "QTI-REF-001",
        Instant.parse("2026-06-09T01:00:00Z"),
        BankQtiInput.extracted(),
        Map.of("title", "Sample"),
        metadata);
  }

  private BankItem validItemWithTexts(Map<String, Object> texts) {
    return new BankItem(
        "ITEM-001",
        "ITEM-CODE-001",
        "QTI-REF-001",
        Instant.parse("2026-06-09T01:00:00Z"),
        BankQtiInput.extracted(),
        texts,
        Map.of());
  }

  private record UnsafeMetadata(List<Double> embeddingVector) {}
}
