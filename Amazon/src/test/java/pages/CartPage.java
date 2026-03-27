package pages;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for Amazon cart page.
 */
public class CartPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By proceedToCheckout = By.name("proceedToRetailCheckout");
    private final By headerCartCount = By.id("nav-cart-count");
    private final By cartItems = By.cssSelector("div.sc-list-item");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(BaseTest.WAIT_SECONDS));
    }

    public void proceedToCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(proceedToCheckout));
        driver.findElement(proceedToCheckout).click();
    }

    public int getHeaderCartCount() {
        if (driver.findElements(headerCartCount).isEmpty()) return 0;
        try {
            return Integer.parseInt(driver.findElement(headerCartCount).getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }

    /** Wait for cart to load (items or empty state), then remove the first item. */
    public void removeFirstItem() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(cartItems),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".sc-empty-cart-header")),
                ExpectedConditions.presenceOfElementLocated(proceedToCheckout)
        ));
        By[] removeSelectors = {
                By.cssSelector("input[data-action='delete']"),
                By.cssSelector("span[data-action='delete']"),
                By.cssSelector("input[value='Delete']"),
                By.cssSelector(".sc-action-delete input"),
                By.xpath("//input[@data-action='delete']"),
                By.xpath("//span[contains(@class,'sc-action-delete')]//input"),
                By.xpath("//*[contains(text(),'Delete')]")
        };
        for (By by : removeSelectors) {
            List<WebElement> deleteBtns = driver.findElements(by);
            if (!deleteBtns.isEmpty()) {
                WebElement btn = deleteBtns.get(0);
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(btn));
                    btn.click();
                    return;
                } catch (Exception e) {
                    try {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        return;
                    } catch (Exception ignored) { }
                }
            }
        }
    }

    public boolean isCartEmpty() {
        return getCartItemCount() == 0 || !driver.findElements(By.cssSelector(".sc-empty-cart-header")).isEmpty();
    }

    /** Remove all items from the cart. Loops until cart is empty or max removals. */
    public void removeAllItems(int maxRemovals) {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(cartItems),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".sc-empty-cart-header")),
                ExpectedConditions.presenceOfElementLocated(proceedToCheckout)
        ));
        for (int i = 0; i < maxRemovals; i++) {
            if (isCartEmpty()) return;
            int countBefore = getCartItemCount();
            removeFirstItem();
            try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            try {
                shortWait.until(d -> getCartItemCount() < countBefore || isCartEmpty());
            } catch (Exception ignored) { }
        }
    }
}
