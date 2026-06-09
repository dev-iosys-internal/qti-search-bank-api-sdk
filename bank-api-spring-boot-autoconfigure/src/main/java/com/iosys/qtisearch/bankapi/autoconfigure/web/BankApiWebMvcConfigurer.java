package com.iosys.qtisearch.bankapi.autoconfigure.web;

import com.iosys.qtisearch.bankapi.autoconfigure.BankApiProperties;
import com.iosys.qtisearch.bankapi.core.exception.BankForbiddenException;
import com.iosys.qtisearch.bankapi.core.exception.BankUnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class BankApiWebMvcConfigurer implements WebMvcConfigurer {

  private final BankApiProperties properties;

  public BankApiWebMvcConfigurer(BankApiProperties properties) {
    this.properties = properties;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    String pattern = normalizedBasePath() + "/**";
    registry.addInterceptor(new BankApiRequestIdInterceptor()).addPathPatterns(pattern);
    if (properties.getAuth().isEnabled()) {
      registry.addInterceptor(new BankApiAuthInterceptor(properties)).addPathPatterns(pattern);
    }
  }

  private String normalizedBasePath() {
    String basePath = properties.getBasePath();
    if (basePath == null || basePath.isBlank()) {
      return "/bank-api";
    }
    return basePath.startsWith("/") ? basePath : "/" + basePath;
  }

  private static class BankApiAuthInterceptor implements HandlerInterceptor {

    private final BankApiProperties properties;

    BankApiAuthInterceptor(BankApiProperties properties) {
      this.properties = properties;
    }

    @Override
    public boolean preHandle(
        HttpServletRequest request, HttpServletResponse response, Object handler) {
      String expectedToken = properties.getAuth().getBearerToken();
      String authorization = request.getHeader("Authorization");
      if (expectedToken == null
          || expectedToken.isBlank()
          || authorization == null
          || !secureEquals(authorization, "Bearer " + expectedToken)) {
        throw new BankUnauthorizedException("Invalid bank api credentials.");
      }

      String requiredEngineId = properties.getAuth().getRequiredSearchEngineId();
      if (requiredEngineId != null && !requiredEngineId.isBlank()) {
        String actualEngineId = request.getHeader("X-Search-Engine-Id");
        if (!requiredEngineId.equals(actualEngineId)) {
          throw new BankForbiddenException("Invalid search engine id.");
        }
      }
      return true;
    }

    private boolean secureEquals(String actual, String expected) {
      byte[] actualBytes = actual.getBytes(StandardCharsets.UTF_8);
      byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
      return MessageDigest.isEqual(actualBytes, expectedBytes);
    }
  }

  private static class BankApiRequestIdInterceptor implements HandlerInterceptor {

    private static final int MAX_REQUEST_ID_LENGTH = 128;
    private static final Pattern SAFE_REQUEST_ID = Pattern.compile("[A-Za-z0-9._:-]+");

    @Override
    public boolean preHandle(
        HttpServletRequest request, HttpServletResponse response, Object handler) {
      String requestId = request.getHeader("X-Request-Id");
      if (isSafeRequestId(requestId)) {
        response.setHeader("X-Request-Id", requestId);
      }
      return true;
    }

    private boolean isSafeRequestId(String requestId) {
      return requestId != null
          && !requestId.isBlank()
          && requestId.length() <= MAX_REQUEST_ID_LENGTH
          && SAFE_REQUEST_ID.matcher(requestId).matches();
    }
  }
}
