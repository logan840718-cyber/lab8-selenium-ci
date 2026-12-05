package bai3;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Lab 6 - Bài 3: Kiểm thử chức năng Sản phẩm & Giỏ hàng với Test Groups &
 * Parallel Execution.
 */
public class ProductTest extends BaseTest {

    @Test(groups = { "smoke", "product" })
    public void testProductListDisplayed() {
        System.out.println("[ProductTest.testProductListDisplayed] Thread ID = " + Thread.currentThread().getId());
        loginAsStandardUser();

        List<WebElement> products = getWait().until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(By.className("inventory_item")));
        Assert.assertEquals(products.size(), 6, "Trang san pham phai hien thi du 6 san pham");
    }

    @Test(groups = { "smoke", "product" })
    public void testAddProductToCart() {
        System.out.println("[ProductTest.testAddProductToCart] Thread ID = " + Thread.currentThread().getId());
        loginAsStandardUser();

        getWait().until(ExpectedConditions.elementToBeClickable(By.id("add-to-cart-sauce-labs-backpack"))).click();
        WebElement cartBadge = getWait().until(
                ExpectedConditions.visibilityOfElementLocated(By.className("shopping_cart_badge")));
        Assert.assertEquals(cartBadge.getText().trim(), "1", "So luong trong gio hang phai la 1");
    }

    @Test(groups = { "regression", "product" })
    public void testOpenCartPage() {
        System.out.println("[ProductTest.testOpenCartPage] Thread ID = " + Thread.currentThread().getId());
        loginAsStandardUser();

        getWait().until(ExpectedConditions.elementToBeClickable(By.className("shopping_cart_link"))).click();
        getWait().until(ExpectedConditions.urlContains("cart.html"));
        String title = getDriver().findElement(By.className("title")).getText().trim();
        Assert.assertEquals(title, "Your Cart", "Tieu de trang gio hang phai la 'Your Cart'");
    }
}
