package com.iosys.qtisearch.bankapi.sample;

import com.iosys.qtisearch.bankapi.core.BankPaperProvider;
import com.iosys.qtisearch.bankapi.testkit.BankPaperProviderContractTestSupport;

class SampleBankPaperProviderContractTest extends BankPaperProviderContractTestSupport {

  private final SampleBankPaperProvider provider = new SampleBankPaperProvider();

  @Override
  protected BankPaperProvider provider() {
    return provider;
  }

  @Override
  protected String existingPaperId() {
    return "PAPER-001";
  }
}
