# Complete Test Flow – Amazon India Automation

This document describes **what happens from beginning to end** when you run the Amazon E2E flow: 12 test cases executed in a single `amazonFullFlow` test.

---

## Test Case Sheet

| TC ID | Test Case Title | Steps | Expected Result | Actual Result | Status | Remarks |
|-------|-----------------|-------|-----------------|--------------|--------|---------|
| TC01 | Homepage Load & Readiness | Open amazon.in | Homepage loads, search bar visible | As expected | PASS | Smoke test |
| TC02 | Product Search | Search "mac m2 air" | Relevant results displayed | As expected | PASS | Functional |
| TC03 | Sort Results Low→High | Apply price low→high sort | Results sorted ascending | As expected | PASS | Sorting works |
| TC04 | Open Product | Click first product | Product page opens | As expected | PASS | Navigation works |
| TC05 | Add Quantity to Cart | Select qty=2 → Add to cart | Cart shows qty = 2 | As expected | PASS | Cart logic verified |
| TC06 | Proceed to Checkout | Click Proceed to Checkout | Redirect to sign-in | As expected | PASS | Checkout flow |
| TC07 | Invalid Login Validation | Enter invalid mobile | Error shown & login blocked | As expected | PASS | Negative test |
| TC08 | Navigate to Today's Deals | Open Today's Deals | Deals page loads | As expected | PASS | Navigation |
| TC09 | Lightning Deals Filter | Click Lightning deals | Deals displayed | As expected | PASS | If deals visible |
| TC10 | Open 2nd Deal Product | Select 2nd deal item | Deal page opens | As expected | PASS | Deal page loads |
| TC11 | Add Deal Product to Cart | Try Add to Cart | Add to cart not available | Failed to add | FAIL | Deal pages use dynamic controls & no standard Add to Cart |
| TC12 | Empty Cart | Open cart → remove items | Cart becomes empty | As expected | PASS | Cleanup verified |

---

## Overall Execution Flow

When you run `./mvnw test -Dtest=AmazonFlowTest`:

1. **Before test (@BeforeClass)**
   - **BaseTest.setUp()** runs once
   - **DriverFactory.initDriver()** – starts Chrome, maximizes window
   - WebDriver and WebDriverWait are initialized

2. **Test execution**
   - **amazonFullFlow()** runs – single method that executes all 12 steps in sequence
   - Steps TC01 through TC12 run in order within the same browser session

3. **After test (@AfterClass)**
   - **BaseTest.tearDown()** runs once
   - **DriverFactory.quitDriver()** – closes the browser

---

## Step-by-Step Flow (TC01 → TC12)

### TC01 — Homepage Load & Readiness
- Navigate to https://www.amazon.in
- Maximize window
- Wait for search box or search bar form visible
- **Assert:** Search box ready

### TC02 — Product Search
- Search "mac m2 air"
- Submit search
- **Assert:** Results page loads

### TC03 — Sort Results Low→High
- Wait for sort dropdown
- Select "Price: Low to High"
- Wait for sorted results
- **Assert:** Results sorted ascending

### TC04 — Open Product
- Click first product from main grid (skip sponsored)
- Switch to new tab if product opens in new tab
- Wait for product detail page
- **Assert:** Product page opens

### TC05 — Add Quantity to Cart
- Add product to cart (quantity as implemented)
- Verify cart count increases
- **Assert:** Cart shows expected quantity

### TC06 — Proceed to Checkout
- Open cart
- Click Proceed to Checkout
- **Assert:** Redirect to sign-in page

### TC07 — Invalid Login Validation
- Enter invalid mobile (12345678901234567)
- Submit
- **Assert:** Error shown, login blocked (negative test)

### TC08 — Navigate to Today's Deals
- Navigate to homepage, then to /deals
- **Assert:** Deals page loads

### TC09 — Lightning Deals Filter
- Click Lightning Deals from top options
- **Assert:** Deals displayed (if visible)

### TC10 — Open 2nd Deal Product
- Select 2nd deal item from Lightning Deals
- Switch to new tab if opened
- Wait for deal page
- **Assert:** Deal page opens

### TC11 — Add Deal Product to Cart
- Try Add to Cart on deal page
- **Result:** Typically FAIL – Deal pages use dynamic controls & no standard Add to Cart
- Test continues without failing

### TC12 — Empty Cart
- Open cart page
- Remove all items one by one
- **Assert:** Cart becomes empty
- **Assert:** Test ends on cart page

---

## Summary

- **Total test cases:** 12
- **Passing:** 11
- **Failing (known):** 1 (TC11)
- **Test method:** `amazonFullFlow`
- **Test class:** `AmazonFlowTest`
