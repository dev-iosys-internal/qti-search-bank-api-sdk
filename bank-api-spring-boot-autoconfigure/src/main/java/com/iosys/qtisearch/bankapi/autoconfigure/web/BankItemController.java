package com.iosys.qtisearch.bankapi.autoconfigure.web;

import com.iosys.qtisearch.bankapi.autoconfigure.BankApiProperties;
import com.iosys.qtisearch.bankapi.contract.BankDeletedItem;
import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankItemSummary;
import com.iosys.qtisearch.bankapi.contract.BankPage;
import com.iosys.qtisearch.bankapi.contract.BankResponseEnvelope;
import com.iosys.qtisearch.bankapi.contract.BankResults;
import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankItemProvider;
import com.iosys.qtisearch.bankapi.core.BankItemQuery;
import com.iosys.qtisearch.bankapi.core.BankPayloadValidator;
import com.iosys.qtisearch.bankapi.core.PageResult;
import com.iosys.qtisearch.bankapi.core.exception.BankItemNotFoundException;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${qti-search.bank-api.base-path:/bank-api}/items")
public class BankItemController {

  private final BankItemProvider provider;
  private final BankPayloadValidator validator;
  private final BankApiProperties properties;

  public BankItemController(
      BankItemProvider provider, BankPayloadValidator validator, BankApiProperties properties) {
    this.provider = provider;
    this.validator = validator;
    this.properties = properties;
  }

  @GetMapping
  public BankResponseEnvelope<BankResults<BankItemSummary>> listItems(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "size", required = false) Integer size) {
    int effectiveSize = effectiveSize(size);
    validator.validatePage(page, effectiveSize);
    PageResult<BankItemSummary> result = provider.listItems(new BankItemQuery(page, effectiveSize));
    result.results().forEach(validator::validateItemSummary);
    return pageEnvelope(result);
  }

  @GetMapping("/changes")
  public BankResponseEnvelope<BankResults<BankItemSummary>> listChangedItems(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "size", required = false) Integer size,
      @RequestParam("updated_from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          Instant updatedFrom,
      @RequestParam(value = "updated_to", required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          Instant updatedTo) {
    int effectiveSize = effectiveSize(size);
    validator.validatePage(page, effectiveSize);
    validator.validateUpdatedWindow(updatedFrom, updatedTo);
    PageResult<BankItemSummary> result =
        provider.listChangedItems(new BankChangeQuery(page, effectiveSize, updatedFrom, updatedTo));
    result.results().forEach(validator::validateItemSummary);
    return pageEnvelope(result);
  }

  @GetMapping("/deleted")
  public BankResponseEnvelope<BankResults<BankDeletedItem>> listDeletedItems(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "size", required = false) Integer size,
      @RequestParam("deleted_from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          Instant deletedFrom,
      @RequestParam(value = "deleted_to", required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          Instant deletedTo) {
    int effectiveSize = effectiveSize(size);
    validator.validatePage(page, effectiveSize);
    validator.validateDeletedWindow(deletedFrom, deletedTo);
    PageResult<BankDeletedItem> result =
        provider.listDeletedItems(new BankDeletedQuery(page, effectiveSize, deletedFrom, deletedTo));
    result.results().forEach(validator::validateDeletedItem);
    return pageEnvelope(result);
  }

  @GetMapping("/{item_id}")
  public BankResponseEnvelope<BankItem> getItem(@PathVariable("item_id") String itemId) {
    validator.validateItemId(itemId);
    BankItem item = provider.getItem(itemId).orElseThrow(() -> new BankItemNotFoundException(itemId));
    item = validator.sanitizeItem(item);
    validator.validateItem(item);
    return BankResponseEnvelope.success(item);
  }

  private int effectiveSize(Integer size) {
    return size == null ? properties.getDefaultPageSize() : size;
  }

  private <T> BankResponseEnvelope<BankResults<T>> pageEnvelope(PageResult<T> result) {
    BankPage page =
        BankPage.of(result.page(), result.size(), result.totalCount(), result.hasNext());
    return BankResponseEnvelope.page(new BankResults<>(result.results()), page);
  }
}
