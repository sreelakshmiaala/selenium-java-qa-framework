package com.qa.pages;

import java.time.Duration;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CheckoutPage {
    private static final Logger LOGGER = LoggerFactory.getLogger(CheckoutPage.class);

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By firstNameField = By.id("first-name");
    private final By lastNameField = By.id("last-name");
    private final By postalCodeField = By.id("postal-code");
    private final By continueButton = By.id("continue");

    public CheckoutPage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.wait = new WebDriverWait(this.driver, Duration.ofSeconds(10));
    }

    public String getPageTitle() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                pageTitle, "Checkout: Your Information"));
        return driver.findElement(pageTitle).getText();
    }

    public CheckoutPage enterCustomerInformation(String firstName, String lastName, String postalCode) {
        LOGGER.info("Entering checkout customer information");
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField)).sendKeys(firstName);
        driver.findElement(lastNameField).sendKeys(lastName);
        driver.findElement(postalCodeField).sendKeys(postalCode);
        return this;
    }

    public CheckoutOverviewPage continueToOverview() {
        LOGGER.info("Continuing to checkout overview");
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        return new CheckoutOverviewPage(driver);
    }
}
