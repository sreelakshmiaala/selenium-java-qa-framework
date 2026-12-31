package com.qa.pages;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CartPage {
    private static final Logger LOGGER = LoggerFactory.getLogger(CartPage.class);

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By productNames = By.cssSelector(".cart_item .inventory_item_name");
    private final By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.wait = new WebDriverWait(this.driver, Duration.ofSeconds(10));
    }

    public String getPageTitle() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(pageTitle, "Your Cart"));
        return driver.findElement(pageTitle).getText();
    }

    public List<String> getProductNames() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle));
        List<String> names = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(productNames))
                .stream()
                .map(element -> element.getText())
                .toList();
        LOGGER.info("Cart product names: {}", names);
        return names;
    }

    public CheckoutPage checkout() {
        LOGGER.info("Starting checkout");
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
        return new CheckoutPage(driver);
    }
}
