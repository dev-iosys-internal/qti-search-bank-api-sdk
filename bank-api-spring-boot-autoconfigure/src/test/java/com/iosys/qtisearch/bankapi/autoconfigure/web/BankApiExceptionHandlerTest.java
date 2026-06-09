package com.iosys.qtisearch.bankapi.autoconfigure.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iosys.qtisearch.bankapi.contract.BankError;
import com.iosys.qtisearch.bankapi.contract.BankResponseEnvelope;
import com.iosys.qtisearch.bankapi.core.exception.BankValidationException;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class BankApiExceptionHandlerTest {

  private final BankApiExceptionHandler handler = new BankApiExceptionHandler();
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  void limitsErrorDetailsToConfiguredPayloadBudget() throws Exception {
    List<String> details =
        IntStream.range(0, 200)
            .mapToObj(index -> "detail-" + index + "-" + "x".repeat(500))
            .toList();

    ResponseEntity<BankResponseEnvelope<Void>> response =
        handler.handleBankApiException(new BankValidationException("Invalid request.", details));

    BankError error = response.getBody().error();
    assertThat(objectMapper.writeValueAsBytes(error.details()).length).isLessThanOrEqualTo(32 * 1024);
    assertThat(error.details()).contains("details truncated.");
  }

  @Test
  void redactsSensitivePayloadFromErrorMessagesAndDetails() {
    ResponseEntity<BankResponseEnvelope<Void>> response =
        handler.handleBankApiException(
            new BankValidationException(
                "raw_qti_xml payload rejected.",
                List.of(
                    "<assessmentItem>secret</assessmentItem>",
                    "rawPayload=secret",
                    "embeddingVector=[0.1,0.2]")));

    BankError error = response.getBody().error();
    assertThat(error.message()).isEqualTo("Request failed.");
    assertThat(error.details()).containsOnly("[detail redacted]");
  }
}
