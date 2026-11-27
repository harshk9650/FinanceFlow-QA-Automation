package com.financeflow.tests;

import com.financeflow.base.BaseTest;
import com.financeflow.pages.DashboardPage;
import com.financeflow.pages.LoginPage;
import com.financeflow.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "valid login")
    public void validLoginShowsDashboard() {
        DashboardPage dash = new LoginPage(driver)
                .loginAs(ConfigReader.get("valid.email"), ConfigReader.get("valid.password"));
        Assert.assertTrue(dash.isLoaded(), "Dashboard should be visible after login");
        Assert.assertTrue(dash.welcomeText().contains("Test User"));
    }

    @DataProvider(name = "badCredentials")
    public Object[][] badCredentials() {
        return new Object[][]{
                {"test@financeflow.com", "WrongPass1", "Invalid email or password"},
                {"nobody@financeflow.com", "Test@1234", "Invalid email or password"},
                {"", "Test@1234", "Email and password are required"},
                {"test@financeflow.com", "", "Email and password are required"},
        };
    }

    @Test(dataProvider = "badCredentials", groups = {"regression"}, description = "invalid login")
    public void invalidLoginShowsError(String email, String password, String expectedError) {
        LoginPage login = new LoginPage(driver).enterCredentials(email, password);
        Assert.assertEquals(login.getError(), expectedError);
    }

    @Test(groups = {"smoke", "regression"}, description = "logout returns to login")
    public void logoutRedirectsToLogin() {
        DashboardPage dash = new LoginPage(driver)
                .loginAs(ConfigReader.get("valid.email"), ConfigReader.get("valid.password"));
        dash.isLoaded();
        dash.logout();
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test(groups = {"regression"}, description = "protected page without login")
    public void protectedPageRedirectsToLogin() {
        driver.get(ConfigReader.get("base.url") + "/transactions");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
