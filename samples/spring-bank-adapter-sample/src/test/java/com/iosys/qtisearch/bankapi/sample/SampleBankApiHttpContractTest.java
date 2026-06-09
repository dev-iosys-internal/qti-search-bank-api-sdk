package com.iosys.qtisearch.bankapi.sample;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class SampleBankApiHttpContractTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void exposesItemEndpoints() throws Exception {
    mockMvc
        .perform(bankApiGet("/bank-api/items?page=1&size=10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success", is(true)))
        .andExpect(jsonPath("$.data.results[0].item_id", is("ITEM-001")))
        .andExpect(jsonPath("$.page.has_next", is(false)));

    mockMvc
        .perform(bankApiGet("/bank-api/items/ITEM-001"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success", is(true)))
        .andExpect(jsonPath("$.data.item_id", is("ITEM-001")))
        .andExpect(jsonPath("$.data.qti_input.type", is("extracted")));
  }

  @Test
  void exposesPaperEndpoints() throws Exception {
    mockMvc
        .perform(bankApiGet("/bank-api/papers?page=1&size=10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success", is(true)))
        .andExpect(jsonPath("$.data.results[0].paper_id", is("PAPER-001")));

    mockMvc
        .perform(bankApiGet("/bank-api/papers/PAPER-001"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success", is(true)))
        .andExpect(jsonPath("$.data.paper_id", is("PAPER-001")))
        .andExpect(jsonPath("$.data.included_items[0].item_id", is("ITEM-001")));
  }

  @Test
  void validatesRequiredSinceParameters() throws Exception {
    mockMvc
        .perform(bankApiGet("/bank-api/items/changes?page=1&size=10"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success", is(false)))
        .andExpect(jsonPath("$.error.code", is("INVALID_REQUEST")));
  }

  @Test
  void validatesBlankPaperId() throws Exception {
    mockMvc
        .perform(bankApiGet(URI.create("/bank-api/papers/%20")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success", is(false)))
        .andExpect(jsonPath("$.error.code", is("VALIDATION_ERROR")));
  }

  private MockHttpServletRequestBuilder bankApiGet(String path) {
    return get(path)
        .header("Authorization", "Bearer sample-search-token")
        .header("X-Search-Engine-Id", "qti-search-engine");
  }

  private MockHttpServletRequestBuilder bankApiGet(URI uri) {
    return get(uri)
        .header("Authorization", "Bearer sample-search-token")
        .header("X-Search-Engine-Id", "qti-search-engine");
  }
}
