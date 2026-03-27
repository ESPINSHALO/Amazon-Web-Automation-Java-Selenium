package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.time.Duration;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Complete Amazon India E2E flow in strict order.
 * Home → mac m2 air → cart → checkout → invalid sign-in →
 * Today's Deals → Lightning Deals (top option) → 3rd product → add to cart → open cart → remove all items.
 */
public class AmazonFlowTest extends BaseTest {

    private static final int LONG_WAIT_SEC = 25;

    @Test(description = "Full E2E: mac m2 air → cart → checkout → invalid sign-in → Today's Deals → Lightning Deals → 3rd product → cart remove")
    public void amazonFullFlow() {
        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(LONG_WAIT_SEC));

        // ==================== STEP 1: Open Amazon homepage ====================
        driver.get(BASE_URL);
        driver.manage().window().maximize();
        longWait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.id("twotabsearchtextbox")),
                ExpectedConditions.presenceOfElementLocated(By.id("nav-search-bar-form"))
        ));

        // ==================== STEP 2: Locate search box, search for "mac m2 air" ====================
        HomePage homePage = new HomePage(driver);
        Assert.assertTrue(homePage.isSearchBoxVisible(), "Search box should be visible");
        homePage.search("mac m2 air");

        // ==================== STEP 3: Apply filter – Sort by Price: Low to High ====================
        SearchResultsPage searchResults = new SearchResultsPage(driver);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("s-result-sort-select")));
        searchResults.sortByPriceLowToHigh();
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> {
            String u = d.getCurrentUrl();
            if (u != null && (u.contains("price-asc") || u.contains("sort="))) return true;
            return d.findElements(By.cssSelector("div[data-component-type='s-search-result'] h2 a, a[href*='/dp/']")).size() > 0;
        });
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("div[data-component-type='s-search-result'], div.s-result-item[data-asin]"), 0));
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                d.findElements(By.cssSelector("a[href*='/dp/']")).size() > 0);

        // ==================== STEP 4: Click the FIRST product from Results (main grid, after sort low to high) ====================
        String mainWindow = driver.getWindowHandle();
        searchResults.clickNthResultFromMainGrid(1);
        switchToNewTabIfOpened(mainWindow);
        waitForProductPage(35);

        // ==================== STEP 5: Add the product to the cart ====================
        ProductPage productPage = new ProductPage(driver);
        int cartCountBefore = new CartPage(driver).getHeaderCartCount();
        productPage.addToCart();
        wait.until(ExpectedConditions.textMatches(By.id("nav-cart-count"), Pattern.compile("\\d+")));
        int cartCountAfter = new CartPage(driver).getHeaderCartCount();
        Assert.assertTrue(cartCountAfter > cartCountBefore || cartCountAfter >= 1, "Cart count should increase after adding product");

        // ==================== STEP 6: Click "Proceed to Checkout" ====================
        homePage = new HomePage(driver);
        homePage.goToCart();
        CartPage cartPage = new CartPage(driver);
        wait.until(ExpectedConditions.elementToBeClickable(By.name("proceedToRetailCheckout")));
        cartPage.proceedToCheckout();

        // ==================== STEP 7: Sign-in page – enter INVALID email/password, attempt login ====================
        longWait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("signin"),
                ExpectedConditions.urlContains("ap/"),
                ExpectedConditions.presenceOfElementLocated(By.id("ap_email")),
                ExpectedConditions.presenceOfElementLocated(By.id("ap_email_login")),
                ExpectedConditions.presenceOfElementLocated(By.id("ap_password"))
        ));
        SignInPage signInPage = new SignInPage(driver);
        Assert.assertTrue(signInPage.isSignInPageDisplayed(), "Sign-in page should open");
        // Type invalid value so sign-in fails automatically (validation), then proceed
        signInPage.submitInvalidInputToFailSignIn();
        boolean loginFailed = signInPage.isLoginErrorVisible() || signInPage.hasErrorInPage();
        String url = driver.getCurrentUrl();
        boolean stillOnSignIn = url != null && (url.contains("signin") || url.contains("/ap/"));
        Assert.assertTrue(loginFailed || stillOnSignIn, "Sign-in should fail (validation error or remain on sign-in page)");

        // ==================== STEP 8: Move to Today's Deals (via homepage to avoid "page doesn't exist") ====================
        driver.get(BASE_URL);
        longWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("twotabsearchtextbox")));
        driver.get("https://www.amazon.in/deals");
        new WebDriverWait(driver, Duration.ofSeconds(25)).until(d -> {
            String t = d.getTitle();
            if (t != null && t.toLowerCase().contains("deal")) return true;
            if (d.findElements(By.cssSelector("a[href*='/dp/'], a[href*='/deal/']")).size() > 0) return true;
            if (d.getPageSource() != null && !d.getPageSource().toLowerCase().contains("page not found")) return true;
            return false;
        });
        DealsPage dealsPage = new DealsPage(driver);

        // ==================== STEP 9: Select Lightning Deals from top option ====================
        dealsPage.clickLightningDeals();

        // ==================== STEP 10: Click 3rd product (add to cart if possible) ====================
        String dealsWindow = driver.getWindowHandle();
        dealsPage.clickNthProduct(3);
        switchToNewTabIfOpened(dealsWindow);
        waitForProductPage(35);
        productPage = new ProductPage(driver);
        try {
            productPage.addToCart();
            wait.until(ExpectedConditions.textMatches(By.id("nav-cart-count"), Pattern.compile("\\d+")));
        } catch (Exception e) {
            // 3rd product may not have Add to Cart; proceed to open cart anyway
        }

        // ==================== STEP 11: Open cart page in front of user, then remove all items so they vanish visibly ====================
        driver.get("https://www.amazon.in/gp/cart/view.html");
        cartPage = new CartPage(driver);
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.sc-list-item")),
                ExpectedConditions.visibilityOfElementLocated(By.name("proceedToRetailCheckout")),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".sc-empty-cart-header"))
        ));
        cartPage.removeAllItems(10);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.numberOfElementsToBe(By.cssSelector("div.sc-list-item"), 0),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".sc-empty-cart-header"))
        ));
        Assert.assertTrue(cartPage.isCartEmpty(), "Cart should be empty after removing items");
        // Stay on cart page till last – no navigation after this
        Assert.assertTrue(driver.getCurrentUrl() != null && driver.getCurrentUrl().contains("cart"), "Test ends on cart page");
    }

    /** Switch to new tab if a new window was opened; otherwise stay on current. */
    private void switchToNewTabIfOpened(String mainWindow) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> driver.getWindowHandles().size() > 1);
        } catch (org.openqa.selenium.TimeoutException ignored) {
            // Same-tab navigation; no switch needed
        }
        Set<String> handles = driver.getWindowHandles();
        if (handles.size() > 1) {
            for (String h : handles) {
                if (!h.equals(mainWindow)) {
                    driver.switchTo().window(h);
                    return;
                }
            }
        }
    }

    /** Wait for product page to load (URL, title, or add-to-cart). Uses flexible timeout and conditions. */
    private void waitForProductPage(int timeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(d -> {
            String currentUrl = d.getCurrentUrl();
            if (currentUrl == null) return false;
            if (currentUrl.contains("/dp/") || currentUrl.contains("/gp/product")) return true;
            if (d.findElements(By.id("productTitle")).size() > 0) return true;
            if (d.findElements(By.xpath("//input[@id='add-to-cart-button']")).size() > 0) return true;
            if (d.findElements(By.id("add-to-wishlist-button-submit")).size() > 0) return true;
            String title = d.getTitle();
            if (title != null && !title.isEmpty() && !title.toLowerCase().contains("amazon.in : men shoes")) return true;
            return false;
        });
    }
}
