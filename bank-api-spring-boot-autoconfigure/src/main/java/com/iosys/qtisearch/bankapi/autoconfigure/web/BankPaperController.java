package com.iosys.qtisearch.bankapi.autoconfigure.web;

import com.iosys.qtisearch.bankapi.autoconfigure.BankApiProperties;
import com.iosys.qtisearch.bankapi.contract.BankDeletedPaper;
import com.iosys.qtisearch.bankapi.contract.BankPage;
import com.iosys.qtisearch.bankapi.contract.BankPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaperSummary;
import com.iosys.qtisearch.bankapi.contract.BankResponseEnvelope;
import com.iosys.qtisearch.bankapi.contract.BankResults;
import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankPaperProvider;
import com.iosys.qtisearch.bankapi.core.BankPaperQuery;
import com.iosys.qtisearch.bankapi.core.BankPayloadValidator;
import com.iosys.qtisearch.bankapi.core.PageResult;
import com.iosys.qtisearch.bankapi.core.exception.BankPaperNotFoundException;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${qti-search.bank-api.base-path:/bank-api}/papers")
public class BankPaperController {

  private final BankPaperProvider provider;
  private final BankPayloadValidator validator;
  private final BankApiProperties properties;

  public BankPaperController(
      BankPaperProvider provider, BankPayloadValidator validator, BankApiProperties properties) {
    this.provider = provider;
    this.validator = validator;
    this.properties = properties;
  }

  @GetMapping
  public BankResponseEnvelope<BankResults<BankPaperSummary>> listPapers(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "size", required = false) Integer size) {
    int effectiveSize = effectiveSize(size);
    validator.validatePage(page, effectiveSize);
    PageResult<BankPaperSummary> result =
        provider.listPapers(new BankPaperQuery(page, effectiveSize));
    result.results().forEach(validator::validatePaperSummary);
    return pageEnvelope(result);
  }

  @GetMapping("/changes")
  public BankResponseEnvelope<BankResults<BankPaperSummary>> listChangedPapers(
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
    PageResult<BankPaperSummary> result =
        provider.listChangedPapers(new BankChangeQuery(page, effectiveSize, updatedFrom, updatedTo));
    result.results().forEach(validator::validatePaperSummary);
    return pageEnvelope(result);
  }

  @GetMapping("/deleted")
  public BankResponseEnvelope<BankResults<BankDeletedPaper>> listDeletedPapers(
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
    PageResult<BankDeletedPaper> result =
        provider.listDeletedPapers(new BankDeletedQuery(page, effectiveSize, deletedFrom, deletedTo));
    result.results().forEach(validator::validateDeletedPaper);
    return pageEnvelope(result);
  }

  @GetMapping("/{paper_id}")
  public BankResponseEnvelope<BankPaper> getPaper(@PathVariable("paper_id") String paperId) {
    validator.validatePaperId(paperId);
    BankPaper paper =
        provider.getPaper(paperId).orElseThrow(() -> new BankPaperNotFoundException(paperId));
    paper = validator.sanitizePaper(paper);
    validator.validatePaper(paper);
    return BankResponseEnvelope.success(paper);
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
