package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Manages WebDriver lifecycle. Uses WebDriverManager for ChromeDriver.
 * Browser: Chrome (default).
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private static final String[] CHROME_PATHS = {
            "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
            "/Applications/Chromium.app/Contents/MacOS/Chromium",
            System.getenv("CHROME_BIN")
    };

    public static void initDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--remote-debugging-port=0");
        String chromeBinary = findChromeBinary();
        if (chromeBinary != null && !chromeBinary.isEmpty() && Files.exists(Paths.get(chromeBinary))) {
            options.setBinary(chromeBinary);
        }
        ChromeDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        DRIVER.set(driver);
    }

    private static String findChromeBinary() {
        if (CHROME_PATHS[2] != null && !CHROME_PATHS[2].isEmpty()) {
            return CHROME_PATHS[2];
        }
        for (int i = 0; i < 2; i++) {
            if (Files.exists(Paths.get(CHROME_PATHS[i]))) {
                return CHROME_PATHS[i];
            }
        }
        return null;
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        if (DRIVER.get() != null) {
            DRIVER.get().quit();
            DRIVER.remove();
        }
    }
}
