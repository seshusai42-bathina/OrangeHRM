package pages.OHRM;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.asserts.SoftAssert;
import base.BasePage;
import utils.ExtentListener;
public class OHRMBase extends BasePage {
    protected SoftAssert softAssert = new SoftAssert();
    // ---------- Locator templates ----------
    private final String pageHeading    = "//h6[normalize-space()='@@']";
    private final String pagesubMenu    = "//span[normalize-space()='@@']";
    private final String pagesublist    = "//a[normalize-space()='@@']";
    private final String pageButton     = "//button[normalize-space()='@@']";
    private final String pageLabel      = "//label[normalize-space(.)='@@']";
    private final String pageInput      = "//label[normalize-space(.)='@@']/ancestor::div[contains(@class,'oxd-input-group')]//input";
    private final String pageTextArea   = "//label[normalize-space(.)='@@']/ancestor::div[contains(@class,'oxd-input-group')]//textarea";
    private final String pageDropdown   = "//label[normalize-space(.)='@@']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]";
    private final String dropdownOption = "//div[contains(@class,'oxd-select-option')][normalize-space(.)='@@']";
    private final String pagetablename  = "//div[@class='oxd-table-card']//div[@role='cell'][2]/div[normalize-space()='@@']";
    private final String toastMessage   = "//p[contains(@class,'oxd-text--toast-message')]";
    private final String fieldError     = "//label[normalize-space(.)='@@']/ancestor::div[contains(@class,'oxd-input-group')]//span[contains(@class,'oxd-input-field-error-message')]";
    public OHRMBase(WebDriver driver) {
        super(driver);
    }
    // ---------- Locators ----------
    public By getHeadingLocator(String heading)      { return By.xpath(pageHeading.replace("@@", heading)); }
    public By getSubMenuLocatorBy(String menuName)   { return By.xpath(pagesubMenu.replace("@@", menuName)); }
    public By getsublistLocatorBy(String menuName)   { return By.xpath(pagesublist.replace("@@", menuName)); }
    public By getButtonLocator(String buttonName)    { return By.xpath(pageButton.replace("@@", buttonName)); }
    public By getLabelLocator(String fieldName)      { return By.xpath(pageLabel.replace("@@", fieldName)); }
    public By getInputLocator(String fieldName)      { return By.xpath(pageInput.replace("@@", fieldName)); }
    public By getTextAreaLocator(String fieldName)   { return By.xpath(pageTextArea.replace("@@", fieldName)); }
    public By getDropdownLocator(String fieldName)   { return By.xpath(pageDropdown.replace("@@", fieldName)); }
    public By getDropdownOptionLocator(String value) { return By.xpath(dropdownOption.replace("@@", value)); }
    public By getPageTableLocator(String recordName) { return By.xpath(pagetablename.replace("@@", recordName)); }
    public By getFieldErrorLocator(String fieldName) { return By.xpath(fieldError.replace("@@", fieldName)); }
    // ---------- Heading ----------
    public boolean isPageHeadingDisplayed(String heading) { return isDisplayed(getHeadingLocator(heading)); }
    public String getPageHeadingText(String heading)      { return getText(getHeadingLocator(heading)); }
    // ---------- Buttons / menus ----------
    public void clickPageButton(String buttonName) { click(getButtonLocator(buttonName)); 
        ExtentListener.LOG("Clicking the button "+buttonName);
    }
    public void clickSubMenu(String menuName)      { click(getSubMenuLocatorBy(menuName)); }
    public void clickSublist(String menuName)      { click(getsublistLocatorBy(menuName)); }
    public boolean isPageButtonDisplayed(String buttonName) { return isDisplayed(getButtonLocator(buttonName)); }
    public boolean isSubMenuDisplayed(String menuName)      { return isDisplayed(getSubMenuLocatorBy(menuName)); }
    // ---------- Labels ----------
    public boolean isPageLabelDisplayed(String fieldName) { return isDisplayed(getLabelLocator(fieldName)); }
    public String getPageLabelText(String fieldName)      { return getText(getLabelLocator(fieldName)); }
    // ---------- Inputs ----------
    public void enterPageInput(String fieldName, String value)    { enterText(getInputLocator(fieldName), value); 
        ExtentListener.LOG("Enter "+fieldName+" as " +value);
    }
    public String getPageInputValue(String fieldName)             { return getInputValue(getInputLocator(fieldName)); }
    public void enterPageTextArea(String fieldName, String value) { enterText(getTextAreaLocator(fieldName), value); }
    // ---------- Dropdowns ----------
    public void clickPageDropdown(String fieldName) { click(getDropdownLocator(fieldName)); }
    public void selectPageDropdown(String fieldName, String value) {
        clickPageDropdown(fieldName);
        click(getDropdownOptionLocator(value));
    }
    public boolean isPageDropdownDisplayed(String fieldName) { return isDisplayed(getDropdownLocator(fieldName)); }
    // ---------- Table / messages ----------
    public boolean isRecordDisplayed(String recordName) {
        return !getElements(getPageTableLocator(recordName)).isEmpty();   // no 30s wait when absent
    }
    public void waitForRecord(String recordName) {
        getElement(getPageTableLocator(recordName));
    }
    public String getToastMessage()             { return getText(By.xpath(toastMessage)); }
    public String getFieldError(String field)   { return getText(getFieldErrorLocator(field)); }
    public void waitForLoaderToDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-form-loader, .oxd-loading-spinner")));
    }
    // ---------- Soft assertion helpers ----------
    public void verifyHeading(String heading) {
        softAssert.assertTrue(isPageHeadingDisplayed(heading), "Heading not displayed: " + heading);
    }
    public void verifyRecordDisplayed(String recordName) {
        softAssert.assertTrue(isRecordDisplayed(recordName), "Record not found in table: " + recordName);
    }
    public void verifyRecordNotDisplayed(String recordName) {
        softAssert.assertFalse(isRecordDisplayed(recordName), "Record should not be present: " + recordName);
    }
    public void verifyInputValue(String fieldName, String expected) {
        softAssert.assertEquals(getPageInputValue(fieldName), expected, "Input value mismatch for field: " + fieldName);
    }
    public void verifyToastMessage(String expected) {
        softAssert.assertEquals(getToastMessage(), expected, "Toast message mismatch");
    }
    public void verifyFieldError(String fieldName, String expected) {
        softAssert.assertEquals(getFieldError(fieldName), expected, "Error mismatch for field: " + fieldName);
    }
    public void verifyButtonDisplayed(String buttonName) {
        softAssert.assertTrue(isPageButtonDisplayed(buttonName), "Button not displayed: " + buttonName);
    }
    public void verifyTrue(boolean condition, String message) {
        softAssert.assertTrue(condition, message);
    }
    public void assertAll() {
        try {
            softAssert.assertAll();
        } finally {
            softAssert = new SoftAssert();
        }
    }
}