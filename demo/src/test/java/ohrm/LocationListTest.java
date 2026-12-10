package ohrm;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Listeners;
// import org.testng.SkipException;
import org.testng.annotations.Test;
import base.BaseTest;
import pages.OHRM.DashBoard;
import pages.OHRM.LoginPage;
import pages.OHRM.Location.LocationListPage;
import pages.OHRM.Location.LocationPage;
import utils.ExtentListener;
@Listeners(ExtentListener.class)
public class LocationListTest extends BaseTest {
    private static final int PAGE_SIZE = 50;   // OrangeHRM default rows per page
    private DashBoard dashboard;
    private LocationListPage list;
    private LocationPage form;
    // ---------- helpers ----------
    private void openList() {
        new LoginPage(getDriver()).performUserLogin();
        dashboard = new DashBoard(getDriver());
        list = new LocationListPage(getDriver());
        form = new LocationPage(getDriver());
        dashboard.navigateToLocations();
        list.waitForRows();
    }
    private String createLocation() {
        String name = "QA List " + list.getRandomString(5);
        dashboard.addDetails();
        form.enterPageInput("Name", name);
        form.selectPageDropdown("Country", "India");
        form.clickPageButton("Save");
        list.wait.until(ExpectedConditions.urlContains("/viewLocations"));
        list.waitForLoaderToDisappear();
        list.waitForRows();
        return name;
    }
    private int toInt(String s) {
        return Integer.parseInt(s.replaceAll("[^0-9]", "0"));
    }
    private void sort(List<String> values, boolean numeric) {
        if (numeric) {
            values.sort((a, b) -> Integer.compare(toInt(a), toInt(b)));
        } else {
            values.sort(String.CASE_INSENSITIVE_ORDER);
        }
    }
    // ---------- 1. Record count accuracy ----------
    @Test(priority = 1)
    public void verifyRecordCountAccuracy() {
        openList();
        int count = list.getRecordCount();
        int rows = list.getRowCount();
        list.verifyTrue(count > 0, "Expected at least one record");
        list.verifyTrue(rows == Math.min(count, PAGE_SIZE),"Header says " + count + " but table shows " + rows + " row(s)");
        list.assertAll();
    }
    // ---------- 2. Headers and data alignment ----------
    @Test(priority = 1)
    public void verifyTableHeadersAndDataAlignment() {
        openList();
        List<String> headers = list.getHeaderTexts();
        for (String expected : new String[] {"Name", "City", "Country", "Number of Employees", "Actions"}) {
            list.verifyTrue(headers.contains(expected), "Header missing: " + expected);
        }
        List<WebElement> headerEls = list.getHeaderElements();
        for (WebElement row : list.getRows()) {
            List<WebElement> cells = list.getCells(row);
            list.verifyTrue(cells.size() == headerEls.size(),"Row has " + cells.size() + " cells but table has " + headerEls.size() + " headers");
            if (cells.size() != headerEls.size()) {
                break;
            }
            for (int i = 0; i < cells.size(); i++) {
                int diff = Math.abs(cells.get(i).getLocation().getX() - headerEls.get(i).getLocation().getX());
                list.verifyTrue(diff <= 5, "Column " + (i + 1) + " is misaligned by " + diff + "px");
            }
            break;   // the layout is identical for every row
        }
        list.assertAll();
    }
    // ---------- 3. Default sort order on Name ----------
    @Test(priority = 2)
    public void verifyDefaultSortOrderOnName() {
        openList();
        List<String> actual = list.getColumnValues(2);
        List<String> expected = new ArrayList<>(actual);
        expected.sort(String.CASE_INSENSITIVE_ORDER);
        list.verifyTrue(actual.equals(expected), "Name column is not sorted ascending by default: " + actual);
        list.assertAll();
    }
    // ---------- 4. Ascending/descending sorting ----------
    @Test(priority = 2)
    public void verifySortingOnSortableColumns() {
        openList();
        String[] columns = {"Name", "City", "Country", "Number of Employees"};
        int[] colIndex = {2, 3, 4, 5};
        for (int i = 0; i < columns.length; i++) {
            if (!list.isColumnSortable(columns[i])) {
                continue;
            }
            boolean numeric = columns[i].equals("Number of Employees");
            list.sortBy(columns[i], "Ascending");
            List<String> asc = list.getColumnValues(colIndex[i]);
            List<String> expectedAsc = new ArrayList<>(asc);
            sort(expectedAsc, numeric);
            list.verifyTrue(asc.equals(expectedAsc), columns[i] + " is not ascending: " + asc);
            list.sortBy(columns[i], "Descending");
            List<String> desc = list.getColumnValues(colIndex[i]);
            List<String> expectedDesc = new ArrayList<>(expectedAsc);
            Collections.reverse(expectedDesc);
            list.verifyTrue(desc.equals(expectedDesc), columns[i] + " is not descending: " + desc);
        }
        // if (tested == 0) {
        //     throw new SkipException("No sortable columns found on this page");
        // }
        list.assertAll();
    }
    // ---------- 5. Row checkbox selection ----------
    @Test(priority = 2)
    public void verifyIndividualRowCheckboxSelection() {
        openList();
        String name = createLocation();
        list.verifyTrue(!list.isRowSelected(name), "Checkbox should be unchecked initially");
        list.selectRow(name);
        list.verifyTrue(list.isRowSelected(name), "Checkbox should be checked after click");
        list.verifyTrue(list.getSelectedCount() == 1, "Only one row should be selected");
        list.verifyButtonDisplayed("Delete Selected");
        list.selectRow(name);
        list.verifyTrue(!list.isRowSelected(name), "Checkbox should be unchecked after second click");
        list.assertAll();
    }
    // ---------- 6. Edit icon navigation ----------
    @Test(priority = 3)
    public void verifyEditIconNavigation() {
        openList();
        String name = createLocation();
        list.clickEdit(name);
        list.wait.until(ExpectedConditions.urlContains("/saveLocation"));
        list.wait.until(driver ->
                name.equals(driver.findElement(form.getInputLocator("Name")).getDomProperty("value")));
        list.verifyHeading("Edit Location");
        list.verifyInputValue("Name", name);
        list.assertAll();
    }
    // ---------- 7. Delete icon confirmation prompt ----------
    @Test(priority = 3)
    public void verifyDeleteIconConfirmationPrompt() {
        openList();
        String name = createLocation();
        int before = list.getRecordCount();
        list.clickDelete(name);
        list.verifyTrue(list.isDeleteConfirmationDisplayed(), "Confirmation dialog not shown");
        list.verifyButtonDisplayed("Yes, Delete");
        list.verifyButtonDisplayed("No, Cancel");
        list.cancelDelete();
        list.verifyRecordDisplayed(name);
        list.verifyTrue(list.getRecordCount() == before, "Count should not change after cancel");
        list.assertAll();
    }
    // ---------- 8. Record deletion and count update ----------
    @Test(priority = 3)
    public void verifyRecordDeletionAndCountUpdate() {
        openList();
        String name = createLocation();
        int before = list.getRecordCount();
        list.clickDelete(name);
        list.confirmDelete();
        list.verifyToastMessage("Successfully Deleted");
        list.waitForRecordCount(before - 1);
        list.verifyTrue(list.getRecordCount() == before - 1, "Count should drop by 1");
        list.verifyRecordNotDisplayed(name);
        list.assertAll();
    }
    // ---------- 9. Zero records ----------
    @Test(priority = 4)
    public void verifyBehaviorWhenZeroRecordsExist() {
        openList();
        list.searchByName("NoSuchLocation" + list.getRandomString(8));
        list.wait.until(d -> list.isNoRecordsMessageDisplayed());
        list.verifyTrue(list.getRecordCount() == 0, "Record count should be 0");
        list.verifyTrue(list.getRowCount() == 0, "No rows should be displayed");
        list.assertAll();
    }
}