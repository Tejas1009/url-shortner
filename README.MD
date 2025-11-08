# 🔗 URL Shortener Service (Java 17 + Spring Boot 3)

A clean, production-ready **URL Shortener REST API** built using **Spring Boot 3**, **Java 17**, and **in-memory / JPA persistence**.  
This project implements multiple **short code generation strategies** — **Base32**, **Base64**, and **Snowflake** — with a pluggable architecture.

---

## 🚀 Features

- RESTful API (no UI)
- Multiple short-code strategies:
    - ✅ **Base32** – sequential ID → Base32 encoding
    - ✅ **Base64** – sequential ID → Base64 (URL-safe) encoding
    - ✅ **Snowflake** – distributed 64-bit unique ID generation
- In-memory H2 database (can switch to Postgres or MySQL)
- Optional custom aliases (`/myAlias`)
- Optional expiry (in days)
- Idempotent: repeated requests with same URL return the same short code
- Modular: strategies easily swappable via configuration
- Ready for caching, async analytics, and distributed scaling

---


Each implementation plugs in a different **ID generation strategy**:
- **Base32/Base64** → uses DB auto-increment ID
- **Snowflake** → uses distributed generator (no DB dependency for ID)

---

## ⚙️ Tech Stack

| Component | Technology |
|------------|-------------|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| Build tool | Maven |
| Database | H2 (dev) / PostgreSQL (prod) |
| Persistence | Spring Data JPA |
| Encoding | Base32, Base64, Snowflake |
| Tests | JUnit 5 |

---

## 🛠️ Setup and Run

### 1️⃣ Clone & build

```bash
git clone https://github.com/yourusername/url-shortener.git
cd url-shortener
mvn clean install
```
## Run the application
```bash
mvn spring-boot:run
```
## Check H2 console (for dev)
```bash
Visit http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:urlshortenerdb
```
## Configuration
application.properties
```bash
# Base app URL used in responses
app.base-url=http://localhost:8080

# Snowflake ID configuration
app.snowflake.epoch-ms=1609459200000   # default: Jan 1, 2021 UTC
app.snowflake.machine-id=1             # unique per instance (0–1023)

# H2 Database (for development)
spring.datasource.url=jdbc:h2:mem:urlshortenerdb
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```
### ID Generation Strategies
🟩 Base32
* Encodes sequential DB ID into Base32 string (A–Z, 2–7)
* Case-insensitive
* Deterministic, collision-free
* Optionally padded/truncated to fixed length (e.g., 7 chars)

🟦 Base64
* Encodes sequential DB ID into Base64 URL-safe string
* Case-sensitive, compact
* Supports up to 2⁶⁴ unique IDs if encoding raw 8-byte longs

🟧 Snowflake
* Distributed unique ID generation using:
* 41 bits for timestamp
* 10 bits for machine ID (0–1023)
* 12 bits for sequence (0–4095 per ms)
* No DB sequence bottleneck
* Time-sortable, globally unique, thread-safe
* Encoded to Base32 for readability

### Bit Layout (Snowflake IDs)

| Bits | Field      | Description                     |
| ---- | ---------- | ------------------------------- |
| 1    | Sign       | Always 0                        |
| 41   | Timestamp  | ms since custom epoch           |
| 10   | Machine ID | Unique node ID                  |
| 12   | Sequence   | Counter within same millisecond |

### Generated ID formula:
```bash
((timestamp - epoch) << (MACHINE_ID_BITS + SEQUENCE_BITS))
| (machineId << SEQUENCE_BITS)
| sequence
```
Author
Tejas Ratnapagol
