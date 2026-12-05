package bai3;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * BaseTest dùng ThreadLocal<WebDriver> để đảm bảo an toàn luồng khi chạy Parallel Execution.
 */
public class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> WAIT_THREAD_LOCAL = new ThreadLocal<>();
    protected static final String BASE_URL = "https://www.saucedemo.com/";

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        DRIVER_THREAD_LOCAL.set(driver);
        WAIT_THREAD_LOCAL.set(new WebDriverWait(driver, Duration.ofSeconds(10)));
        driver.get(BASE_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            driver.quit();
            DRIVER_THREAD_LOCAL.remove();
            WAIT_THREAD_LOCAL.remove();
        }
    }

    protected WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    protected WebDriverWait getWait() {
        return WAIT_THREAD_LOCAL.get();
    }

    protected void loginAsStandardUser() {
        getWait().until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")))
                .sendKeys("standard_user");
        getDriver().findElement(By.id("password")).sendKeys("secret_sauce");
        getDriver().findElement(By.id("login-button")).click();
        getWait().until(ExpectedConditions.urlContains("inventory.html"));
    }
}

