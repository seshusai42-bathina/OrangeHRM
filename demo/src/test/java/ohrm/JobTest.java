package ohrm;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import base.BaseTest;
import pages.OHRM.LoginPage;
import pages.OHRM.job.Jobpage;
import utils.ExtentListener;
@Listeners(ExtentListener.class)
public class JobTest extends BaseTest {
    private LoginPage loginPage;
    private Jobpage job;
    private String categoryName;
    private void openJobCategories() {
        loginPage = new LoginPage(getDriver());
        loginPage.performUserLogin();
        job = new Jobpage(getDriver());
        job.clickSubMenu("Admin");
        job.clickSubMenu("Job");
        job.clickSublist("Job Categories");
    }
    // TC_JOB_001
    @Test(priority = 1)
    public void addJobCategory() {
        openJobCategories();
        categoryName = "QA Tester " + job.getRandomString(5);
        job.clickPageButton("Add");
        
        job.enterPageInput("Name", categoryName);
        job.clickPageButton("Save");
        job.waitForRecord(categoryName);
        SoftAssert softassert = new SoftAssert();
        softassert.assertTrue(job.isRecordDisplayed(categoryName),
                "Newly added category not found in list: " + categoryName);
        softassert.assertAll();
    }
    // TC_JOB_002
    @Test(priority = 2, dependsOnMethods = "addJobCategory")
    public void verifySearch() {
        openJobCategories();
        job.waitForRecord(categoryName);
        Assert.assertTrue(job.isRecordDisplayed(categoryName),
                "Saved category should persist after re-login: " + categoryName);
    }
}