package com.qa.pages;

import java.time.Duration;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CheckoutCompletePage {
    private static final Logger LOGGER = LoggerFactory.getLogger(CheckoutCompletePage.class);

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By confirmationMessage = By.cssSelector("[data-test='complete-header']");

    public CheckoutCompletePage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.wait = new WebDriverWait(this.driver, Duration.ofSeconds(10));
    }

    public String getConfirmationMessage() {
        String message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(confirmationMessage)).getText();
        LOGGER.info("Order confirmation displayed");
        return message;
    }
}
