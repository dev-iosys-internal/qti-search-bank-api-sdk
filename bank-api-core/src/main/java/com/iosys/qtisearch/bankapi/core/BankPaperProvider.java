package com.iosys.qtisearch.bankapi.core;

import com.iosys.qtisearch.bankapi.contract.BankDeletedPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaper;
import com.iosys.qtisearch.bankapi.contract.BankPaperSummary;
import java.util.Optional;

public interface BankPaperProvider {

  PageResult<BankPaperSummary> listPapers(BankPaperQuery query);

  PageResult<BankPaperSummary> listChangedPapers(BankChangeQuery query);

  PageResult<BankDeletedPaper> listDeletedPapers(BankDeletedQuery query);

  Optional<BankPaper> getPaper(String paperId);
}
