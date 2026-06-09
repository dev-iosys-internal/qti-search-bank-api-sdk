package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;

public class BankPaperNotFoundException extends BankApiException {

  public BankPaperNotFoundException(String paperId) {
    super(BankErrorCode.BANK_PAPER_NOT_FOUND, 404, "Paper not found: " + paperId);
  }
}
