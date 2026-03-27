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
 * Page Object for Amazon search results page.
 */
public class SearchResultsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By results = By.cssSelector("div[data-component-type='s-search-result'], div.s-result-item[data-asin]");
    private final By sortDropdown = By.id("s-result-sort-select");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(BaseTest.WAIT_SECONDS));
    }

    public void sortByPriceLowToHigh() {
        wait.until(ExpectedConditions.presenceOfElementLocated(sortDropdown));
        org.openqa.selenium.support.ui.Select select =
                new org.openqa.selenium.support.ui.Select(driver.findElement(sortDropdown));
        for (WebElement opt : select.getOptions()) {
            if (opt.getText().toLowerCase().contains("low to high") || (opt.getAttribute("value") != null && opt.getAttribute("value").contains("price-asc"))) {
                select.selectByVisibleText(opt.getText());
                return;
            }
        }
        select.selectByIndex(1);
    }

    /** Click the Nth product (1-based) from the main results grid only — skips top carousel/banner (e.g. mouse). */
    public void clickNthResultFromMainGrid(int n) {
        if (n < 1) throw new IllegalArgumentException("n must be >= 1");
        wait.until(ExpectedConditions.presenceOfElementLocated(results));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> driver.findElements(results).size() > 0);

        // 1) Prefer results inside s-main-slot (main grid only; top carousel is usually outside it)
        By[] mainGridCardSelectors = {
                By.cssSelector("div.s-main-slot div[data-component-type='s-search-result']"),
                By.xpath("//div[contains(@class,'s-main-slot')]//div[@data-component-type='s-search-result']"),
                By.xpath("//*[contains(text(),'Results') or contains(text(),'results for')]/following::div[@data-component-type='s-search-result']"),
                By.xpath("//*[normalize-space()='Results']/following::div[@data-component-type='s-search-result']"),
                By.cssSelector("div[data-component-type='s-search-result']")
        };
        List<WebElement> mainGridCards = new java.util.ArrayList<>();
        for (By by : mainGridCardSelectors) {
            List<WebElement> cards = driver.findElements(by);
            if (cards.isEmpty()) continue;
            for (WebElement card : cards) {
                try {
                    if (!card.isDisplayed()) continue;
                    String cardText = card.getText();
                    if (cardText != null && cardText.contains("Sponsored")) continue;
                    if (card.findElements(By.xpath(".//*[contains(text(),'Sponsored')]")).size() > 0) continue;
                    List<WebElement> titleLinks = card.findElements(By.cssSelector("h2 a"));
                    if (titleLinks.isEmpty()) continue;
                    WebElement link = titleLinks.get(0);
                    if (!link.isDisplayed()) continue;
                    String href = link.getAttribute("href");
                    if (href == null || (!href.contains("/dp/") && !href.contains("/gp/product"))) continue;
                    mainGridCards.add(link);
                } catch (Exception ignored) { }
            }
            if (!mainGridCards.isEmpty()) break;
        }

        if (mainGridCards.size() >= n) {
            scrollAndClick(mainGridCards.get(n - 1));
            return;
        }
        if (!mainGridCards.isEmpty()) {
            scrollAndClick(mainGridCards.get(0));
            return;
        }

        // 2) Fallback: any non-sponsored result card
        List<WebElement> nonSponsored = new java.util.ArrayList<>();
        for (WebElement card : driver.findElements(By.cssSelector("div[data-component-type='s-search-result']"))) {
            try {
                String cardText = card.getText();
                if (cardText == null) continue;
                if (cardText.contains("Sponsored")) continue;
                if (card.findElements(By.xpath(".//*[contains(text(),'Sponsored')]")).size() > 0) continue;
                List<WebElement> titleLinks = card.findElements(By.cssSelector("h2 a"));
                if (titleLinks.isEmpty()) continue;
                WebElement link = titleLinks.get(0);
                if (!link.isDisplayed()) continue;
                String href = link.getAttribute("href");
                if (href == null || (!href.contains("/dp/") && !href.contains("/gp/product"))) continue;
                nonSponsored.add(link);
            } catch (Exception ignored) { }
        }
        if (nonSponsored.size() >= n) {
            scrollAndClick(nonSponsored.get(n - 1));
            return;
        }
        if (!nonSponsored.isEmpty()) {
            scrollAndClick(nonSponsored.get(0));
            return;
        }

        By[] belowResultsSelectors = {
                By.xpath("//*[normalize-space()='Results']/following::div[@data-component-type='s-search-result'][1]//h2//a"),
                By.xpath("//*[contains(.,'Check each product page for other buying options')]/following::div[@data-component-type='s-search-result'][1]//h2//a"),
                By.xpath("//div[@data-component-type='s-search-result'][not(descendant::*[contains(text(),'Sponsored')])]//h2//a")
        };
        for (By by : belowResultsSelectors) {
            List<WebElement> links = driver.findElements(by);
            if (!links.isEmpty()) {
                WebElement first = links.get(0);
                if (first.isDisplayed()) {
                    scrollAndClick(first);
                    return;
                }
            }
        }
        clickFirstResult();
    }

    /** Click the first product from the "Results" section only (skips Sponsored). */
    public void clickFirstResultFromMainGrid() {
        clickNthResultFromMainGrid(1);
    }

    /** Click the first product in results (scroll + click to avoid overlay). */
    public void clickFirstResult() {
        wait.until(ExpectedConditions.presenceOfElementLocated(results));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> driver.findElements(results).size() > 0);
        By[] selectors = {
                By.cssSelector("div[data-component-type='s-search-result'] h2 a"),
                By.cssSelector("div.s-result-item[data-asin] h2 a"),
                By.cssSelector(".s-main-slot .s-result-item h2 a"),
                By.xpath("(//div[@data-component-type='s-search-result']//h2//a)[1]"),
                By.xpath("(//div[contains(@class,'s-result-item') and @data-asin]//h2//a)[1]"),
                By.cssSelector("a[href*='/dp/']"),
                By.xpath("(//a[contains(@href,'/dp/') and not(@aria-hidden='true')])[1]"),
                By.xpath("(//a[contains(@href,'/gp/product')])[1]"),
                By.cssSelector("a.a-link-normal.s-no-outline[href*='/dp/']"),
                By.cssSelector("div[data-asin] h2 a.a-link-normal")
        };
        for (By by : selectors) {
            List<WebElement> links = driver.findElements(by);
            for (WebElement link : links) {
                try {
                    if (link.isDisplayed() && link.getAttribute("href") != null && link.getAttribute("href").contains("/dp/")) {
                        scrollAndClick(link);
                        return;
                    }
                } catch (Exception ignored) { }
            }
            if (!links.isEmpty()) {
                WebElement first = links.get(0);
                if (first.isDisplayed()) {
                    scrollAndClick(first);
                    return;
                }
            }
        }
        List<WebElement> anyProductLinks = driver.findElements(By.cssSelector("a[href*='/dp/'], a[href*='/gp/product']"));
        for (WebElement link : anyProductLinks) {
            try {
                if (link.isDisplayed() && !"true".equals(link.getAttribute("aria-hidden"))) {
                    scrollAndClick(link);
                    return;
                }
            } catch (Exception ignored) { }
        }
        throw new org.openqa.selenium.NoSuchElementException("First result link not found");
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
