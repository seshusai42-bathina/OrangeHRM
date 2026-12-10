package utils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import base.BaseTest;
public class ExtentListener implements ITestListener {
    private static final ExtentReports extent = ExtentManager.getInstance();
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    // ---------- TestNG callbacks ----------
    public static void initializeReportTest(ITestResult result) {
        ExtentTest t = extent.createTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
        test.set(t);
    }
    @Override
    public void onTestStart(ITestResult result) {
        initializeReportTest(result);
    }
    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest t = test.get();
        if (t == null) {
            t = extent.createTest(result.getMethod().getMethodName());
            test.set(t);
        }
        t.pass("Test passed" + screenshotHtml(driverOf(result)));
    }
    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest t = test.get();
        if (t == null) {
            t = extent.createTest(result.getMethod().getMethodName());
            test.set(t);
        }
        t.fail(result.getThrowable());
        t.info("Screenshot at failure" + screenshotHtml(driverOf(result)));
    }
    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest t = test.get();
        if (t == null) {   // skipped before onTestStart ran (e.g. config failure)
            t = extent.createTest(result.getMethod().getMethodName());
            test.set(t);
        }
        if (result.getThrowable() != null) {
            t.skip(result.getThrowable());
        } else {
            t.skip("Test skipped");
        }
    }
    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }
    // ---------- helpers for tests / pages ----------
    public static ExtentTest getTest() {
        return test.get();
    }
    public static void LOG(String message) {
        test.get().info(message);
    }
    public static void attachScreenshot(String message) {
        test.get().info(message + screenshotHtml(BaseTest.DRIVER.get()));
    }
    // ---------- internals ----------
    private static WebDriver driverOf(ITestResult result) {
        Object instance = result.getInstance();
        return (instance instanceof BaseTest) ? ((BaseTest) instance).getDriver() : null;
    }
    private static String screenshotHtml(WebDriver driver) {
        if (driver == null) {
            return "<br><i>(no browser available for screenshot)</i>";
        }
        try {
            String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            return "<br><img src='data:image/png;base64," + base64 + "' "
                 + "style='width:450px; border:1px solid #c2601a; margin-top:6px;'/>";
        } catch (Exception e) {
            return "<br><i>(screenshot failed: " + e.getMessage() + ")</i>";
        }
    }
}