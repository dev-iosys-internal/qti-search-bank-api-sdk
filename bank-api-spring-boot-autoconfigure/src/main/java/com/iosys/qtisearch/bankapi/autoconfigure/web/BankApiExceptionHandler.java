package com.iosys.qtisearch.bankapi.autoconfigure.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iosys.qtisearch.bankapi.contract.BankError;
import com.iosys.qtisearch.bankapi.contract.BankErrorCode;
import com.iosys.qtisearch.bankapi.contract.BankResponseEnvelope;
import com.iosys.qtisearch.bankapi.core.exception.BankApiException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {BankItemController.class, BankPaperController.class})
public class BankApiExceptionHandler {

  private static final int MAX_MESSAGE_LENGTH = 500;
  private static final int MAX_DETAIL_LENGTH = 500;
  private static final int MAX_DETAILS_BYTES = 32 * 1024;
  private static final String REDACTED_DETAIL = "[detail redacted]";
  private static final String TRUNCATED_DETAIL = "details truncated.";

  private final ObjectMapper objectMapper = new ObjectMapper();

  @ExceptionHandler(BankApiException.class)
  public ResponseEntity<BankResponseEnvelope<Void>> handleBankApiException(BankApiException ex) {
    BankError error =
        BankError.of(ex.errorCode(), sanitize(ex.getMessage()), sanitizeDetails(ex.details()));
    return ResponseEntity.status(ex.httpStatus()).body(BankResponseEnvelope.failure(error));
  }

  @ExceptionHandler({
    MissingServletRequestParameterException.class,
    MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<BankResponseEnvelope<Void>> handleInvalidRequest(Exception ex) {
    BankError error = BankError.of(BankErrorCode.INVALID_REQUEST, sanitize(ex.getMessage()));
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(BankResponseEnvelope.failure(error));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<BankResponseEnvelope<Void>> handleUnexpected(Exception ex) {
    BankError error = BankError.of(BankErrorCode.INTERNAL_ERROR, "Internal error.");
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(BankResponseEnvelope.failure(error));
  }

  private String sanitize(String message) {
    if (message == null || message.isBlank()) {
      return "Request failed.";
    }
    if (containsSensitivePayload(message)) {
      return "Request failed.";
    }
    return truncate(message, MAX_MESSAGE_LENGTH);
  }

  private List<String> sanitizeDetails(List<String> details) {
    if (details == null || details.isEmpty()) {
      return List.of();
    }
    List<String> sanitized = new ArrayList<>();
    for (String detail : details) {
      String nextDetail = sanitizeDetail(detail);
      List<String> candidate = new ArrayList<>(sanitized);
      candidate.add(nextDetail);
      if (serializedDetailsBytes(candidate) > MAX_DETAILS_BYTES) {
        appendIfWithinLimit(sanitized, TRUNCATED_DETAIL);
        break;
      }
      sanitized.add(nextDetail);
    }
    return List.copyOf(sanitized);
  }

  private String sanitizeDetail(String detail) {
    if (detail == null || detail.isBlank()) {
      return "Request detail unavailable.";
    }
    if (containsSensitivePayload(detail)) {
      return REDACTED_DETAIL;
    }
    return truncate(detail, MAX_DETAIL_LENGTH);
  }

  private void appendIfWithinLimit(List<String> details, String detail) {
    List<String> candidate = new ArrayList<>(details);
    candidate.add(detail);
    if (serializedDetailsBytes(candidate) <= MAX_DETAILS_BYTES) {
      details.add(detail);
    }
  }

  private int serializedDetailsBytes(List<String> details) {
    try {
      return objectMapper.writeValueAsBytes(details).length;
    } catch (JsonProcessingException e) {
      return MAX_DETAILS_BYTES + 1;
    }
  }

  private String truncate(String value, int maxLength) {
    return value.length() > maxLength ? value.substring(0, maxLength) : value;
  }

  private boolean containsSensitivePayload(String value) {
    String lowerCase = value.toLowerCase(Locale.ROOT);
    return lowerCase.contains("<?xml")
        || lowerCase.contains("<assessmentitem")
        || lowerCase.contains("<assessmenttest")
        || lowerCase.contains("embedding")
        || lowerCase.contains("embedding_vector")
        || lowerCase.contains("embeddingvector")
        || lowerCase.contains("raw_score")
        || lowerCase.contains("rawscore")
        || lowerCase.contains("keyword_score")
        || lowerCase.contains("keywordscore")
        || lowerCase.contains("vector_score")
        || lowerCase.contains("vectorscore")
        || lowerCase.contains("metadata_score")
        || lowerCase.contains("metadatascore")
        || lowerCase.contains("raw_payload")
        || lowerCase.contains("rawpayload")
        || lowerCase.contains("raw_qti_xml")
        || lowerCase.contains("rawqtixml")
        || lowerCase.contains("full_qti_xml")
        || lowerCase.contains("fullqtixml");
  }
}
