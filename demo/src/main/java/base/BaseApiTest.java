package base;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import models.EnvConfig;
import utils.ExtentListener;
public class BaseApiTest {
    @BeforeSuite 
    public void beforesuite1(){
        EnvConfig.loadEnvConfigData("details");
    }
    @BeforeMethod 
    public void beforemethode(ITestResult result){
        ExtentListener.initializeReportTest(result);
        System.out.println(result.getMethod().getMethodName());
    }
    @AfterMethod 
    public void aftermethod(ITestResult result){
        String status;
        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                status = "PASS";
                break;
            case ITestResult.FAILURE:
                status = "FAIL";
                break;
            case ITestResult.SKIP:
                status = "SKIP";
                break;
            default:
                status = "UNKNOWN";
        }
        System.out.println(status);
    }
}