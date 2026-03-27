# How to Run the Tests

## Prerequisites

- **Java 11** or higher
- **Maven 3.6+** (or use the included wrapper `./mvnw`)
- **Chrome** browser installed

---

## Commands

### Run the E2E flow (all 12 test cases)

```bash
./mvnw test -Dtest=AmazonFlowTest
```

Or with Maven installed:

```bash
mvn test -Dtest=AmazonFlowTest
```

### Run the specific test method

```bash
./mvnw test -Dtest=AmazonFlowTest#amazonFullFlow
```

---

## Expected outcome

- **11 test cases** should **pass** (TC01–TC10, TC12)
- **1 test case** may **fail** (TC11 – Add Deal Product to Cart: Lightning Deal pages use dynamic controls, no standard Add to Cart)

---

## Viewing results

- **Console:** Pass/fail summary and stack traces for failures
- **TestNG reports:** `target/surefire-reports/`
  - `emailable-report.html` – summary for email
  - `index.html` – full report

---

## Troubleshooting

- **Chrome not found:** Install Chrome or set `CHROME_BIN` to the Chrome executable path
- **Element not found:** Amazon's UI can change; locators may need updating in the page classes
- **Timeout:** Increase timeouts in `BaseTest` if your network is slow
- **TC11 fails:** Expected – Lightning Deal pages often lack standard Add to Cart; test continues
