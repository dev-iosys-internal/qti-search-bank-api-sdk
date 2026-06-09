# QTI Search Bank API SDK

문제은행 서비스가 검색엔진 표준 `/bank-api/*` API를 최소 구현으로 제공하기 위한 Java / Spring Boot SDK다.

## Modules

```text
bank-api-contract
bank-api-core
bank-api-spring-boot-autoconfigure
bank-api-spring-boot-starter
bank-api-testkit
samples/spring-bank-adapter-sample
```

## Problem Bank Usage

문제은행 서비스는 starter와 testkit을 추가한다.

```gradle
implementation "com.iosys.qtisearch:qti-search-bank-api-spring-boot-starter:0.1.0-SNAPSHOT"
testImplementation "com.iosys.qtisearch:qti-search-bank-api-testkit:0.1.0-SNAPSHOT"
```

Provider bean을 구현하면 SDK가 `/bank-api/*` controller를 자동 등록한다.

```yaml
qti-search:
  bank-api:
    auth:
      enabled: true
      bearer-token: ${QTI_SEARCH_BANK_API_TOKEN}
      required-search-engine-id: qti-search-engine
```

```java
@Component
class TeamsBankItemProvider implements BankItemProvider {
    @Override
    public PageResult<BankItemSummary> listItems(BankItemQuery query) {
        // Problem-bank DB query and mapping.
    }

    @Override
    public Optional<BankItem> getItem(String itemId) {
        // Problem-bank detail query and mapping.
    }
}
```

## Exposed Endpoints

```text
GET /bank-api/items
GET /bank-api/items/changes
GET /bank-api/items/deleted
GET /bank-api/items/{item_id}

GET /bank-api/papers
GET /bank-api/papers/changes
GET /bank-api/papers/deleted
GET /bank-api/papers/{paper_id}
```

## Safety Rules

- SDK never accesses the problem-bank database directly.
- SDK does not log full QTI XML.
- SDK rejects embedding vectors and large raw payload fields by default.
- SDK bearer-token auth is enabled by default for `/bank-api/**`.
- Problem-bank services should prefer `qti_input.type=extracted`.

## Verification

From the repository root, use the existing search-api Gradle wrapper:

```powershell
apps\search-api\gradlew.bat -p packages\bank-api-sdk test
```
