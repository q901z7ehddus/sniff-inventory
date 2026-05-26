# CLAUDE.md — Sniff Inventory

## Project overview

Spring Boot web application for managing café snack inventory at "스니프 카페" (Sniff Café). Staff can view current stock levels and increment/decrement quantities one unit at a time via a browser UI.

- **Language**: Java 17
- **Framework**: Spring Boot 4.0.4
- **Build tool**: Gradle (use `./gradlew`, never `gradle` directly)
- **Database**: MySQL in production, H2 in-memory for tests
- **Template engine**: Thymeleaf
- **Annotations**: Lombok (`@Builder`, `@Getter`, `@NoArgsConstructor`, `@RequiredArgsConstructor`)

---

## Repository structure

```
src/
├── main/
│   ├── java/com/sniff/inventory/
│   │   ├── InventoryApplication.java       # Entry point (@SpringBootApplication)
│   │   ├── controller/
│   │   │   └── ProductController.java      # HTTP handlers + @PostConstruct seed data
│   │   ├── domain/
│   │   │   └── Product.java               # JPA entity with stock mutation logic
│   │   ├── repository/
│   │   │   └── ProductRepository.java      # Spring Data JPA (extends JpaRepository)
│   │   └── service/
│   │       └── ProductService.java         # @Transactional business logic
│   └── resources/
│       ├── application.properties          # DB config (MySQL RDS)
│       └── templates/
│           └── inventory.html              # Thymeleaf view
└── test/
    └── java/com/sniff/inventory/
        ├── InventoryApplicationTests.java          # Context load smoke test
        ├── repository/ProductRepositoryTest.java   # Integration test
        └── service/ProductServiceTest.java         # Integration test
```

---

## Architecture

The project follows a strict 3-layer architecture. Requests must flow in one direction only:

```
Controller → Service → Repository → Entity
```

- **Controller** (`ProductController`): handles HTTP, redirects after mutations, catches `IllegalArgumentException` to surface stock-underflow errors as flash attributes in the UI. Also seeds initial data via `@PostConstruct` when the table is empty.
- **Service** (`ProductService`): owns all `@Transactional` boundaries. Every stock mutation goes through here — never call the repository or entity mutation methods directly from the controller.
- **Repository** (`ProductRepository`): thin Spring Data JPA interface; add query methods here as needed, no custom SQL unless unavoidable.
- **Entity** (`Product`): domain logic lives here. `addStock(int)` and `removeStock(int)` are the only ways to change `currentQuantity`. Never add public setters.

---

## Key domain rules

- `currentQuantity` can never go below 0. `Product.removeStock` throws `IllegalArgumentException` with a Korean message when the result would be negative.
- Low-stock threshold is **< 5 units** — the Thymeleaf template highlights those rows in red.
- All `Product` construction must use the `@Builder` pattern (`Product.builder()...build()`).

### Known bug in `Product.removeStock`

The current implementation mutates `currentQuantity` via `-=` before the guard check, so if stock goes negative the exception message shows the already-corrupted value. When fixing or extending this method, use a pre-check instead:

```java
// correct approach
public void removeStock(int quantity) {
    if (this.currentQuantity < quantity) {
        throw new IllegalArgumentException("재고 수량은 0보다 작을 수 없습니다.");
    }
    this.currentQuantity -= quantity;
}
```

---

## Common development commands

```bash
# Build
./gradlew build

# Run tests (connects to MySQL — requires DB to be reachable, or configure H2 override)
./gradlew test

# Run the application
./gradlew bootRun

# Clean build outputs
./gradlew clean
```

---

## Database configuration

Production DB credentials are stored in plaintext in `src/main/resources/application.properties`. **Do not commit real credentials to version control.** When working locally, override using environment variables or a local `application-local.properties` profile:

```properties
# application-local.properties (gitignored)
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
```

Test classes annotated with `@SpringBootTest` connect to the same MySQL RDS instance by default — this means tests are **not isolated** and mutate production-adjacent data. Treat test data carefully.

---

## Testing conventions

- All tests are integration tests using `@SpringBootTest` (no mocking).
- Test method names may be written in Korean (e.g., `재고_부족시_에러발생_테스트`); this is intentional and should be preserved.
- Use AssertJ (`assertThat`) for assertions, not JUnit's built-in `assertEquals`.
- `System.out.println` in tests is acceptable for quick debug output but should not be the primary means of verifying behaviour.

---

## UI / Thymeleaf conventions

- The single view is `src/main/resources/templates/inventory.html`.
- Flash attributes (e.g., `errorMessage`) are surfaced to the user via `window.alert` in an inline `<script>` block — keep this pattern for error feedback.
- Low-stock rows get the CSS class `low-stock` via `th:classappend`; the threshold condition (`< 5`) lives in the template. If the threshold ever becomes configurable, move it to a constant in the domain layer and pass it through the model.

---

## Adding new features — checklist

1. New entity fields: add to `Product`, never bypass the builder.
2. New business rules: add methods to `Product` (domain logic) and orchestrate them in `ProductService` (transaction boundary).
3. New endpoints: add to `ProductController`; POST endpoints must redirect after success (`return "redirect:/"`) to prevent form re-submission.
4. New views: add Thymeleaf templates under `src/main/resources/templates/`.
5. Write an integration test in the appropriate package under `src/test/`.
