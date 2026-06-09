package com.iosys.qtisearch.bankapi.core;

import com.iosys.qtisearch.bankapi.contract.BankDeletedItem;
import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankItemSummary;
import java.util.Optional;

public interface BankItemProvider {

  PageResult<BankItemSummary> listItems(BankItemQuery query);

  PageResult<BankItemSummary> listChangedItems(BankChangeQuery query);

  PageResult<BankDeletedItem> listDeletedItems(BankDeletedQuery query);

  Optional<BankItem> getItem(String itemId);
}
