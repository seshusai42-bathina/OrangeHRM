package base;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

// import utils.ExtentListener;
public class BasePage {
    protected WebDriver driver;
    public WebDriverWait wait;
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,Duration.ofSeconds(30));
    }
    // Find single element
    protected WebElement getElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    // Find multiple elements
    protected List<WebElement> getElements(By locator) {
        return driver.findElements(locator);
    }
    // Highlight element
    protected void highlightElement(WebElement element) {
        JavascriptExecutor js =(JavascriptExecutor) driver;
        js.executeScript("arguments[0].style.border='3px solid red';" +"arguments[0].style.backgroundColor='yellow';" +"arguments[0].style.boxShadow='0 0 8px red';",element);
    }
    // Click element
    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        highlightElement(element);
        element.click();
    }
    // Enter text
    protected void enterText(By locator, String value) {
        WebElement element = getElement(locator);
        highlightElement(element);
        element.clear();
        element.sendKeys(value);
    }
    // Get text
    protected String getText(By locator) {
        WebElement element = getElement(locator);
        highlightElement(element);
        return element.getText();
    }
    // Get attribute
    protected String getAttribute(By locator, String attribute) {
        WebElement element = getElement(locator);
        highlightElement(element);
        return element.getDomAttribute(attribute);
    }
    // Get input value
    protected String getInputValue(By locator) {
        WebElement element = getElement(locator);
        highlightElement(element);
        return element.getDomProperty("value");
    }
    // Check displayed
    protected boolean isDisplayed(By locator) {
        try {
            WebElement element = getElement(locator);
            highlightElement(element);
            return element.isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
    // Check enabled
    protected boolean isEnabled(By locator) {
        return getElement(locator).isEnabled();
    }
    // Clear input
    protected void clear(By locator) {
        WebElement element = getElement(locator);
        highlightElement(element);
        element.clear();
    }
    // Select normal dropdown
    protected void selectDropdown(By locator, String value) {
        WebElement element = getElement(locator);
        highlightElement(element);
        Select select = new Select(element);
        select.selectByVisibleText(value);
    }
    // Select custom dropdown
    protected void selectCustomDropdown(By dropdown,By option) {
        click(dropdown);
        click(option);
    }
    // Scroll to element
    protected void scrollToElement(By locator) {
        WebElement element = getElement(locator);
        JavascriptExecutor js =(JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center'});",element);
        highlightElement(element);
    }
    // Accept alert
    protected void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }
    // Get alert text
    protected String getAlertText() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        return alert.getText();
    }
    public String getRandomString(int chatacterCount) {
        final String allCharacters = "ABCDEFGHIJKLMONPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890";
        final SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(chatacterCount);
        for (int count = 0; count < chatacterCount; count++) {
            int randomIndex = random.nextInt(allCharacters.length());
            sb.append(allCharacters.charAt(randomIndex));
        }
        return sb.toString();
    }
}
