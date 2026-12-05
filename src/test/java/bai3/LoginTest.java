package bai3;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Lab 6 - Bài 3: Kiểm thử chức năng Login với Test Groups & Parallel Execution.
 */
public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "login"})
    public void testLoginValidUser() {
        System.out.println("[LoginTest.testLoginValidUser] Thread ID = " + Thread.currentThread().getId());
        loginAsStandardUser();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("inventory.html"),
                "Dang nhap thanh cong phai chuyen den trang inventory.html");
    }

    @Test(groups = {"regression", "login"})
    public void testLoginInvalidPassword() {
        System.out.println("[LoginTest.testLoginInvalidPassword] Thread ID = " + Thread.currentThread().getId());
        getWait().until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")))
                .sendKeys("standard_user");
        getDriver().findElement(By.id("password")).sendKeys("wrong_pass");
        getDriver().findElement(By.id("login-button")).click();

        WebElement error = getWait().until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))
        );
        Assert.assertTrue(error.getText().contains("Username and password do not match"),
                "Phai hien thi thong bao sai mat khau");
    }

    @Test(groups = {"regression", "login"})
    public void testLoginLockedOutUser() {
        System.out.println("[LoginTest.testLoginLockedOutUser] Thread ID = " + Thread.currentThread().getId());
        getWait().until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")))
                .sendKeys("locked_out_user");
        getDriver().findElement(By.id("password")).sendKeys("secret_sauce");
        getDriver().findElement(By.id("login-button")).click();

        WebElement error = getWait().until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))
        );
        Assert.assertTrue(error.getText().contains("Sorry, this user has been locked out"),
                "Phai hien thi thong bao tai khoan bi khoa");
    }
}

