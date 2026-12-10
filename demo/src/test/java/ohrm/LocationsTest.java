package ohrm;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import base.BaseTest;
import pages.OHRM.DashBoard;
import pages.OHRM.LoginPage;
import pages.OHRM.Location.LocationPage;
import utils.ExtentListener;
@Listeners(ExtentListener.class)
public class LocationsTest extends BaseTest {
    private LoginPage loginPage;
    private DashBoard dashboard;
    private LocationPage location;
    // ---------- helpers ----------
    private void login() {
        loginPage = new LoginPage(getDriver());
        loginPage.performUserLogin();
        dashboard = new DashBoard(getDriver());
        location = new LocationPage(getDriver());
    }
    private void openLocations() {
        login();
        dashboard.navigateToLocations();
    }
    private void openAddForm() {
        openLocations();
        dashboard.addDetails();
        location.verifyHeading("Add Location");
    }
    private void waitForList() {
        location.wait.until(ExpectedConditions.urlContains("/viewLocations"));
    }
    // ---------- TC_01 ----------
    @Test(priority = 1)
    public void verifyLoginWithValidCredentials() {
        login();
        location.wait.until(ExpectedConditions.urlContains("/dashboard/index"));
        location.verifyHeading("Dashboard");
        location.assertAll();
    }
    // ---------- TC_02 ----------
    @Test(priority = 2)
    public void verifyAdminMenuIsVisibleOnDashboard() {
        login();
        location.verifyHeading("Dashboard");
        location.verifyTrue(location.isSubMenuDisplayed("Admin"), "Admin menu not visible");
        location.assertAll();
    }
    // ---------- TC_03 ----------
    @Test(priority = 1)
    public void verifyNavigationToLocationsPage() {
        openLocations();
        waitForList();
        location.verifyTrue(getDriver().getCurrentUrl().contains("/admin/viewLocations"),
                "URL is not viewLocations");
        location.verifyButtonDisplayed("Add");
        location.verifyButtonDisplayed("Search");
        location.assertAll();
    }
    // ---------- TC_04 ----------
    @Test(priority = 2)
    public void verifyAddLocationFormFields() {
        openAddForm();
        String[] labels = {"Name", "City", "State/Province", "Zip/Postal Code","Country", "Phone", "Fax", "Address", "Notes"};
        for (String label : labels) {
            location.verifyTrue(location.isPageLabelDisplayed(label), "Label missing: " + label);
        }
        location.verifyButtonDisplayed("Cancel");
        location.verifyButtonDisplayed("Save");
        location.assertAll();
    }
    // ---------- TC_05 ----------
    @Test(priority = 1)
    public void verifySaveLocationWithAllValidDetails() {
        openAddForm();
        String name = "QA Hyderabad " + location.getRandomString(4);
        location.enterPageInput("Name", name);
        location.enterPageInput("City", "Hyderabad");
        location.enterPageInput("State/Province", "Telangana");
        location.enterPageInput("Zip/Postal Code", "500081");
        location.selectPageDropdown("Country", "India");
        location.enterPageInput("Phone", "04012345678");
        location.enterPageInput("Fax", "04012345679");
        location.enterPageTextArea("Address", "Hitech City, Madhapur");
        location.enterPageTextArea("Notes", "Test location");
        location.clickPageButton("Save");
        location.verifyToastMessage("Successfully Saved");
        waitForList();
        location.waitForRecord(name);
        location.verifyRecordDisplayed(name);
        location.assertAll();

        
    }
    // ---------- TC_06 ----------
    @Test(priority = 1)
    public void verifySaveLocationWithMandatoryFieldsOnly() {
        openAddForm();
        String name = "QA Mandatory " + location.getRandomString(4);
        location.enterPageInput("Name", name);
        location.selectPageDropdown("Country", "India");
        location.clickPageButton("Save");
        location.verifyToastMessage("Successfully Saved");
        waitForList();
        location.waitForRecord(name);
        location.verifyRecordDisplayed(name);
        location.assertAll();
    }
    // ---------- TC_07 ----------
    @Test(priority = 2)
    public void verifyErrorWhenMandatoryFieldsAreEmpty() {
        openAddForm();
        location.clickPageButton("Save");
        location.verifyFieldError("Name", "Required");
        location.verifyFieldError("Country", "Required");
        location.verifyTrue(getDriver().getCurrentUrl().contains("/saveLocation"),"Form should not be submitted");
        location.assertAll();
    }
    // ---------- TC_08 ----------
    @Test(priority = 3)
    public void verifyErrorForInvalidPhoneAndZipFormat() {
        openAddForm();
        location.enterPageInput("Name", "QA Invalid " + location.getRandomString(4));
        location.selectPageDropdown("Country", "India");
        location.enterPageInput("Phone", "abc@#$");
        location.enterPageInput("Zip/Postal Code", "!!!!");
        location.clickPageButton("Save");
        location.verifyFieldError("Phone", "Allows numbers and only + - / ( )");
        location.verifyTrue(getDriver().getCurrentUrl().contains("/saveLocation"),
                "Invalid record should not be saved");
        location.assertAll();
    }
    // ---------- TC_09 ----------
    @Test(priority = 3)
    public void verifyNameFieldMaxLengthValidation() {
        openAddForm();
        location.enterPageInput("Name", "A".repeat(101));
        location.selectPageDropdown("Country", "India");
        location.clickPageButton("Save");
        location.verifyFieldError("Name", "Should not exceed 100 characters");
        location.verifyTrue(getDriver().getCurrentUrl().contains("/saveLocation"),"Record should not be saved");
        location.assertAll();
    }
    // ---------- TC_10 ----------
    @Test(priority = 3)
    public void verifyCancelButtonOnAddLocation() {
        openAddForm();
        String name = "Cancel Test " + location.getRandomString(4);
        location.enterPageInput("Name", name);
        location.selectPageDropdown("Country", "India");
        location.clickPageButton("Cancel");
        waitForList();
        location.enterPageInput("Name", name);
        location.clickPageButton("Search");
        location.waitForLoaderToDisappear();
        location.verifyRecordNotDisplayed(name);
        location.assertAll();
    }
    // ---------- TC_11 ----------
    @Test(priority = 2)
    public void verifySavedLocationCanBeSearchedInList() {
        openAddForm();
        String name = "QA Search " + location.getRandomString(4);
        location.enterPageInput("Name", name);
        location.enterPageInput("City", "Hyderabad");
        location.selectPageDropdown("Country", "India");
        location.clickPageButton("Save");
        waitForList();
        location.waitForRecord(name);
        location.enterPageInput("Name", name);
        location.clickPageButton("Search");
        location.waitForRecord(name);
        location.verifyRecordDisplayed(name);
        location.assertAll();
    }
}