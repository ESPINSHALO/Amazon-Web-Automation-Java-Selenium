# Run Instructions – Amazon E2E Flow Test

## What it runs

The **AmazonFlowTest** runs a single end-to-end flow (12 test cases) on https://www.amazon.in:

| TC ID | Test Case Title | Status |
|-------|-----------------|--------|
| TC01 | Homepage Load & Readiness | PASS |
| TC02 | Product Search ("mac m2 air") | PASS |
| TC03 | Sort Results Low→High | PASS |
| TC04 | Open Product (first product) | PASS |
| TC05 | Add Quantity to Cart (qty=2) | PASS |
| TC06 | Proceed to Checkout | PASS |
| TC07 | Invalid Login Validation | PASS |
| TC08 | Navigate to Today's Deals | PASS |
| TC09 | Lightning Deals Filter | PASS |
| TC10 | Open 2nd Deal Product | PASS |
| TC11 | Add Deal Product to Cart | **FAIL** (Deal pages use dynamic controls; no standard Add to Cart) |
| TC12 | Empty Cart | PASS |

**Result:** 11 PASS, 1 FAIL (TC11 – known limitation).

---

## Prerequisites

- **Java 11+**
- **Chrome** browser installed
- **Maven** (or use `./mvnw`)

---

## How to run

### Run only the E2E flow test

```bash
./mvnw test -Dtest=AmazonFlowTest
```

With Maven installed:

```bash
mvn test -Dtest=AmazonFlowTest
```

### Run the specific test method

```bash
./mvnw test -Dtest=AmazonFlowTest#amazonFullFlow
```

---

## Reports

- **Console:** Step-by-step assertions and any failure stack trace
- **TestNG reports:** `target/surefire-reports/`
  - `emailable-report.html`, `index.html`

---

## Notes

- **Explicit waits:** All waits use `WebDriverWait`; minimal `Thread.sleep()` only for visibility.
- **Tab handling:** Steps 4 and 10 switch to the new product tab when one opens.
- **TC11:** Lightning Deal product pages use dynamic controls; standard Add to Cart is often not available. The test continues without failing.
