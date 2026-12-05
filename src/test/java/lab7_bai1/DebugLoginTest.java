package lab7_bai1;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Lab 7 - Bài 1: Kỹ thuật Debugging trong Selenium WebDriver
 * - Có 3 test case cố tình tạo lỗi để thực hành đặt Breakpoint, xem log và lấy
 * Stack Trace.
 * - Có 1 test case bản đã sửa hoàn chỉnh (testLoginFixedWithDebugLog) dùng
 * WebDriverWait + log chi tiết.
 */
public class DebugLoginTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://www.saucedemo.com/";

    @BeforeMethod
    public void setUp() {
        // Chạy không headless để quan sát trực tiếp trình duyệt khi debug
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Lỗi 1: Sai locator -> Gây NoSuchElementException
     */
    @Test
    public void testBug1_WrongLocator() {
        driver.get(BASE_URL);
        System.out.println("[DEBUG] URL hien tai: " + driver.getCurrentUrl());

        // Cố tình ghi sai id: 'user-name-sai' thay vì 'user-name'
        WebElement userInput = driver.findElement(By.id("user-name-sai"));
        userInput.sendKeys("standard_user");
    }

    /**
     * Lỗi 2: Click khi element chưa sẵn sàng (chưa chờ phần tử xuất hiện / bị ẩn)
     */
    @Test
    public void testBug2_ElementNotReady() throws InterruptedException {
        driver.get(BASE_URL);
        // Cố tình tìm phần tử trang inventory khi chưa đăng nhập
        System.out.println("[DEBUG] Thu click nut Add to Cart truoc khi login...");
        Thread.sleep(1000); // Dùng tạm để quan sát màn hình login
        driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
    }

    /**
     * Lỗi 3: Sai URL hoặc trang không load đúng kỳ vọng
     */
    @Test
    public void testBug3_WrongUrl() {
        String wrongUrl = "https://www.saucedemo.com/trang-khong-ton-tai";
        driver.get(wrongUrl);
        System.out.println("[DEBUG] Title trang: " + driver.getTitle());

        // Chờ ô login trên trang sai -> gây TimeoutException
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
    }

    /**
     * Bản đã sửa lỗi sau khi debug: Dùng Explicit Wait + log thông tin element
     */
    @Test
    public void testLoginFixedWithDebugLog() {
        driver.get(BASE_URL);
        System.out.println("[DEBUG] Da mo URL: " + driver.getCurrentUrl() + " | Title: " + driver.getTitle());

        WebElement userInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
        System.out.println("[DEBUG] Username displayed=" + userInput.isDisplayed()
                + ", enabled=" + userInput.isEnabled());
        userInput.sendKeys("standard_user");

        WebElement passInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
        passInput.sendKeys("secret_sauce");

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("login-button")));
        System.out.println("[DEBUG] Login button text='" + loginBtn.getAttribute("value") + "'");
        loginBtn.click();

        wait.until(ExpectedConditions.urlContains("inventory.html"));
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
                "Dang nhap thanh cong phai chuyen den inventory.html");
        System.out.println("[DEBUG] Login thanh cong! URL moi: " + driver.getCurrentUrl());
    }
}
