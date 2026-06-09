package com.iosys.qtisearch.bankapi.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "qti-search.bank-api")
public class BankApiProperties {

  private boolean enabled = true;
  private String basePath = "/bank-api";
  private int defaultPageSize = 500;
  private int maxPageSize = 1000;
  private int maxTextsBytes = 1_048_576;
  private int maxMetadataBytes = 524_288;
  private int maxQtiContentBytes = 2_097_152;
  private boolean exposeQtiXml = false;
  private boolean failOnForbiddenField = true;
  private Auth auth = new Auth();

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getBasePath() {
    return basePath;
  }

  public void setBasePath(String basePath) {
    this.basePath = basePath;
  }

  public int getDefaultPageSize() {
    return defaultPageSize;
  }

  public void setDefaultPageSize(int defaultPageSize) {
    this.defaultPageSize = defaultPageSize;
  }

  public int getMaxPageSize() {
    return maxPageSize;
  }

  public void setMaxPageSize(int maxPageSize) {
    this.maxPageSize = maxPageSize;
  }

  public int getMaxTextsBytes() {
    return maxTextsBytes;
  }

  public void setMaxTextsBytes(int maxTextsBytes) {
    this.maxTextsBytes = maxTextsBytes;
  }

  public int getMaxMetadataBytes() {
    return maxMetadataBytes;
  }

  public void setMaxMetadataBytes(int maxMetadataBytes) {
    this.maxMetadataBytes = maxMetadataBytes;
  }

  public int getMaxQtiContentBytes() {
    return maxQtiContentBytes;
  }

  public void setMaxQtiContentBytes(int maxQtiContentBytes) {
    this.maxQtiContentBytes = maxQtiContentBytes;
  }

  public boolean isExposeQtiXml() {
    return exposeQtiXml;
  }

  public void setExposeQtiXml(boolean exposeQtiXml) {
    this.exposeQtiXml = exposeQtiXml;
  }

  public boolean isFailOnForbiddenField() {
    return failOnForbiddenField;
  }

  public void setFailOnForbiddenField(boolean failOnForbiddenField) {
    this.failOnForbiddenField = failOnForbiddenField;
  }

  public Auth getAuth() {
    return auth;
  }

  public void setAuth(Auth auth) {
    this.auth = auth;
  }

  public static class Auth {
    private boolean enabled = true;
    private String bearerToken = "";
    private String requiredSearchEngineId = "qti-search-engine";

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    public String getBearerToken() {
      return bearerToken;
    }

    public void setBearerToken(String bearerToken) {
      this.bearerToken = bearerToken;
    }

    public String getRequiredSearchEngineId() {
      return requiredSearchEngineId;
    }

    public void setRequiredSearchEngineId(String requiredSearchEngineId) {
      this.requiredSearchEngineId = requiredSearchEngineId;
    }
  }
}
