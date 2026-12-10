package pages.OHRM.Location;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.OHRM.OHRMBase;
public class LocationListPage extends OHRMBase {
    private final By rows = By.xpath("//div[@class='oxd-table-body']//div[@class='oxd-table-card']");
    private final By headers = By.xpath("//div[@class='oxd-table-header']//div[@role='columnheader']");
    private final By recordCount = By.xpath("//div[contains(@class,'orangehrm-horizontal-padding')]//span[contains(.,'Record')]");
    private final By confirmDelete = By.xpath("//button[normalize-space()='Yes, Delete']");
    public LocationListPage(WebDriver driver) {
        super(driver);
    }
    private String rowPrefix(String name) {
        return "//div[@class='oxd-table-card'][.//div[@role='cell'][2]/div[normalize-space()='" + name + "']]";
    }
    // ---------- headers ----------
    public List<String> getHeaderTexts() {
        List<String> texts = new ArrayList<>();
        for (WebElement h : getElements(headers)) {
            texts.add(h.getText().trim());
        }
        return texts;
    }
    public List<WebElement> getHeaderElements() {
        return getElements(headers);
    }
    // ---------- rows ----------
    public void waitForRows() {
        getElement(rows);
    }
    public List<WebElement> getRows() {
        return getElements(rows);
    }
    public int getRowCount() {
        return getRows().size();
    }
    public List<WebElement> getCells(WebElement row) {
        return row.findElements(By.xpath(".//div[@role='cell']"));
    }
    // col: 1 = checkbox, 2 = Name, 3 = City, 4 = Country, 5 = Number of Employees
    public List<String> getColumnValues(int col) {
        List<String> values = new ArrayList<>();
        for (WebElement row : getRows()) {
            values.add(row.findElement(By.xpath(".//div[@role='cell'][" + col + "]")).getText().trim());
        }
        return values;
    }
    // ---------- record count ----------
    public int getRecordCount() {
        String text = getText(recordCount);
        if (text.toLowerCase().contains("no records")) {
            return 0;
        }
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }
    public void waitForRecordCount(int expected) {
        wait.until(d -> getRecordCount() == expected);
    }
    public boolean isNoRecordsMessageDisplayed() {
        return getText(recordCount).toLowerCase().contains("no records");
    }
    // ---------- search ----------
    public void searchByName(String name) {
        enterPageInput("Name", name);
        clickPageButton("Search");
    }
    // ---------- sorting ----------
    public boolean isColumnSortable(String column) {
        return !getElements(By.xpath("//div[@role='columnheader'][normalize-space()='" + column + "']//i")).isEmpty();
    }
    public void sortBy(String column, String order) {   // "Ascending" or "Descending"
        WebElement firstRow = getRows().get(0);
        click(By.xpath("//div[@role='columnheader'][normalize-space()='" + column + "']//i"));
        click(By.xpath("//div[@role='columnheader'][normalize-space()='" + column
                + "']//span[normalize-space()='" + order + "']"));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(firstRow));
        } catch (TimeoutException e) {
            // order may be unchanged, so the table might not re-render
        }
        waitForRows();
    }
    // ---------- checkbox ----------
    public void selectRow(String name) {
        click(By.xpath(rowPrefix(name) + "//div[@role='cell'][1]//span[contains(@class,'oxd-checkbox-input')]"));
    }
    public boolean isRowSelected(String name) {
        return driver.findElement(By.xpath(rowPrefix(name) + "//div[@role='cell'][1]//input[@type='checkbox']")).isSelected();
    }
    public int getSelectedCount() {
        return (int) getElements(By.xpath("//div[@class='oxd-table-body']//input[@type='checkbox']"))
                .stream().filter(WebElement::isSelected).count();
    }
    // ---------- edit / delete ----------
    public void clickEdit(String name) {
        click(By.xpath(rowPrefix(name) + "//i[contains(@class,'bi-pencil-fill')]/parent::button"));
    }
    public void clickDelete(String name) {
        click(By.xpath(rowPrefix(name) + "//i[contains(@class,'bi-trash')]/parent::button"));
    }
    public boolean isDeleteConfirmationDisplayed() {
        return isDisplayed(By.xpath("//div[@role='document']//*[normalize-space()='Are you Sure?']"));
    }
    public void confirmDelete() {
        click(confirmDelete);
    }
    public void cancelDelete() {
        clickPageButton("No, Cancel");
    }
}