package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    @Test
    public void validUserCanLogIn() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.getProperty("username"), config.getProperty("password"));

        Assert.assertTrue(
                driver.getCurrentUrl().contains("inventory.html"),
                "Successful login should navigate to the inventory page");
    }

    @Test
    public void invalidUserSeesLoginError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("invalid_user", "invalid_password");

        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username and password do not match"),
                "Invalid credentials should display a login error");
    }
}
