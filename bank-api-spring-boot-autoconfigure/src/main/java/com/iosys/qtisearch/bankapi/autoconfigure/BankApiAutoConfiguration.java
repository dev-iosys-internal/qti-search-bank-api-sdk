package com.iosys.qtisearch.bankapi.autoconfigure;

import com.iosys.qtisearch.bankapi.autoconfigure.web.BankApiExceptionHandler;
import com.iosys.qtisearch.bankapi.autoconfigure.web.BankApiWebMvcConfigurer;
import com.iosys.qtisearch.bankapi.autoconfigure.web.BankItemController;
import com.iosys.qtisearch.bankapi.autoconfigure.web.BankPaperController;
import com.iosys.qtisearch.bankapi.core.BankItemProvider;
import com.iosys.qtisearch.bankapi.core.BankPaperProvider;
import com.iosys.qtisearch.bankapi.core.BankPayloadValidator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(BankApiProperties.class)
@ConditionalOnProperty(prefix = "qti-search.bank-api", name = "enabled", havingValue = "true", matchIfMissing = true)
public class BankApiAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public BankPayloadValidator bankPayloadValidator(BankApiProperties properties) {
    return new BankPayloadValidator(
        properties.getMaxPageSize(),
        properties.getMaxTextsBytes(),
        properties.getMaxMetadataBytes(),
        properties.getMaxQtiContentBytes(),
        properties.isExposeQtiXml(),
        properties.isFailOnForbiddenField());
  }

  @Bean
  @ConditionalOnBean(BankItemProvider.class)
  public BankItemController bankItemController(
      BankItemProvider provider, BankPayloadValidator validator, BankApiProperties properties) {
    return new BankItemController(provider, validator, properties);
  }

  @Bean
  @ConditionalOnBean(BankPaperProvider.class)
  public BankPaperController bankPaperController(
      BankPaperProvider provider, BankPayloadValidator validator, BankApiProperties properties) {
    return new BankPaperController(provider, validator, properties);
  }

  @Bean
  public BankApiExceptionHandler bankApiExceptionHandler() {
    return new BankApiExceptionHandler();
  }

  @Bean
  public BankApiWebMvcConfigurer bankApiWebMvcConfigurer(BankApiProperties properties) {
    return new BankApiWebMvcConfigurer(properties);
  }
}
