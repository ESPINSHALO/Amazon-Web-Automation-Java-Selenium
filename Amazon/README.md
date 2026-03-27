# Amazon Selenium Automation Framework

Selenium WebDriver framework for end-to-end automation on **https://www.amazon.in**.

## Tech stack

- **Language:** Java 11
- **Automation:** Selenium WebDriver
- **Test framework:** TestNG
- **Build:** Maven
- **Design pattern:** Page Object Model (POM)
- **Driver management:** WebDriverManager
- **Browser:** Chrome
- **Waits:** Explicit waits (WebDriverWait); minimal `Thread.sleep()` only where needed for visibility.

## Project structure

```
src/test/java
├── base
│   └── BaseTest.java          # Setup/teardown, shared wait
├── pages
│   ├── HomePage.java          # Search, cart navigation
│   ├── SearchResultsPage.java # Sort, click Nth result from grid
│   ├── ProductPage.java       # Add to cart
│   ├── CartPage.java          # Proceed to checkout, remove items
│   ├── SignInPage.java        # Invalid sign-in (negative test)
│   └── DealsPage.java         # Lightning Deals, Nth product
├── tests
│   └── AmazonFlowTest.java   # Single E2E test: amazonFullFlow()
└── utils
    └── DriverFactory.java     # ChromeDriver via WebDriverManager
```

---

## Test Case Sheet

| TC ID | Test Case Title | Steps | Expected Result | Actual Result | Status | Remarks |
|-------|-----------------|-------|-----------------|--------------|--------|---------|
| TC01 | Homepage Load & Readiness | Open amazon.in | Homepage loads, search bar visible | As expected | **PASS** | Smoke test |
| TC02 | Product Search | Search "mac m2 air" | Relevant results displayed | As expected | **PASS** | Functional |
| TC03 | Sort Results Low→High | Apply price low→high sort | Results sorted ascending | As expected | **PASS** | Sorting works |
| TC04 | Open Product | Click first product | Product page opens | As expected | **PASS** | Navigation works |
| TC05 | Add Quantity to Cart | Select qty=2 → Add to cart | Cart shows qty = 2 | As expected | **PASS** | Cart logic verified |
| TC06 | Proceed to Checkout | Click Proceed to Checkout | Redirect to sign-in | As expected | **PASS** | Checkout flow |
| TC07 | Invalid Login Validation | Enter invalid mobile | Error shown & login blocked | As expected | **PASS** | Negative test |
| TC08 | Navigate to Today's Deals | Open Today's Deals | Deals page loads | As expected | **PASS** | Navigation |
| TC09 | Lightning Deals Filter | Click Lightning deals | Deals displayed | As expected | **PASS** | If deals visible |
| TC10 | Open 2nd Deal Product | Select 2nd deal item | Deal page opens | As expected | **PASS** | Deal page loads |
| TC11 | Add Deal Product to Cart | Try Add to Cart | Add to cart not available | Failed to add | **FAIL** | Deal pages use dynamic controls & no standard Add to Cart |
| TC12 | Empty Cart | Open cart → remove items | Cart becomes empty | As expected | **PASS** | Cleanup verified |

**Summary:** 11 PASS, 1 FAIL (TC11 – known limitation: Lightning Deal pages use dynamic controls).

---

## Application flow (12 test cases)

The single E2E test `amazonFullFlow` executes all 12 steps in sequence:

1. **TC01** — Open https://www.amazon.in, maximize window, wait for search bar
2. **TC02** — Search "mac m2 air", submit
3. **TC03** — Sort by Price: Low to High
4. **TC04** — Click first product from main grid (skip sponsored), switch tab if opened
5. **TC05** — Add product to cart (quantity logic as implemented)
6. **TC06** — Open cart, click Proceed to Checkout
7. **TC07** — Enter invalid mobile (12345678901234567), submit; assert login fails
8. **TC08** — Navigate to Today's Deals (/deals)
9. **TC09** — Click Lightning Deals filter
10. **TC10** — Select 2nd deal product, open deal page
11. **TC11** — Try Add to Cart on deal page *(typically fails – no standard Add to Cart on deal pages)*
12. **TC12** — Open cart, remove all items, assert empty

---

## How to run

### Prerequisites

- **Java 11** or higher
- **Maven** (or use included wrapper `./mvnw`)
- **Chrome** browser installed

### Run the full flow test

```bash
./mvnw test -Dtest=AmazonFlowTest
```

With Maven installed:

```bash
mvn test -Dtest=AmazonFlowTest
```

### Run the single test method

```bash
./mvnw test -Dtest=AmazonFlowTest#amazonFullFlow
```

## Reports

- **Console:** Assertions and stack traces
- **TestNG reports:** `target/surefire-reports/` (e.g. `emailable-report.html`, `index.html`)

## Notes

- **Tab handling:** When a product opens in a new tab, the framework switches to it automatically.
- **Explicit waits:** All waits use `WebDriverWait`; `Thread.sleep()` is used only after removing cart items for visual feedback.
- **TC11 (Add Deal to Cart):** Lightning Deal pages use dynamic controls; standard Add to Cart often not available. The test continues without failing when Add to Cart is missing.
- **Chrome path:** If Chrome is not in the default location, set environment variable `CHROME_BIN` to the Chrome executable path.
