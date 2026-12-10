package ohrm;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.SkipException;
import base.BaseTest;
import pages.OHRM.LoginPage;
import pages.OHRM.Usermanagent.UserListPage;
import utils.ExtentListener;
@Listeners(ExtentListener.class)
public class UserListTest extends BaseTest {
    private static final String LOGGED_IN_USER = "Admin";   // no Delete icon for the logged-in user
    private UserListPage users;
    private void openUserList() {
        new LoginPage(getDriver()).performUserLogin();
        users = new UserListPage(getDriver());
        users.clickSubMenu("Admin");
        users.waitForUserList();
    }
    // TC_004
    @Test(priority = 2)
    public void verifyUniqueUsernamesInUserList() {
        openUserList();
        List<String> names = users.getColumnValuesFromAllPages(UserListPage.COL_USERNAME);
        Set<String> seen = new HashSet<>();
        List<String> duplicates = new ArrayList<>();
        for (String n : names) {
            if (!seen.add(n.toLowerCase())) {
                duplicates.add(n);
            }
        }
        users.verifyTrue(duplicates.isEmpty(), "Duplicate usernames found: " + duplicates);
        users.assertAll();
    }
    // TC_5
    @Test(priority = 2)
    public void verifyAllUserHaveEditIcon() {
        openUserList();
        List<String> missing = users.getUsersWithoutIcon("bi-pencil-fill");
        users.verifyTrue(missing.isEmpty(), "Users without Edit icon: " + missing);
        users.assertAll();
    }
    // TC_6
    @Test(priority = 2)
    public void verifyAllUserHaveDeleteIcon() {
        openUserList();
        List<String> missing = users.getUsersWithoutIcon("bi-trash");
        missing.remove(LOGGED_IN_USER);
        users.verifyTrue(missing.isEmpty(), "Users without Delete icon: " + missing);
        users.assertAll();
    }
    // TC_7
    @Test(priority = 2)
    public void verifyTheEachUserHasNotNullStatus() {
        openUserList();
        List<String> statuses = users.getColumnValuesFromAllPages(UserListPage.COL_STATUS);
        users.verifyTrue(!statuses.isEmpty(), "No users found");
        long empty = statuses.stream().filter(String::isEmpty).count();
        users.verifyTrue(empty == 0, empty + " user(s) have an empty status");
        users.assertAll();
    }
    // TC_8
    @Test(priority = 2)
    public void verifyTheEachUserNameIsNotNull() {
        openUserList();
        List<String> names = users.getColumnValuesFromAllPages(UserListPage.COL_USERNAME);
        users.verifyTrue(!names.isEmpty(), "No users found");
        long empty = names.stream().filter(String::isEmpty).count();
        users.verifyTrue(empty == 0, empty + " user(s) have an empty username");
        users.assertAll();
    }
    // TC_9
    @Test(priority = 3)
    public void verifyTheUserListInAscendingDescendingOrder() {
        openUserList();
        if (!users.hasUsernameSortControl()) {
            throw new SkipException("Username sorting is not available in the current OrangeHRM user-list layout");
        }
        users.sortUsernameBy("Ascending");
        List<String> actualAsc = users.getCurrentPageUsernames();
        List<String> expectedAsc = new ArrayList<>(actualAsc);
        expectedAsc.sort(String.CASE_INSENSITIVE_ORDER);
        users.verifyTrue(actualAsc.equals(expectedAsc), "Not in ascending order: " + actualAsc);
        users.sortUsernameBy("Descending");
        List<String> actualDesc = users.getCurrentPageUsernames();
        List<String> expectedDesc = new ArrayList<>(expectedAsc);
        Collections.reverse(expectedDesc);
        users.verifyTrue(actualDesc.equals(expectedDesc), "Not in descending order: " + actualDesc);
        users.assertAll();
    }
}