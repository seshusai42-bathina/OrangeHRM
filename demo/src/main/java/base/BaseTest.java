package base;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import models.EnvConfig;
import utils.ExtentListener;
@Listeners(ExtentListener.class)
public class BaseTest {
    public static ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    public WebDriver getDriver() {
        return DRIVER.get();
    }
    @BeforeSuite
    public void beforeSuite() {
        EnvConfig.loadEnvConfigData("details");
    }
    @BeforeMethod
    public void beforeMethod() {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get(EnvConfig.getValue("baseurl"));
        DRIVER.set(driver);
    }
    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}