package base;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import utils.DriverFactory;

import java.time.Duration;

/**
 * Base test class. Setup and teardown of WebDriver; shared timeout and home URL.
 */
public abstract class BaseTest {

    protected static final String BASE_URL = "https://www.amazon.in/";
    public static final int WAIT_SECONDS = 20;

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_SECONDS));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    /** Navigate to Amazon home and wait for search box to be ready. */
    protected void openHomePage() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.id("twotabsearchtextbox")),
                ExpectedConditions.presenceOfElementLocated(By.id("nav-search-bar-form"))
        ));
    }
}
