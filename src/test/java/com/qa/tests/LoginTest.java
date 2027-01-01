package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.data.ExcelDataProvider;
import com.qa.pages.LoginPage;
import java.io.IOException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    @DataProvider(name = "validLoginData")
    public Object[][] validLoginData() throws IOException {
        return ExcelDataProvider.readScenario("valid", "username", "password");
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() throws IOException {
        return ExcelDataProvider.readScenario(
                "invalid", "username", "password", "expectedError");
    }

    @Test(dataProvider = "validLoginData")
    public void validUserCanLogIn(String username, String password) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        Assert.assertTrue(
                driver.getCurrentUrl().contains("inventory.html"),
                "Successful login should navigate to the inventory page");
    }

    @Test(dataProvider = "invalidLoginData")
    public void invalidUserSeesLoginError(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        Assert.assertTrue(
                loginPage.getErrorMessage().contains(expectedError),
                "Invalid credentials should display the expected login error");
    }
}
