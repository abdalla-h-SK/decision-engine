# 🧠 Decision Engine — Spring Boot + AST

A lightweight, rule-based decision engine built with **Spring Boot 3** and an **Abstract Syntax Tree (AST)** evaluation model. You define rules as tree structures, send facts via REST APIs, and get instant decisions.

---

## 📐 How It Works

Rules are stored as AST (Abstract Syntax Tree) JSON. When you send facts to the `/evaluate` endpoint, the engine walks the tree recursively and evaluates each node against your data — returning the first matching rule's outcome.

```
          AND
         /   \
      EQUALS  GREATER_THAN
      /  \       /     \
  FIELD VALUE FIELD   VALUE
"country" "EG" "age"  "18"
```

Facts: `{ "country": "EG", "age": "25" }` → ✅ **APPROVE**

---

## 🏗️ Project Structure

```
decision-engine/
├── pom.xml
└── src/main/java/com/decision/engine/
    ├── DecisionEngineApplication.java
    ├── model/
    │   ├── Rule.java                  ← JPA entity persisted in H2
    │   ├── Dtos.java                  ← Request / Response objects
    │   └── ast/
    │       ├── AstNode.java           ← Tree node (type + field/value + children)
    │       └── NodeType.java          ← AND, OR, NOT, EQUALS, GT, LT, IN, ...
    ├── service/
    │   ├── AstEvaluator.java          ← 🌳 Recursive AST walker (core engine)
    │   └── RuleService.java           ← Business logic: CRUD + evaluation
    ├── controller/
    │   └── RuleController.java        ← REST endpoints
    ├── repository/
    │   └── RuleRepository.java        ← Spring Data JPA
    └── exception/
        ├── RuleNotFoundException.java
        └── GlobalExceptionHandler.java
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Run

```bash
mvn spring-boot:run
```

The server starts at **`http://localhost:8080`**.

You can also browse the in-memory database at **`http://localhost:8080/h2-console`**  
_(JDBC URL: `jdbc:h2:mem:decisiondb`, username: `sa`, no password)_

---

## 🌳 AST Node Types

### Logical Operators

| Type | Description | Min Children |
|------|-------------|--------------|
| `AND` | All children must be true | 2 |
| `OR`  | At least one child must be true | 2 |
| `NOT` | Inverts the child result | 1 |

### Comparison Operators

| Type | Description |
|------|-------------|
| `EQUALS` | Case-insensitive equality |
| `NOT_EQUALS` | Case-insensitive inequality |
| `GREATER_THAN` | Numeric `>` |
| `LESS_THAN` | Numeric `<` |
| `GREATER_THAN_OR_EQUAL` | Numeric `>=` |
| `LESS_THAN_OR_EQUAL` | Numeric `<=` |
| `CONTAINS` | String contains (case-insensitive) |
| `IN` | Field value is in a comma-separated list |

### Leaf Nodes

| Type | Description |
|------|-------------|
| `FIELD` | Reads a value from the submitted facts by key |
| `VALUE` | A literal constant value |

---

## 📡 REST API Reference

Base URL: `http://localhost:8080/api`

### Rules

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/rules` | Create a new rule |
| `GET` | `/rules` | List all rules |
| `GET` | `/rules/{id}` | Get a rule by ID |
| `PUT` | `/rules/{id}` | Update a rule |
| `DELETE` | `/rules/{id}` | Delete a rule |
| `PATCH` | `/rules/{id}/toggle` | Enable or disable a rule |

### Evaluation

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/evaluate` | Evaluate facts against all active rules |

---

## 🧪 Postman Examples

### 1. Create a Rule

**`POST /api/rules`**

```json
{
  "name": "Adult Egyptian User",
  "description": "User must be from EG and aged 18 or above",
  "outcome": "APPROVE",
  "priority": 10,
  "condition": {
    "type": "AND",
    "children": [
      {
        "type": "EQUALS",
        "children": [
          { "type": "FIELD", "field": "country" },
          { "type": "VALUE", "value": "EG" }
        ]
      },
      {
        "type": "GREATER_THAN_OR_EQUAL",
        "children": [
          { "type": "FIELD", "field": "age" },
          { "type": "VALUE", "value": "18" }
        ]
      }
    ]
  }
}
```

