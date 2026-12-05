package lab7_bai2;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.UnhandledAlertException;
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
 * Lab 7 - Bài 2: Quản lý 5 Exception phổ biến trong Selenium WebDriver
 */
public class ExceptionHandlingTest {

    private WebDriver driver;
    private static final String BASE_URL = "https://www.saucedemo.com/";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(BASE_URL);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Method tiện ích chung để bắt và log exception thân thiện, dễ đọc
     */
    private void logFriendlyException(String testContext, Exception e) {
        System.out.println("--------------------------------------------------");
        System.out.println("[EXCEPTION CAUGHT] Ngu canh: " + testContext);
        System.out.println(" -> Loai loi : " + e.getClass().getSimpleName());
        System.out.println(
                " -> Thong bao: " + (e.getMessage() != null ? e.getMessage().split("\n")[0] : "Khong co chi tiet"));
        System.out.println("--------------------------------------------------");
    }

    @Test
    public void test1_NoSuchElementException() {
        boolean handled = false;
        try {
            driver.findElement(By.id("non-existent-element"));
        } catch (NoSuchElementException e) {
            handled = true;
            logFriendlyException("Tim element khong ton tai tren trang Login", e);
            // Hành động phục hồi: tìm lại đúng locator hợp lệ
            WebElement validUserInput = driver.findElement(By.id("user-name"));
            validUserInput.sendKeys("standard_user");
            System.out.println("[RECOVERY] Da tim lai dung o nhap user-name va nhap thanh cong.");
        }
        Assert.assertTrue(handled, "Phai bat duoc NoSuchElementException");
    }

    @Test
    public void test2_TimeoutException() {
        boolean handled = false;
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inventory_container")));
        } catch (TimeoutException e) {
            handled = true;
            logFriendlyException("Cho phan tu trang chu khi chua dang nhap (qua 2s)", e);
            // Hành động phục hồi: thực hiện đăng nhập trước rồi chờ lại
            driver.findElement(By.id("user-name")).sendKeys("standard_user");
            driver.findElement(By.id("password")).sendKeys("secret_sauce");
            driver.findElement(By.id("login-button")).click();

            WebDriverWait normalWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement container = normalWait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("inventory_container")));
            Assert.assertTrue(container.isDisplayed());
            System.out.println("[RECOVERY] Da dang nhap va cho inventory_container hien thi thanh cong.");
        }
        Assert.assertTrue(handled, "Phai bat duoc TimeoutException");
    }

    @Test
    public void test3_ElementNotInteractableException() {
        boolean handled = false;
        // Cố tình ẩn nút login bằng JS để mô phỏng element bị che / không thể tương tác
        WebElement loginBtn = driver.findElement(By.id("login-button"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].style.display='none';", loginBtn);

        try {
            loginBtn.click();
        } catch (ElementNotInteractableException e) {
            handled = true;
            logFriendlyException("Click nut login khi dang bi an (display: none)", e);
            // Hành động phục hồi: refresh trang để khôi phục trạng thái hiển thị ban đầu
            driver.navigate().refresh();
            WebElement restoredBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(By.id("login-button")));
            Assert.assertTrue(restoredBtn.isDisplayed());
            System.out.println("[RECOVERY] Da refresh trang va khoi phuc nut login-button.");
        }
        Assert.assertTrue(handled, "Phai bat duoc ElementNotInteractableException");
    }

    @Test
    public void test4_StaleElementReferenceException() {
        boolean handled = false;
        WebElement usernameInput = driver.findElement(By.id("user-name"));
        // Refresh trang làm DOM cũ bị hủy -> biến usernameInput trở thành stale
        driver.navigate().refresh();

        try {
            usernameInput.sendKeys("standard_user");
        } catch (StaleElementReferenceException e) {
            handled = true;
            logFriendlyException("Thao tac tren element cu sau khi refresh DOM", e);
            // Hành động phục hồi: tìm lại element mới từ DOM hiện tại
            WebElement freshUsernameInput = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
            freshUsernameInput.sendKeys("standard_user");
            Assert.assertEquals(freshUsernameInput.getAttribute("value"), "standard_user");
            System.out.println("[RECOVERY] Da tim lai element moi va nhap du lieu thanh cong.");
        }
        Assert.assertTrue(handled, "Phai bat duoc StaleElementReferenceException");
    }

    @Test
    public void test5_UnhandledAlertException() {
        boolean handled = false;
        // Tạo 1 alert bất ngờ bằng JavaScript
        ((JavascriptExecutor) driver).executeScript("alert('Canh bao bat ngo tu he thong!');");

        try {
            // Cố tình thao tác DOM khi alert đang mở -> gây UnhandledAlertException
            driver.findElement(By.id("user-name")).sendKeys("standard_user");
        } catch (UnhandledAlertException e) {
            handled = true;
            logFriendlyException("Thao tac trang khi co Alert chua duoc dong", e);
            // Hành động phục hồi: chuyển sang alert để đọc nội dung và đóng lại
            try {
                Alert alert = driver.switchTo().alert();
                System.out.println("[RECOVERY] Noi dung Alert: " + alert.getText());
                alert.accept();
            } catch (Exception ignored) {
                // Một số phiên bản ChromeDriver tự dismiss alert khi ném
                // UnhandledAlertException
            }
            driver.findElement(By.id("user-name")).sendKeys("standard_user");
            System.out.println("[RECOVERY] Da xu ly Alert va tiep tuc nhap username.");
        }
        Assert.assertTrue(handled, "Phai bat duoc UnhandledAlertException");
    }
}
