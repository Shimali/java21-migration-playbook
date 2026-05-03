# java21-migration-playbook

> Step-by-step guide + working code for migrating Java 8/11 Spring Boot services to Java 21.  
> Includes the Claude Code migration skill used in production — reduced effort by **70%**.

## What's inside

```
.
├── before/          # Java 8/11 style code — verbose, legacy patterns
├── after/           # Java 21 equivalent — clean, modern, concise
├── claude-skill/    # SKILL.md used with Claude Code for AI-assisted migration
└── docs/            # Migration checklist and decision guide
```

## Java 21 Features Covered

### 1. Records — Replace boilerplate POJOs
| Before | After |
|--------|-------|
| 55-line POJO with getters, setters, equals, hashCode, toString | 5-line `record` — identical behaviour |

```java
// BEFORE
public class CustomerOrder {
    private String orderId;
    public String getOrderId() { return orderId; }
    // ... 50 more lines
}

// AFTER
public record CustomerOrder(String orderId, String customerId,
                             String productId, BigDecimal amount, String status) {}
```

### 2. Sealed Classes + Pattern Matching
```java
// BEFORE — verbose instanceof + unsafe cast
if (shape instanceof Circle) {
    Circle c = (Circle) shape;
    return Math.PI * c.getRadius() * c.getRadius();
}

// AFTER — compiler-verified exhaustive switch
return switch (shape) {
    case Circle c    -> Math.PI * c.radius() * c.radius();
    case Rectangle r -> r.width() * r.height();
    case Triangle t  -> 0.5 * t.base() * t.height();
};
```

### 3. Virtual Threads (Project Loom)
```yaml
# application.yml — one line enables virtual threads across the whole app
spring:
  threads:
    virtual:
      enabled: true
```

**Impact for I/O-bound microservices:**
- Platform threads: ~200-500 max → blocking → throughput ceiling
- Virtual threads: millions → non-blocking → linear scaling

### 4. Text Blocks
```java
// Clean multi-line SQL, JSON, HTML — no more string concatenation
String query = """
        SELECT o.id, o.status
        FROM orders o
        WHERE o.customer_id = :id
        """;
```

### 5. Switch Expressions
```java
// BEFORE: imperative switch + break + separate variable
// AFTER: expression switch — returns a value, compiler enforces exhaustiveness
String label = switch (status) {
    case PENDING  -> "Awaiting confirmation";
    case SHIPPED  -> "On its way";
    case DELIVERED -> "Delivered";
};
```

## The Claude Code Migration Skill

The `claude-skill/SKILL.md` file is a structured prompt skill used with [Claude Code](https://claude.ai/code).
When loaded, it guides the AI to:

1. Identify migration candidates automatically
2. Convert POJOs → Records (skipping JPA entities)
3. Replace instanceof chains with pattern matching
4. Apply text blocks to SQL/JSON strings
5. Enable virtual threads
6. Migrate `javax.*` → `jakarta.*`
7. Run validation after each change

**In production at Cognizant, this reduced Java 21 migration effort by 70%** compared to manual migration.

## Running the examples

```bash
# Build the before/after examples
cd before && ./mvnw compile
cd ../after && ./mvnw compile

# Run the shape calculator comparison
cd after && ./mvnw exec:java -Dexec.mainClass="com.shimali.modern.service.ShapeCalculator"
```

## Migration decision guide

| Class type | Migrate to Record? |
|-----------|-------------------|
| DTO / Request / Response | ✅ Yes |
| Domain event | ✅ Yes |
| Value object | ✅ Yes |
| JPA `@Entity` | ❌ No — Hibernate needs mutability |
| Spring `@Component` | ❌ No |
| Classes with setters used after construction | ❌ No |
