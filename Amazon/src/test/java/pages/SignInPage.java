package pages;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Pattern;

/**
 * Page Object for Amazon sign-in page.
 */
public class SignInPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By emailInput = By.id("ap_email");
    private final By emailInputLogin = By.id("ap_email_login");
    private final By continueBtn = By.id("continue");
    private final By passwordInput = By.id("ap_password");
    private final By signInSubmit = By.id("signInSubmit");
    private final By errorMessage = By.cssSelector(".a-alert-content");

    public SignInPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(BaseTest.WAIT_SECONDS));
    }

    private By resolveEmailLocator() {
        if (driver.findElements(emailInput).size() > 0) return emailInput;
        if (driver.findElements(emailInputLogin).size() > 0) return emailInputLogin;
        return emailInput;
    }

    public boolean isSignInPageDisplayed() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(emailInput),
                ExpectedConditions.presenceOfElementLocated(emailInputLogin),
                ExpectedConditions.presenceOfElementLocated(passwordInput),
                ExpectedConditions.urlContains("signin"),
                ExpectedConditions.urlContains("/ap/")
        ));
        String url = driver.getCurrentUrl();
        boolean onSignInUrl = url != null && (url.contains("signin") || url.contains("/ap/"));
        boolean hasEmail = driver.findElements(emailInput).size() > 0 || driver.findElements(emailInputLogin).size() > 0;
        boolean hasPassword = driver.findElements(passwordInput).size() > 0;
        return onSignInUrl || hasEmail || hasPassword;
    }

    public void enterEmail(String email) {
        By emailBy = resolveEmailLocator();
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailBy));
        driver.findElement(emailBy).clear();
        driver.findElement(emailBy).sendKeys(email);
    }

    public void clickContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
        driver.findElement(continueBtn).click();
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(password);
    }

    public void clickSignIn() {
        wait.until(ExpectedConditions.elementToBeClickable(signInSubmit));
        driver.findElement(signInSubmit).click();
    }

    /** Invalid input that triggers sign-in validation failure (e.g. not a valid email). */
    public static final String INVALID_SIGNIN_INPUT = "12345678901234567";

    /**
     * Type invalid value (12345678901234567) in email field and click Continue so sign-in fails automatically (validation error).
     * Test can then proceed to next steps.
     */
    public void submitInvalidInputToFailSignIn() {
        By emailBy = driver.findElements(emailInputLogin).size() > 0 ? emailInputLogin : emailInput;
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailBy));
        driver.findElement(emailBy).clear();
        driver.findElement(emailBy).sendKeys(INVALID_SIGNIN_INPUT);
        if (driver.findElements(continueBtn).size() > 0) {
            wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
            driver.findElement(continueBtn).click();
        }
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            shortWait.until(d -> driver.findElements(errorMessage).size() > 0
                    || driver.findElements(By.id("auth-error-message-box")).size() > 0
                    || driver.findElements(passwordInput).size() > 0);
        } catch (org.openqa.selenium.TimeoutException ignored) {
            // Validation/error may appear later or page may stay on sign-in; proceed anyway
        }
    }

    /** Attempt login with invalid credentials. Enters email, continue, then password if shown, then sign in. */
    public void attemptInvalidLogin(String email, String password) {
        By emailBy = driver.findElements(emailInputLogin).size() > 0 ? emailInputLogin : emailInput;
        if (driver.findElements(emailBy).size() > 0) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(emailBy));
            driver.findElement(emailBy).clear();
            driver.findElement(emailBy).sendKeys(email);
            if (driver.findElements(continueBtn).size() > 0) {
                wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
                driver.findElement(continueBtn).click();
            }
        }
        try {
            WebDriverWait postContinueWait = new WebDriverWait(driver, Duration.ofSeconds(20));
            postContinueWait.until(d -> {
                if (driver.findElements(passwordInput).size() > 0) return true;
                if (driver.findElements(errorMessage).size() > 0) return true;
                if (driver.findElements(By.id("auth-error-message-box")).size() > 0) return true;
                String src = driver.getPageSource();
                if (src != null && (Pattern.compile("cannot find|problem|incorrect|wrong|account|email", Pattern.CASE_INSENSITIVE).matcher(src).find())) return true;
                return false;
            });
        } catch (org.openqa.selenium.TimeoutException ignored) {
            // No password or error found in time; still on sign-in page counts as failed login
        }
        if (driver.findElements(passwordInput).size() > 0 && driver.findElement(passwordInput).isDisplayed()) {
            enterPassword(password);
            clickSignIn();
        }
    }

    /** Returns true if validation/error message is visible after failed login. */
    public boolean isLoginErrorVisible() {
        if (driver.findElements(errorMessage).isEmpty()) return false;
        return driver.findElement(errorMessage).isDisplayed();
    }

    /** Returns true if page source contains typical error keywords. */
    public boolean hasErrorInPage() {
        String source = driver.getPageSource();
        return source != null && (source.toLowerCase().contains("incorrect") || source.toLowerCase().contains("problem") || source.toLowerCase().contains("cannot find"));
    }
}
