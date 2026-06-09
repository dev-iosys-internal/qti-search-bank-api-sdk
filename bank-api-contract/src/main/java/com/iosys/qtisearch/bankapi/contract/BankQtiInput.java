package com.iosys.qtisearch.bankapi.contract;

public record BankQtiInput(String type, String content) {

  public static final String TYPE_EXTRACTED = "extracted";
  public static final String TYPE_QTI_XML = "qti_xml";

  public static BankQtiInput extracted() {
    return new BankQtiInput(TYPE_EXTRACTED, null);
  }

  public static BankQtiInput qtiXml(String content) {
    return new BankQtiInput(TYPE_QTI_XML, content);
  }
}