**Response `201 Created`:**

```json
{
  "id": 1,
  "name": "Adult Egyptian User",
  "description": "User must be from EG and aged 18 or above",
  "condition": { ... },
  "outcome": "APPROVE",
  "priority": 10,
  "active": true,
  "createdAt": "2025-01-01T10:00:00"
}
```

---

### 2. Create a Rule with OR and IN

**`POST /api/rules`**

```json
{
  "name": "VIP or Premium User",
  "description": "User type must be VIP or PREMIUM",
  "outcome": "GRANT_ACCESS",
  "priority": 5,
  "condition": {
    "type": "IN",
    "children": [
      { "type": "FIELD", "field": "userType" },
      { "type": "VALUE", "value": "VIP,PREMIUM,ADMIN" }
    ]
  }
}
```

---

### 3. Create a Rule with NOT

**`POST /api/rules`**

```json
{
  "name": "Non-Banned User",
  "description": "Block users from banned country",
  "outcome": "REJECT",
  "priority": 20,
  "condition": {
    "type": "NOT",
    "children": [
      {
        "type": "EQUALS",
        "children": [
          { "type": "FIELD", "field": "country" },
          { "type": "VALUE", "value": "XX" }
        ]
      }
    ]
  }
}
```

---

### 4. Evaluate Facts → Get a Decision

**`POST /api/evaluate`**

```json
{
  "facts": {
    "country": "EG",
    "age": "25",
    "userType": "PREMIUM"
  }
}
```

**Response `200 OK`:**

```json
{
  "matched": true,
  "outcome": "APPROVE",
  "matchedRuleName": "Adult Egyptian User",
  "matchedRuleId": 1,
  "details": [
    { "ruleId": 1, "ruleName": "Adult Egyptian User", "matched": true, "outcome": "APPROVE" },
    { "ruleId": 2, "ruleName": "VIP or Premium User", "matched": true, "outcome": "GRANT_ACCESS" }
  ]
}
```

> The **first matched rule** (by highest priority) wins. The `details` array shows evaluation results for every active rule.

---

### 5. Toggle a Rule On/Off

**`PATCH /api/rules/1/toggle`**

No body needed. Returns the updated rule with the flipped `active` flag.

---

### 6. Update a Rule

**`PUT /api/rules/1`**

Send the same body format as the create request with updated values.

---

### 7. Error Response Example

```json
{
  "timestamp": "2025-01-01T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Rule not found with id: 99"
}
```

---

## ⚙️ Configuration

Located in `src/main/resources/application.properties`:

| Property | Value | Description |
|----------|-------|-------------|
| `server.port` | `8080` | Server port |
| `spring.datasource.url` | `jdbc:h2:mem:decisiondb` | In-memory H2 DB |
| `spring.h2.console.enabled` | `true` | H2 browser console |
| `spring.jpa.show-sql` | `true` | Logs SQL queries |

---

## 🔑 Key Design Decisions

- **AST stored as JSON text** — rules are serialized to a `TEXT` column in H2, deserialized on each evaluation. No custom DB types needed.
- **Priority-based matching** — active rules are loaded ordered by `priority DESC`. The first match wins.
- **All facts are strings** — numeric comparisons parse values at evaluation time. Keep all fact values as strings in your JSON.
- **Evaluation details** — the response always includes a `details` array showing which rules matched and which didn't, great for debugging.

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | H2 (in-memory) |
| ORM | Spring Data JPA / Hibernate |
| JSON | Jackson |
| Build | Maven |

---

## 📌 Tips

- Use **higher `priority` values** for rules that should take precedence.
- Disabled rules (via toggle) are **completely skipped** during evaluation.
- Nest `AND` / `OR` / `NOT` nodes as deep as you need for complex logic.
- The `IN` operator accepts a **comma-separated list** in the `VALUE` node: `"EG,US,UK"`.
- All string comparisons are **case-insensitive**.
