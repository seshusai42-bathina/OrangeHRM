package pages.OHRM;
import org.openqa.selenium.WebDriver;
public class DashBoard extends OHRMBase {
    public DashBoard(WebDriver driver) {
        super(driver);
    }
    // Admin > Organization > Locations
    public void navigateToLocations() {
        clickSubMenu("Admin");
        clickSubMenu("Organization");
        clickSublist("Locations");
    }
    //
    public void navigateToUser(){
        clickSubMenu("Admin");
        clickSubMenu("User Management");
        clickSublist("Users");
    }
    // Clicks the Add button on a list page
    public void addDetails() {
        clickPageButton("Add");
    }
}