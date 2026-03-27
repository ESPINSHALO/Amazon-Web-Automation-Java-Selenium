# Amazon Automation Framework – Test Cases

This document describes the **12 test cases** executed in the Amazon.in automation project (Java + Selenium + TestNG). The framework runs a single E2E flow that covers all 12 steps.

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

---

## Overview

| Metric | Value |
|--------|--------|
| **Total test cases** | 12 |
| **Passing** | 11 |
| **Failing (known)** | 1 (TC11) |
| **Test method** | `amazonFullFlow` |
| **Test class** | `AmazonFlowTest` |
| **Target application** | https://www.amazon.in/ |
| **Browser** | Chrome |

---

## Test Case Details

### TC01 — Homepage Load & Readiness
- **Steps:** Open amazon.in
- **Expected:** Homepage loads, search bar visible
- **Status:** PASS (Smoke test)

### TC02 — Product Search
- **Steps:** Search "mac m2 air"
- **Expected:** Relevant results displayed
- **Status:** PASS (Functional)

### TC03 — Sort Results Low→High
- **Steps:** Apply price low→high sort
- **Expected:** Results sorted ascending
- **Status:** PASS (Sorting works)

### TC04 — Open Product
- **Steps:** Click first product
- **Expected:** Product page opens
- **Status:** PASS (Navigation works)

### TC05 — Add Quantity to Cart
- **Steps:** Select qty=2 → Add to cart
- **Expected:** Cart shows qty = 2
- **Status:** PASS (Cart logic verified)

### TC06 — Proceed to Checkout
- **Steps:** Click Proceed to Checkout
- **Expected:** Redirect to sign-in
- **Status:** PASS (Checkout flow)

### TC07 — Invalid Login Validation
- **Steps:** Enter invalid mobile
- **Expected:** Error shown & login blocked
- **Status:** PASS (Negative test)

### TC08 — Navigate to Today's Deals
- **Steps:** Open Today's Deals
- **Expected:** Deals page loads
- **Status:** PASS (Navigation)

### TC09 — Lightning Deals Filter
- **Steps:** Click Lightning deals
- **Expected:** Deals displayed
- **Status:** PASS (If deals visible)

### TC10 — Open 2nd Deal Product
- **Steps:** Select 2nd deal item
- **Expected:** Deal page opens
- **Status:** PASS (Deal page loads)

### TC11 — Add Deal Product to Cart
- **Steps:** Try Add to Cart
- **Expected:** Add to cart not available
- **Actual:** Failed to add
- **Status:** FAIL — Deal pages use dynamic controls & no standard Add to Cart

### TC12 — Empty Cart
- **Steps:** Open cart → remove items
- **Expected:** Cart becomes empty
- **Status:** PASS (Cleanup verified)

---

## Running the Tests

```bash
# Run the single E2E test (all 12 steps)
./mvnw test -Dtest=AmazonFlowTest

# Run the specific test method
./mvnw test -Dtest=AmazonFlowTest#amazonFullFlow
```

**Reports:** `target/surefire-reports/` (e.g. `emailable-report.html`, `index.html`).
