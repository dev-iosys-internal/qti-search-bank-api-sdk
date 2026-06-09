package com.iosys.qtisearch.bankapi.sample;

import com.iosys.qtisearch.bankapi.core.BankItemProvider;
import com.iosys.qtisearch.bankapi.testkit.BankItemProviderContractTestSupport;

class SampleBankItemProviderContractTest extends BankItemProviderContractTestSupport {

  private final SampleBankItemProvider provider = new SampleBankItemProvider();

  @Override
  protected BankItemProvider provider() {
    return provider;
  }

  @Override
  protected String existingItemId() {
    return "ITEM-001";
  }
}
