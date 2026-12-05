package lab7_bai4;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Lab 7 - Bài 4: Kịch bản End-to-End 10 bước kết hợp Explicit Wait, Exception Handling, Data-Driven nhẹ & Log chi tiết
 */
public class EndToEndCheckoutTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://www.saucedemo.com/";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "checkoutCustomers")
    public Object[][] getCustomerData() {
        return new Object[][]{
                {"standard_user", "secret_sauce", "Minh", "Nguyen", "700000"},
                {"standard_user", "secret_sauce", "Lan", "Tran", "100000"}
        };
    }

    private void clickSafely(By locator, String stepName) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (StaleElementReferenceException e) {
            System.out.println("[WARN] StaleElement tai '" + stepName + "', dang tim va click lai...");
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (TimeoutException | NoSuchElementException e) {
            System.out.println("[ERROR] Khong tim thay hoac het thoi gian cho element tai '" + stepName + "': " + locator);
            throw e;
        }
    }

    @Test(dataProvider = "checkoutCustomers")
    public void testEndToEnd10Steps(String username, String password,
                                     String firstName, String lastName, String postalCode) {
        System.out.println("========== BAT DAU TEST END-TO-END (" + firstName + " " + lastName + ") ==========");

        // Bước 1: Mở trang SauceDemo
        System.out.println("[Step 1] Mo trang: " + BASE_URL);
        driver.get(BASE_URL);

        // Bước 2: Đăng nhập
        System.out.println("[Step 2] Dang nhap voi user: " + username);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name"))).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        clickSafely(By.id("login-button"), "Nut Login");

        // Bước 3: Kiểm tra trang Inventory
        System.out.println("[Step 3] Xac nhan da vao trang Inventory");
        wait.until(ExpectedConditions.urlContains("inventory.html"));

        // Bước 4: Sắp xếp sản phẩm theo giá thấp -> cao
        System.out.println("[Step 4] Sap xep san pham theo gia tang dan (lohi)");
        WebElement sortDropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='product-sort-container']")));
        new Select(sortDropdown).selectByValue("lohi");

        // Bước 5: Thêm sản phẩm 1 vào giỏ
        System.out.println("[Step 5] Them Sauce Labs Backpack vao gio");
        clickSafely(By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']"), "Add Backpack");

        // Bước 6: Thêm sản phẩm 2 vào giỏ
        System.out.println("[Step 6] Them Sauce Labs Bike Light vao gio");
        clickSafely(By.cssSelector("[data-test='add-to-cart-sauce-labs-bike-light']"), "Add Bike Light");

        // Bước 7: Mở giỏ hàng và kiểm tra số lượng = 2
        System.out.println("[Step 7] Mo gio hang va kiem tra co 2 san pham");
        String badgeCount = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='shopping-cart-badge']"))).getText().trim();
        Assert.assertEquals(badgeCount, "2", "Gio hang phai co dung 2 san pham");
        clickSafely(By.cssSelector("[data-test='shopping-cart-link']"), "Mo gio hang");

        // Bước 8: Bấm Checkout và điền thông tin khách hàng
        System.out.println("[Step 8] Tien hanh Checkout va nhap thong tin khach hang");
        clickSafely(By.cssSelector("[data-test='checkout']"), "Nut Checkout");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='firstName']")))
                .sendKeys(firstName);
        driver.findElement(By.cssSelector("[data-test='lastName']")).sendKeys(lastName);
        driver.findElement(By.cssSelector("[data-test='postalCode']")).sendKeys(postalCode);

        // Bước 9: Bấm Continue -> Finish
        System.out.println("[Step 9] Bam Continue va Finish don hang");
        clickSafely(By.cssSelector("[data-test='continue']"), "Nut Continue");
        clickSafely(By.cssSelector("[data-test='finish']"), "Nut Finish");

        // Bước 10: Xác nhận thông báo thành công & quay về trang chủ
        System.out.println("[Step 10] Kiem tra thong bao thanh cong va quay ve trang chu");
        String thankYouMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='complete-header']"))).getText().trim();
        Assert.assertEquals(thankYouMsg, "Thank you for your order!");
        clickSafely(By.cssSelector("[data-test='back-to-products']"), "Nut Back Home");

        System.out.println("========== HOAN THANH TEST END-TO-END ==========");
    }
}

