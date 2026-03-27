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
 * Page Object for Amazon product detail page.
 */
public class ProductPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By ADD_TO_CART_ID = By.id("add-to-cart-button");
    private static final By[] ADD_TO_CART_SELECTORS = {
            ADD_TO_CART_ID,
            By.xpath("//input[@id='add-to-cart-button']"),
            By.cssSelector("input#add-to-cart-button"),
            By.name("submit.add-to-cart"),
            By.cssSelector("[name='submit.add-to-cart']"),
            By.cssSelector("input[value='Add to Cart']"),
            By.xpath("//input[@value='Add to Cart']"),
            By.xpath("//span[contains(text(),'Add to Cart')]/ancestor::span[@class='a-button-inner']/input"),
            By.xpath("//*[@id='add-to-cart-button']")
    };

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(BaseTest.WAIT_SECONDS));
    }

    public void addToCart() {
        trySelectFirstSizeIfPresent();
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.scrollBy(0, 400);");
        new WebDriverWait(driver, Duration.ofMillis(800)).until(d -> true);
        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(35));
        longWait.until(d -> {
            for (By by : ADD_TO_CART_SELECTORS) {
                if (d.findElements(by).size() > 0) return true;
            }
            return d.findElements(By.xpath("//*[contains(text(),'Add to Cart') or contains(text(),'Add to Basket')]")).size() > 0;
        });
        for (By by : ADD_TO_CART_SELECTORS) {
            List<WebElement> buttons = driver.findElements(by);
            if (buttons.isEmpty()) continue;
            WebElement btn = buttons.size() >= 2 ? buttons.get(1) : buttons.get(0);
            try {
                wait.until(ExpectedConditions.elementToBeClickable(btn));
                btn.click();
                return;
            } catch (Exception e) {
                try {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                    return;
                } catch (Exception ignored) { }
            }
        }
        List<WebElement> byText = driver.findElements(By.xpath("//input[contains(@value,'Add to Cart')] | //button[contains(.,'Add to Cart')] | //span[contains(.,'Add to Cart')]/ancestor::*[self::input or self::button or .//input][1]"));
        for (WebElement el : byText) {
            try {
                WebElement toClick = el;
                if (!el.getTagName().equals("input") && !el.getTagName().equals("button")) {
                    List<WebElement> inputs = el.findElements(By.cssSelector("input, button"));
                    if (!inputs.isEmpty()) toClick = inputs.get(0);
                }
                if (toClick.isDisplayed()) {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", toClick);
                    return;
                }
            } catch (Exception ignored) { }
        }
        throw new org.openqa.selenium.NoSuchElementException("Add to Cart button not found");
    }

    /** If size selection is present (e.g. shoes), select first option so Add to Cart appears. */
    private void trySelectFirstSizeIfPresent() {
        List<WebElement> sizeDropdowns = driver.findElements(By.cssSelector("select[id*='size'], select[name*='size'], select[id*='dropdown_selected'], select.a-native-dropdown"));
        for (WebElement sel : sizeDropdowns) {
            try {
                org.openqa.selenium.support.ui.Select s = new org.openqa.selenium.support.ui.Select(sel);
                if (s.getOptions().size() > 1) {
                    s.selectByIndex(1);
                    new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.presenceOfElementLocated(ADD_TO_CART_ID));
                    return;
                }
            } catch (Exception ignored) { }
        }
    }
}
