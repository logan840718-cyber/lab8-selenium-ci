package bai1;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Lab 6 - Bài 1: Data-Driven Testing với @DataProvider trên https://www.saucedemo.com
 */
public class LoginDataDrivenTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://www.saucedemo.com/";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @DataProvider(name = "loginData")
    public Object[][] getLoginData() {
        return new Object[][]{
                // --- 6 bộ dữ liệu cơ bản theo yêu cầu đề bài ---
                {
                        "TC01 - Login thành công (standard_user)",
                        "standard_user",
                        "secret_sauce",
                        true,
                        ""
                },
                {
                        "TC02 - Sai username",
                        "invalid_user",
                        "secret_sauce",
                        false,
                        "Epic sadface: Username and password do not match any user in this service"
                },
                {
                        "TC03 - Sai password",
                        "standard_user",
                        "wrong_password",
                        false,
                        "Epic sadface: Username and password do not match any user in this service"
                },
                {
                        "TC04 - Username rỗng",
                        "",
                        "secret_sauce",
                        false,
                        "Epic sadface: Username is required"
                },
                {
                        "TC05 - Password rỗng",
                        "standard_user",
                        "",
                        false,
                        "Epic sadface: Password is required"
                },
                {
                        "TC06 - Tài khoản locked_out_user",
                        "locked_out_user",
                        "secret_sauce",
                        false,
                        "Epic sadface: Sorry, this user has been locked out."
                },

                // --- 3 bộ dữ liệu biên / đặc biệt được chọn lọc ---
                {
                        "TC07 - [Biên] Username có khoảng trắng đầu/cuối",
                        " standard_user ",
                        "secret_sauce",
                        false,
                        "Epic sadface: Username and password do not match any user in this service"
                },
                {
                        "TC08 - [Biên] Username viết hoa toàn bộ (case-sensitive)",
                        "STANDARD_USER",
                        "secret_sauce",
                        false,
                        "Epic sadface: Username and password do not match any user in this service"
                },
                {
                        "TC09 - [Đặc biệt] Chuỗi SQL Injection ở username",
                        "' OR '1'='1",
                        "secret_sauce",
                        false,
                        "Epic sadface: Username and password do not match any user in this service"
                },

                // --- 1 bộ dữ liệu Fail có chủ đích (phục vụ chụp ảnh Pass/Fail & Bài 4) ---
                {
                        "TC10 - [Fail có chủ đích] Sai password nhưng kỳ vọng đăng nhập thành công",
                        "standard_user",
                        "wrong_pass_intentional_fail",
                        true,
                        ""
                }
        };
    }

    @Test(dataProvider = "loginData")
    public void testLogin(String caseName, String username, String password,
                          boolean expectedSuccess, String expectedError) {
        System.out.println("Đang chạy: " + caseName + " | user='" + username + "'");

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        usernameInput.clear();
        usernameInput.sendKeys(username);

        passwordInput.clear();
        passwordInput.sendKeys(password);

        loginButton.click();

        if (expectedSuccess) {
            // Kiểm tra chuyển sang trang sản phẩm sau khi login thành công
            boolean navigatedToInventory = driver.getCurrentUrl().contains("inventory.html");
            Assert.assertTrue(navigatedToInventory,
                    "[" + caseName + "] Kỳ vọng đăng nhập thành công vào inventory.html nhưng URL hiện tại là: "
                            + driver.getCurrentUrl());
        } else {
            // Kiểm tra thông báo lỗi hiển thị đúng như kỳ vọng
            WebElement errorElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))
            );
            String actualError = errorElement.getText().trim();
            Assert.assertEquals(actualError, expectedError,
                    "[" + caseName + "] Thông báo lỗi không khớp!");
        }
    }
}

