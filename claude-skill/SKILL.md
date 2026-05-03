# Java 21 Migration Skill

## Purpose
Migrate Java 8/11 Spring Boot services to Java 21 + Spring Boot 3.x.
This is the skill used in production at Cognizant — reduced migration effort by **70%**.

## Trigger
Use this skill when asked to: "migrate to Java 21", "upgrade Java version",
"modernise this service", "apply Java 21 features".

## Step-by-step migration checklist

### Phase 1 — pom.xml / build file
- [ ] Set `<java.version>21</java.version>`
- [ ] Upgrade Spring Boot parent to `3.3.x`
- [ ] Remove explicit Lombok version (Boot manages it)
- [ ] Add `spring-boot-starter-actuator` if missing
- [ ] Remove deprecated `javax.*` dependencies — use `jakarta.*`

### Phase 2 — Replace POJOs with Records
Identify all classes that are:
- Pure data containers (DTOs, events, value objects)
- Have only getters (no setters after construction)
- Used for transfer, not persistence

**Transformation:**
```java
// BEFORE (Java 8)
public class CreateOrderRequest {
    private final String customerId;
    private final String productId;
    // ... constructor, getters, equals, hashCode, toString
}

// AFTER (Java 21)
public record CreateOrderRequest(String customerId, String productId) {}
```

**Do NOT convert to Records:**
- JPA `@Entity` classes (Hibernate requires mutable POJOs)
- Classes with complex mutable state
- Classes that extend other classes

### Phase 3 — Replace instanceof chains with Pattern Matching
```java
// BEFORE
if (event instanceof OrderCreatedEvent) {
    OrderCreatedEvent e = (OrderCreatedEvent) event;
    process(e.getOrderId());
}

// AFTER
if (event instanceof OrderCreatedEvent e) {
    process(e.orderId());
}
```

### Phase 4 — Sealed classes for type hierarchies
Look for abstract classes or interfaces with a fixed set of known subtypes
(e.g., event types, result types, command types):
```java
// AFTER
sealed interface DomainEvent permits OrderCreated, OrderCancelled, OrderShipped {}
record OrderCreated(UUID orderId, String customerId) implements DomainEvent {}
record OrderCancelled(UUID orderId, String reason) implements DomainEvent {}
```

### Phase 5 — Switch expressions
```java
// BEFORE
String label;
switch (status) {
    case "PENDING": label = "Waiting"; break;
    case "DONE":    label = "Complete"; break;
    default:        label = "Unknown";
}

// AFTER
String label = switch (status) {
    case "PENDING" -> "Waiting";
    case "DONE"    -> "Complete";
    default        -> "Unknown";
};
```

### Phase 6 — Text Blocks (for SQL, JSON, HTML in code)
```java
// BEFORE
String sql = "SELECT o.id, o.customer_id, o.status " +
             "FROM orders o " +
             "WHERE o.customer_id = :customerId " +
             "AND o.status = 'PENDING'";

// AFTER
String sql = """
        SELECT o.id, o.customer_id, o.status
        FROM orders o
        WHERE o.customer_id = :customerId
        AND o.status = 'PENDING'
        """;
```

### Phase 7 — Enable Virtual Threads (Spring Boot 3.2+)
Add to `application.yml`:
```yaml
spring:
  threads:
    virtual:
      enabled: true
```

### Phase 8 — javax → jakarta package migration
```bash
# Find all javax imports
grep -r "import javax\." src/main/java

# Common replacements:
# javax.persistence.*  → jakarta.persistence.*
# javax.validation.*   → jakarta.validation.*
# javax.servlet.*      → jakarta.servlet.*
# javax.transaction.*  → jakarta.transaction.*
```

## Validation checklist (post-migration)
- [ ] All tests pass: `./mvnw test`
- [ ] No `javax.*` imports remaining
- [ ] Application starts cleanly: `./mvnw spring-boot:run`
- [ ] Actuator health endpoint responds: `curl localhost:8080/actuator/health`
- [ ] All API endpoints return correct responses

## What NOT to migrate automatically
- JPA `@Entity` classes — keep as mutable POJOs
- Spring `@Configuration` classes with complex wiring
- Classes using reflection heavily
- Anything with `@JsonDeserialize` custom deserializers (test carefully)
