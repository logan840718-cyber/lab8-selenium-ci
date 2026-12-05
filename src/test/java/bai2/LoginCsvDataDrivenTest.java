package bai2;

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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Lab 6 - Bài 2: Đọc dữ liệu kiểm thử từ file CSV bên ngoài (login_data.csv)
 */
public class LoginCsvDataDrivenTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://www.saucedemo.com/";
    private static final String CSV_RESOURCE_PATH = "bai2/login_data.csv";
    private static final String CSV_FILE_PATH = "src/test/resources/bai2/login_data.csv";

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

    @DataProvider(name = "csvLoginData")
    public Object[][] readCsvData() throws IOException {
        List<Object[]> records = new ArrayList<>();

        try (BufferedReader reader = openCsvReader()) {
            String line;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue; // Bỏ qua dòng tiêu đề
                }
                if (line.trim().isEmpty()) {
                    continue;
                }

                // limit = -1 để giữ nguyên các cột có giá trị rỗng (ví dụ username/password rỗng)
                String[] cols = line.split(",", -1);
                if (cols.length < 5) {
                    continue;
                }

                String caseName = cols[0];
                String username = cols[1];
                String password = cols[2];
                boolean expectedSuccess = Boolean.parseBoolean(cols[3].trim());
                String expectedError = cols[4];

                records.add(new Object[]{caseName, username, password, expectedSuccess, expectedError});
            }
        }

        return records.toArray(new Object[0][]);
    }

    private BufferedReader openCsvReader() throws IOException {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(CSV_RESOURCE_PATH);
        if (stream != null) {
            return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
        return Files.newBufferedReader(Paths.get(CSV_FILE_PATH), StandardCharsets.UTF_8);
    }

    @Test(dataProvider = "csvLoginData")
    public void testLoginFromCsv(String caseName, String username, String password,
                                 boolean expectedSuccess, String expectedError) {
        System.out.println("==================================================");
        System.out.println("[CSV DATA] Dang chay: " + caseName);
        System.out.println(" -> Username: '" + username + "' | Password: '" + password
                + "' | Expected Success: " + expectedSuccess);

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        usernameInput.clear();
        usernameInput.sendKeys(username);

        passwordInput.clear();
        passwordInput.sendKeys(password);

        loginButton.click();

        if (expectedSuccess) {
            boolean navigatedToInventory = driver.getCurrentUrl().contains("inventory.html");
            Assert.assertTrue(navigatedToInventory,
                    "[" + caseName + "] Ky vong vao inventory.html nhung URL la: " + driver.getCurrentUrl());
        } else {
            WebElement errorElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))
            );
            String actualError = errorElement.getText().trim();
            Assert.assertEquals(actualError, expectedError,
                    "[" + caseName + "] Thong bao loi khong khop!");
        }
    }
}

