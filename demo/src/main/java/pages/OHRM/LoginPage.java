package pages.OHRM;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import base.BasePage;
import models.EnvConfig;
public class LoginPage extends BasePage {
    private By UserNameBy = By.name("username");
    private By passwordBy = By.name("password");   
    private By loginButtonBy = By.xpath("//button[@type='submit']");
    public LoginPage(WebDriver driver){
        super(driver);
    }
     public void performUserLogin(){
        enterText(UserNameBy, EnvConfig.getValue("username"));
        enterText(passwordBy, EnvConfig.getValue("password"));
        click(loginButtonBy);
    }
}