package com.iosys.qtisearch.bankapi.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BankContractSerializationTest {

  private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

  @Test
  void serializesItemDetailWithSnakeCaseContractFields() throws Exception {
    BankItem item =
        new BankItem(
            "ITEM-001",
            "ITEM-CODE-001",
            "QTI-REF-001",
            Instant.parse("2026-06-09T01:00:00Z"),
            BankQtiInput.extracted(),
            Map.of("title", "Sample"),
            Map.of("difficulty", "중"));

    String json = objectMapper.writeValueAsString(item);

    assertThat(json).contains("\"item_id\":\"ITEM-001\"");
    assertThat(json).contains("\"item_code\":\"ITEM-CODE-001\"");
    assertThat(json).contains("\"qti_reference_id\":\"QTI-REF-001\"");
    assertThat(json).contains("\"source_updated_at\"");
    assertThat(json).contains("\"qti_input\"");
  }

  @Test
  void serializesPageEnvelope() throws Exception {
    BankResponseEnvelope<BankResults<BankItemSummary>> envelope =
        BankResponseEnvelope.page(
            new BankResults<>(
                List.of(
                    new BankItemSummary(
                        "ITEM-001", "ITEM-CODE-001", Instant.parse("2026-06-09T01:00:00Z")))),
            BankPage.of(1, 500, null, false));

    String json = objectMapper.writeValueAsString(envelope);

    assertThat(json).contains("\"success\":true");
    assertThat(json).contains("\"results\"");
    assertThat(json).contains("\"total_count\":null");
    assertThat(json).contains("\"has_next\":false");
  }

  @Test
  void normalizesNullableCollections() {
    BankItem item =
        new BankItem(
            "ITEM-001",
            "ITEM-CODE-001",
            "QTI-REF-001",
            Instant.parse("2026-06-09T01:00:00Z"),
            BankQtiInput.extracted(),
            null,
            null);
    BankPaper paper =
        new BankPaper(
            "PAPER-001",
            "PAPER-CODE-001",
            "PAPER-REF-001",
            Instant.parse("2026-06-09T01:00:00Z"),
            null,
            null,
            null);

    assertThat(item.texts()).isEmpty();
    assertThat(item.metadata()).isEmpty();
    assertThat(paper.includedItems()).isEmpty();
    assertThat(paper.texts()).isEmpty();
    assertThat(paper.metadata()).isEmpty();
  }
}
