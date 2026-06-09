package com.iosys.qtisearch.bankapi.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.iosys.qtisearch.bankapi.contract.BankDeletedItem;
import com.iosys.qtisearch.bankapi.contract.BankItem;
import com.iosys.qtisearch.bankapi.contract.BankItemSummary;
import com.iosys.qtisearch.bankapi.contract.BankQtiInput;
import com.iosys.qtisearch.bankapi.core.BankChangeQuery;
import com.iosys.qtisearch.bankapi.core.BankDeletedQuery;
import com.iosys.qtisearch.bankapi.core.BankItemProvider;
import com.iosys.qtisearch.bankapi.core.BankItemQuery;
import com.iosys.qtisearch.bankapi.core.PageResult;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(
    classes = BankApiAutoConfigurationTest.TestApp.class,
    properties = {
      "qti-search.bank-api.default-page-size=50",
      "qti-search.bank-api.auth.bearer-token=test-token"
    })
@AutoConfigureMockMvc
class BankApiAutoConfigurationTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void itemControllerUsesProviderAndEnvelope() throws Exception {
    mockMvc
        .perform(bankApiGet("/bank-api/items").header("X-Request-Id", "req-001"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Request-Id", "req-001"))
        .andExpect(jsonPath("$.success", is(true)))
        .andExpect(jsonPath("$.data.results[0].item_id", is("ITEM-001")))
        .andExpect(jsonPath("$.page.size", is(50)));
  }

  @Test
  void itemDetailReturnsNotFoundEnvelope() throws Exception {
    mockMvc
        .perform(bankApiGet("/bank-api/items/UNKNOWN"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.success", is(false)))
        .andExpect(jsonPath("$.error.code", is("BANK_ITEM_NOT_FOUND")));
  }

  @Test
  void itemDetailRejectsBlankItemId() throws Exception {
    mockMvc
        .perform(bankApiGet(URI.create("/bank-api/items/%20")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success", is(false)))
        .andExpect(jsonPath("$.error.code", is("VALIDATION_ERROR")));
  }

  @Test
  void ignoresUnsafeRequestIdHeader() throws Exception {
    mockMvc
        .perform(bankApiGet("/bank-api/items").header("X-Request-Id", "x".repeat(129)))
        .andExpect(status().isOk())
        .andExpect(header().doesNotExist("X-Request-Id"));
  }

  @Test
  void rejectsRequestsWithoutBankApiCredentials() throws Exception {
    mockMvc
        .perform(get("/bank-api/items"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.success", is(false)))
        .andExpect(jsonPath("$.error.code", is("UNAUTHORIZED")));
  }

  @Test
  void autoConfigurationBacksOffWhenDisabled() {
    new WebApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(BankApiAutoConfiguration.class))
        .withPropertyValues("qti-search.bank-api.enabled=false")
        .withBean(BankItemProvider.class, TestItemProvider::new)
        .run(context -> assertThat(context).doesNotHaveBean("bankItemController"));
  }

  @SpringBootConfiguration
  @EnableAutoConfiguration
  static class TestApp {

    @Bean
    BankItemProvider bankItemProvider() {
      return new TestItemProvider();
    }
  }

  private MockHttpServletRequestBuilder bankApiGet(String path) {
    return get(path)
        .header("Authorization", "Bearer test-token")
        .header("X-Search-Engine-Id", "qti-search-engine");
  }

  private MockHttpServletRequestBuilder bankApiGet(URI uri) {
    return get(uri)
        .header("Authorization", "Bearer test-token")
        .header("X-Search-Engine-Id", "qti-search-engine");
  }

  static class TestItemProvider implements BankItemProvider {
    private static final Instant UPDATED_AT = Instant.parse("2026-06-09T01:00:00Z");

    @Override
    public PageResult<BankItemSummary> listItems(BankItemQuery query) {
      return PageResult.of(
          List.of(new BankItemSummary("ITEM-001", "ITEM-CODE-001", UPDATED_AT)),
          query.page(),
          query.size(),
          1L,
          false);
    }

    @Override
    public PageResult<BankItemSummary> listChangedItems(BankChangeQuery query) {
      return listItems(new BankItemQuery(query.page(), query.size()));
    }

    @Override
    public PageResult<BankDeletedItem> listDeletedItems(BankDeletedQuery query) {
      return PageResult.of(List.of(), query.page(), query.size(), 0L, false);
    }

    @Override
    public Optional<BankItem> getItem(String itemId) {
      if (!"ITEM-001".equals(itemId)) {
        return Optional.empty();
      }
      return Optional.of(
          new BankItem(
              "ITEM-001",
              "ITEM-CODE-001",
              "QTI-REF-001",
              UPDATED_AT,
              BankQtiInput.extracted(),
              Map.of("title", "Sample"),
              Map.of()));
    }
  }
}
