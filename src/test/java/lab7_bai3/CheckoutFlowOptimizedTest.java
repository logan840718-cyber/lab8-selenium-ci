package lab7_bai3;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Lab 7 - Bài 3: Quy trình Login -> Thêm sản phẩm -> Checkout đã tối ưu với
 * Page Object & Explicit Wait
 */
public class CheckoutFlowOptimizedTest {

    private WebDriver driver;
    private WebDriverWait wait;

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

    @Test
    public void testCompleteCheckoutFlow() {
        LoginPage loginPage = new LoginPage(driver, wait);
        InventoryPage inventoryPage = new InventoryPage(driver, wait);
        CheckoutPage checkoutPage = new CheckoutPage(driver, wait);

        // Bước 1: Mở trang và đăng nhập
        loginPage.open("https://www.saucedemo.com/");
        loginPage.login("standard_user", "secret_sauce");

        // Bước 2: Thêm sản phẩm vào giỏ và kiểm tra badge
        inventoryPage.addBackpackToCart();
        Assert.assertEquals(inventoryPage.getCartCount(), "1", "Gio hang phai co 1 san pham");

        // Bước 3: Mở giỏ hàng và tiến hành Checkout
        inventoryPage.openCart();
        checkoutPage.proceedToCheckout();
        checkoutPage.fillCustomerInfo("Nguyen", "Van A", "700000");
        checkoutPage.finishOrder();

        // Bước 4: Xác nhận đặt hàng thành công
        Assert.assertEquals(checkoutPage.getOrderSuccessMessage(), "Thank you for your order!",
                "Thong bao dat hang thanh cong khong khop");
    }
}
