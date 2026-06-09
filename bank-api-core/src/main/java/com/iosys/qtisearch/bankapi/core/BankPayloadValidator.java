package com.iosys.qtisearch.bankapi.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.iosys.qtisearch.bankapi.contract.BankDeletedItem;
import com.iosys.qtisearch.bankapi.contract.BankDeletedPaper;
import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankItemSummary;
import com.iosys.qtisearch.bankapi.contract.BankPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaperIncludedItem;
import com.iosys.qtisearch.bankapi.contract.BankPaperSummary;
import com.iosys.qtisearch.bankapi.contract.BankQtiInput;
import com.iosys.qtisearch.bankapi.core.exception.BankPayloadTooLargeException;
import com.iosys.qtisearch.bankapi.core.exception.BankProviderContractException;
import com.iosys.qtisearch.bankapi.core.exception.BankValidationException;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class BankPayloadValidator {

  private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};
  private static final Set<String> FORBIDDEN_FIELDS =
      Set.of(
          "embedding",
          "embeddingvector",
          "vector",
          "rawscore",
          "keywordscore",
          "vectorscore",
          "metadatascore",
          "fullqtixml",
          "rawqtixml",
          "qtixml",
          "rawpayload");

  private final ObjectMapper objectMapper;
  private final int maxPageSize;
  private final int maxTextsBytes;
  private final int maxMetadataBytes;
  private final int maxQtiContentBytes;
  private final boolean exposeQtiXml;
  private final boolean failOnForbiddenField;

  public BankPayloadValidator(
      int maxPageSize,
      int maxTextsBytes,
      int maxMetadataBytes,
      int maxQtiContentBytes,
      boolean exposeQtiXml,
      boolean failOnForbiddenField) {
    this.objectMapper = new ObjectMapper().findAndRegisterModules();
    this.maxPageSize = maxPageSize;
    this.maxTextsBytes = maxTextsBytes;
    this.maxMetadataBytes = maxMetadataBytes;
    this.maxQtiContentBytes = maxQtiContentBytes;
    this.exposeQtiXml = exposeQtiXml;
    this.failOnForbiddenField = failOnForbiddenField;
  }

  public void validatePage(int page, int size) {
    if (page < 1) {
      throw new BankValidationException("page must be greater than or equal to 1");
    }
    if (size < 1) {
      throw new BankValidationException("size must be greater than or equal to 1");
    }
    if (size > maxPageSize) {
      throw new BankValidationException("size must be less than or equal to " + maxPageSize);
    }
  }

  public void validateUpdatedWindow(Instant from, Instant to) {
    if (from == null) {
      throw new BankValidationException("updated_from is required");
    }
    if (to != null && !to.isAfter(from)) {
      throw new BankValidationException("updated_to must be after updated_from");
    }
  }

  public void validateDeletedWindow(Instant from, Instant to) {
    if (from == null) {
      throw new BankValidationException("deleted_from is required");
    }
    if (to != null && !to.isAfter(from)) {
      throw new BankValidationException("deleted_to must be after deleted_from");
    }
  }

  public void validateItemId(String itemId) {
    if (!hasText(itemId)) {
      throw new BankValidationException("item_id is required");
    }
  }

  public void validatePaperId(String paperId) {
    if (!hasText(paperId)) {
      throw new BankValidationException("paper_id is required");
    }
  }

  public BankItem sanitizeItem(BankItem item) {
    if (item == null || failOnForbiddenField) {
      return item;
    }
    return new BankItem(
        item.itemId(),
        item.itemCode(),
        item.qtiReferenceId(),
        item.sourceUpdatedAt(),
        item.qtiInput(),
        sanitizeMap(item.texts()),
        sanitizeMap(item.metadata()));
  }

  public BankPaper sanitizePaper(BankPaper paper) {
    if (paper == null || failOnForbiddenField) {
      return paper;
    }
    return new BankPaper(
        paper.paperId(),
        paper.paperCode(),
        paper.paperReferenceId(),
        paper.sourceUpdatedAt(),
        paper.includedItems(),
        sanitizeMap(paper.texts()),
        sanitizeMap(paper.metadata()));
  }

  public void validateItemSummary(BankItemSummary summary) {
    require(summary != null, "item summary must not be null");
    requireText(summary.itemId(), "item_id is required");
    requireText(summary.itemCode(), "item_code is required");
    require(summary.sourceUpdatedAt() != null, "source_updated_at is required");
  }

  public void validateDeletedItem(BankDeletedItem deleted) {
    require(deleted != null, "deleted item must not be null");
    requireText(deleted.itemId(), "item_id is required");
    require(deleted.deletedAt() != null, "deleted_at is required");
  }

  public void validateItem(BankItem item) {
    require(item != null, "item detail must not be null");
    requireText(item.itemId(), "item_id is required");
    requireText(item.itemCode(), "item_code is required");
    requireText(item.qtiReferenceId(), "qti_reference_id is required");
    require(item.sourceUpdatedAt() != null, "source_updated_at is required");
    require(item.qtiInput() != null, "qti_input is required");
    validateQtiInput(item.qtiInput());
    validateMap("texts", item.texts(), maxTextsBytes);
    validateMap("metadata", item.metadata(), maxMetadataBytes);
  }

  public void validatePaperSummary(BankPaperSummary summary) {
    require(summary != null, "paper summary must not be null");
    requireText(summary.paperId(), "paper_id is required");
    requireText(summary.paperCode(), "paper_code is required");
    require(summary.sourceUpdatedAt() != null, "source_updated_at is required");
  }

  public void validateDeletedPaper(BankDeletedPaper deleted) {
    require(deleted != null, "deleted paper must not be null");
    requireText(deleted.paperId(), "paper_id is required");
    require(deleted.deletedAt() != null, "deleted_at is required");
  }

  public void validatePaper(BankPaper paper) {
    require(paper != null, "paper detail must not be null");
    requireText(paper.paperId(), "paper_id is required");
    requireText(paper.paperCode(), "paper_code is required");
    requireText(paper.paperReferenceId(), "paper_reference_id is required");
    require(paper.sourceUpdatedAt() != null, "source_updated_at is required");
    if (paper.includedItems() != null) {
      for (BankPaperIncludedItem item : paper.includedItems()) {
        require(item != null, "included item must not be null");
        requireText(item.itemId(), "included item_id is required");
        requireText(item.itemCode(), "included item_code is required");
      }
    }
    validateMap("texts", paper.texts(), maxTextsBytes);
    validateMap("metadata", paper.metadata(), maxMetadataBytes);
  }

  private void validateQtiInput(BankQtiInput input) {
    requireText(input.type(), "qti_input.type is required");
    if (!BankQtiInput.TYPE_EXTRACTED.equals(input.type())
        && !BankQtiInput.TYPE_QTI_XML.equals(input.type())) {
      throw new BankProviderContractException("unsupported qti_input.type: " + input.type());
    }
    if (BankQtiInput.TYPE_EXTRACTED.equals(input.type()) && hasText(input.content())) {
      throw new BankProviderContractException("qti_input.content must be empty when type is extracted");
    }
    if (BankQtiInput.TYPE_QTI_XML.equals(input.type())) {
      if (!exposeQtiXml) {
        throw new BankProviderContractException("qti_input.type=qti_xml is disabled");
      }
      if (!hasText(input.content())) {
        throw new BankProviderContractException("qti_input.content is required when type is qti_xml");
      }
      if (input.content().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > maxQtiContentBytes) {
        throw new BankPayloadTooLargeException("qti_input.content exceeds configured size limit");
      }
    }
  }

  private void validateMap(String name, Map<String, Object> map, int maxBytes) {
    if (map == null) {
      return;
    }
    if (failOnForbiddenField) {
      Set<String> forbidden = new HashSet<>();
      collectForbiddenKeys(toJsonTree(map), forbidden);
      if (!forbidden.isEmpty()) {
        throw new BankProviderContractException(
            name + " contains forbidden fields: " + String.join(", ", forbidden));
      }
    }
    int bytes = serializedBytes(map);
    if (bytes > maxBytes) {
      throw new BankPayloadTooLargeException(name + " exceeds configured size limit");
    }
  }

  private JsonNode toJsonTree(Object value) {
    try {
      return objectMapper.valueToTree(value);
    } catch (IllegalArgumentException e) {
      throw new BankProviderContractException("payload is not JSON serializable");
    }
  }

  private Map<String, Object> sanitizeMap(Map<String, Object> map) {
    if (map == null || map.isEmpty()) {
      return Map.of();
    }
    return objectMapper.convertValue(removeForbiddenKeys(toJsonTree(map)), MAP_TYPE);
  }

  private JsonNode removeForbiddenKeys(JsonNode value) {
    if (value == null || value.isNull()) {
      return objectMapper.nullNode();
    }
    if (value.isObject()) {
      ObjectNode objectNode = objectMapper.createObjectNode();
      for (Map.Entry<String, JsonNode> entry : value.properties()) {
        if (!isForbiddenKey(entry.getKey())) {
          objectNode.set(entry.getKey(), removeForbiddenKeys(entry.getValue()));
        }
      }
      return objectNode;
    }
    if (value.isArray()) {
      ArrayNode arrayNode = objectMapper.createArrayNode();
      for (JsonNode item : value) {
        arrayNode.add(removeForbiddenKeys(item));
      }
      return arrayNode;
    }
    return value.deepCopy();
  }

  private void collectForbiddenKeys(JsonNode value, Set<String> forbidden) {
    if (value == null || value.isNull()) {
      return;
    }
    if (value.isObject()) {
      for (Map.Entry<String, JsonNode> entry : value.properties()) {
        String key = entry.getKey();
        if (isForbiddenKey(key)) {
          forbidden.add(key);
        }
        collectForbiddenKeys(entry.getValue(), forbidden);
      }
      return;
    }
    if (value.isArray()) {
      for (JsonNode item : value) {
        collectForbiddenKeys(item, forbidden);
      }
    }
  }

  private boolean isForbiddenKey(String key) {
    return FORBIDDEN_FIELDS.contains(normalizeKey(key));
  }

  private String normalizeKey(String key) {
    String lowerCase = key == null ? "" : key.toLowerCase(Locale.ROOT);
    StringBuilder normalized = new StringBuilder(lowerCase.length());
    for (int i = 0; i < lowerCase.length(); i++) {
      char ch = lowerCase.charAt(i);
      if (Character.isLetterOrDigit(ch)) {
        normalized.append(ch);
      }
    }
    return normalized.toString();
  }

  private int serializedBytes(Object value) {
    try {
      return objectMapper.writeValueAsBytes(value).length;
    } catch (JsonProcessingException e) {
      throw new BankProviderContractException("payload is not JSON serializable");
    }
  }

  private void require(boolean condition, String message) {
    if (!condition) {
      throw new BankProviderContractException(message);
    }
  }

  private void requireText(String value, String message) {
    require(hasText(value), message);
  }

  private boolean hasText(String value) {
    return value != null && !value.isBlank();
  }
}
