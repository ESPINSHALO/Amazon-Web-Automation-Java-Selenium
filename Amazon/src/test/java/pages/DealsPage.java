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
 * Page Object for Amazon Today's Deals page.
 */
public class DealsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public DealsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(BaseTest.WAIT_SECONDS));
    }

    /** Click "Lightning Deals" from the top options/tabs on Today's Deals page. */
    public void clickLightningDeals() {
        By[] selectors = {
                By.xpath("//a[contains(text(),'Lightning Deals')]"),
                By.xpath("//*[contains(text(),'Lightning Deals')]"),
                By.linkText("Lightning Deals"),
                By.cssSelector("a[href*='lightning']"),
                By.xpath("//a[contains(@href,'lightning')]")
        };
        for (By by : selectors) {
            List<WebElement> links = driver.findElements(by);
            for (WebElement link : links) {
                try {
                    if (link.isDisplayed()) {
                        scrollAndClick(link);
                        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                                d.findElements(By.cssSelector("a[href*='/dp/'], a[href*='/deal/']")).size() > 0);
                        return;
                    }
                } catch (Exception ignored) { }
            }
        }
        // If no Lightning Deals link, stay on current deals page and continue
    }

    /** Click the Nth product/deal on Today's Deals page (1-based; 3 = 3rd product). */
    public void clickNthProduct(int n) {
        if (n < 1) throw new IllegalArgumentException("n must be >= 1");
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> {
            List<WebElement> links = d.findElements(By.cssSelector("a[href*='/dp/'], a[href*='/deal/'], a[href*='/gp/product']"));
            return links.size() >= n;
        });
        By[] linkSelectors = {
                By.cssSelector("a[href*='/dp/']"),
                By.cssSelector("a[href*='/deal/']"),
                By.cssSelector("div[data-deal-id] a[href*='/dp/'], div[data-deal-id] a[href*='/deal/']"),
                By.cssSelector("div.DealGridItem a, div.octopus-pc-item a")
        };
        for (By by : linkSelectors) {
            List<WebElement> links = driver.findElements(by);
            int visible = 0;
            for (WebElement link : links) {
                try {
                    if (link.isDisplayed() && !"true".equals(link.getAttribute("aria-hidden"))) {
                        visible++;
                        if (visible == n) {
                            scrollAndClick(link);
                            return;
                        }
                    }
                } catch (Exception ignored) { }
            }
        }
        List<WebElement> all = driver.findElements(By.cssSelector("a[href*='/dp/'], a[href*='/deal/']"));
        int count = 0;
        for (WebElement el : all) {
            try {
                if (el.isDisplayed() && !"true".equals(el.getAttribute("aria-hidden"))) {
                    count++;
                    if (count == n) {
                        scrollAndClick(el);
                        return;
                    }
                }
            } catch (Exception ignored) { }
        }
        throw new org.openqa.selenium.NoSuchElementException("Could not find " + n + "th product on Deals page");
    }

    private void scrollAndClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}
