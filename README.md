# API Automation Framework

Automated API tests for the **Bookstore API** (`/api/v1/Books` and `/api/v1/Authors`), built with:

- Java 17
- RestAssured
- TestNG
- Lombok
- Allure Reports
- Extent Reports
- Maven
- Docker

---

## Project Structure

```
src
 └── test
     └── java
         └── app
             ├── base      # Base test setup
             ├── clients   # API clients (BooksClient, AuthorsClient)
             ├── core      # ApiClient with common RestAssured spec
             ├── models    # Lombok models (Book, Author)
             └── tests     # Test classes (BooksTest, AuthorsTest)
```

---

## Prerequisites

- Java 17+
- Maven 3.9+
- (Optional) Docker if you want containerized test runs
- (Optional) Allure CLI for reports → [Install Guide](https://allurereport.org/docs/)

---

## How to Run Tests Locally

Run all tests:

```bash
mvn clean test
```

Run a specific suite (`testng.xml`):

```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

Run a single test class:

```bash
mvn -Dtest=app.tests.BooksTest test
```

---

## Allure Reports

After tests run, results are stored in `target/allure-results`.

Generate report:

```bash
allure serve target/allure-results
```

---

## Run with Docker

### 1. Build the image

```bash
docker build -t api-tests .
```

### 2. Run tests

Run with default config:

```bash
docker run --rm   -e BASE_URL="https://fakerestapi.azurewebsites.net"   -e LOG_HTTP=true   api-tests
```

Mount results to host for reports:

```bash
docker run --rm   -e BASE_URL="https://fakerestapi.azurewebsites.net"   -e LOG_HTTP=true   -v "$(pwd)/target/allure-results:/app/target/allure-results"   api-tests
```

---

## Configuration

Environment variables (set in `Config.java` or overridden at runtime):

- `BASE_URL` → API base URL (default: `https://fakerestapi.azurewebsites.net`)
- `API_TOKEN` → Optional API bearer token
- `LOG_HTTP` → `true/false` (log HTTP requests/responses)

---

## Test Coverage

- **Books API**
    - GET `/Books` (list)
    - GET `/Books/{id}`
    - POST `/Books`
    - PUT `/Books/{id}`
    - DELETE `/Books/{id}`
    - Edge cases: invalid IDs, non-existent IDs

- **Authors API**
    - GET `/Authors` (list)
    - GET `/Authors/{id}`
    - POST `/Authors`
    - PUT `/Authors/{id}`
    - DELETE `/Authors/{id}`
    - Edge cases: invalid IDs, non-existent IDs

---

## CI/CD

- Runs in **GitHub Actions**
- Stores **Allure results** as build artifact
- Dockerized for consistency across environments

---

## Notes

- Uses **Lombok** (`@Data`, `@Builder`) for clean model classes
- Uses **RequestSpecification** in `ApiClient` for consistent setup
- All tests include **positive, negative, and edge cases**
- Easily extendable for new endpoints  
