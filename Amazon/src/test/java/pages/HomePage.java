package pages;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for Amazon India homepage.
 */
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By searchBox = By.id("twotabsearchtextbox");
    private final By searchSubmit = By.id("nav-search-submit-button");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(BaseTest.WAIT_SECONDS));
    }

    public boolean isSearchBoxVisible() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        return driver.findElement(searchBox).isDisplayed();
    }

    public void search(String query) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        driver.findElement(searchBox).clear();
        driver.findElement(searchBox).sendKeys(query);
        driver.findElement(searchSubmit).click();
    }

    /** Cart icon/link locators – click cart to open cart page. Prefer the link (parent of icon). */
    private static final By[] CART_SELECTORS = {
            By.id("nav-cart"),
            By.xpath("//a[@id='nav-cart']"),
            By.xpath("//span[contains(@class,'nav-cart-icon')]"),
            By.xpath("(//span[contains(@class,'nav-cart-icon')])[1]"),
            By.cssSelector(".nav-cart-icon.nav-sprite"),
            By.cssSelector("#nav-cart")
    };

    public void goToCart() {
        for (By by : CART_SELECTORS) {
            try {
                List<WebElement> els = driver.findElements(by);
                if (els.isEmpty()) continue;
                WebElement el = els.get(0);
                wait.until(ExpectedConditions.visibilityOf(el));
                WebElement toClick = el;
                if ("span".equalsIgnoreCase(el.getTagName())) {
                    try {
                        toClick = el.findElement(By.xpath(".."));
                    } catch (Exception e) { /* use span */ }
                }
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(toClick));
                    toClick.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", toClick);
                }
                new WebDriverWait(driver, Duration.ofSeconds(12)).until(d ->
                        d.getCurrentUrl() != null && d.getCurrentUrl().contains("cart"));
                return;
            } catch (Exception ignored) { }
        }
        driver.get("https://www.amazon.in/gp/cart/view.html");
    }
}
