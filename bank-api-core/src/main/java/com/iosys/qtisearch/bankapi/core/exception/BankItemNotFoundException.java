package com.iosys.qtisearch.bankapi.core.exception;

import com.iosys.qtisearch.bankapi.contract.BankErrorCode;

public class BankItemNotFoundException extends BankApiException {

  public BankItemNotFoundException(String itemId) {
    super(BankErrorCode.BANK_ITEM_NOT_FOUND, 404, "Item not found: " + itemId);
  }
}
