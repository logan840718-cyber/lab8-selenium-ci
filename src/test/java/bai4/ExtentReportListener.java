package bai4;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/**
 * Lab 6 - Bài 4: Listener tự động tạo Extent Report (test-output/ExtentReport.html)
 */
public class ExtentReportListener implements ITestListener {

    private ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST_THREAD = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter("test-output/ExtentReport.html");
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle("Lab 6 - Test Execution Report");
        sparkReporter.config().setReportName("SauceDemo Automation Test Report");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Project", "FPT Polytechnic - Lab 6");
        extent.setSystemInfo("Tester", "Student");
        extent.setSystemInfo("OS", System.getProperty("os.name"));
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            testName = testName + " - " + params[0];
        }
        ExtentTest extentTest = extent.createTest(testName);
        if (params != null && params.length > 0) {
            extentTest.info("Parameters: " + Arrays.toString(params));
        }
        TEST_THREAD.set(extentTest);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST_THREAD.get().log(Status.PASS, "Test PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        TEST_THREAD.get().log(Status.FAIL, "Test FAILED");
        TEST_THREAD.get().fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TEST_THREAD.get().log(Status.SKIP, "Test SKIPPED");
        if (result.getThrowable() != null) {
            TEST_THREAD.get().skip(result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
        TEST_THREAD.remove();
    }
}

