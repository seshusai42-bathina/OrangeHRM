package pages.OHRM.Usermanagent;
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
public class UserListPage extends OHRMBase {
    private final By rows = By.xpath("//div[@class='oxd-table-body']//div[@class='oxd-table-card']");
    private final By nextPageBtn = By.xpath("//i[contains(@class,'bi-chevron-right')]/parent::button");
    private final By usernameSortIcon = By.xpath("//div[@role='columnheader'][contains(normalize-space(.),'Username')]"
            + "//div[contains(@class,'oxd-table-header-sort-dropdown')]");
    // Column positions in a row (1 = checkbox)
    public static final int COL_USERNAME = 2;
    public static final int COL_STATUS = 5;
    public UserListPage(WebDriver driver) {
        super(driver);
    }
    public void waitForUserList() {
        getElement(rows);
    }
    private List<WebElement> getRows() {
        return getElements(rows);
    }
    private String cellText(WebElement row, int col) {
        return row.findElement(By.xpath(".//div[@role='cell'][" + col + "]")).getText().trim();
    }
    private boolean goToNextPage() {
        List<WebElement> next = getElements(nextPageBtn);
        if (next.isEmpty()) {
            return false;
        }
        WebElement firstRow = getRows().get(0);
        next.get(0).click();
        wait.until(ExpectedConditions.stalenessOf(firstRow));
        waitForUserList();
        return true;
    }
    public List<String> getColumnValuesFromAllPages(int col) {
        List<String> values = new ArrayList<>();
        do {
            for (WebElement row : getRows()) {
                values.add(cellText(row, col));
            }
        } while (goToNextPage());
        return values;
    }
    public List<String> getUsersWithoutIcon(String iconClass) {
        List<String> missing = new ArrayList<>();
        do {
            for (WebElement row : getRows()) {
                boolean hasIcon = !row.findElements(By.xpath(".//i[contains(@class,'" + iconClass + "')]")).isEmpty();
                if (!hasIcon) {
                    missing.add(cellText(row, COL_USERNAME));
                }
            }
        } while (goToNextPage());
        return missing;
    }
    public List<String> getCurrentPageUsernames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : getRows()) {
            names.add(cellText(row, COL_USERNAME));
        }
        return names;
    }
    public boolean hasUsernameSortControl() {
        return getElements(usernameSortIcon).stream()
                .anyMatch(element -> element.isDisplayed() && element.isEnabled());
    }
    public void sortUsernameBy(String order) {   // "Ascending" or "Descending"
        waitForLoaderToDisappear();
        WebElement firstRow = getRows().get(0);
        click(usernameSortIcon);
        click(By.xpath("//div[@role='columnheader'][normalize-space()='Username']"
                + "//span[normalize-space()='" + order + "']"));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(firstRow));
        } catch (TimeoutException e) {
            // order unchanged, so the table may not re-render
        }
        waitForUserList();
    }
}