package com.qa.pages;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductsPage {
    private static final Logger LOGGER = LoggerFactory.getLogger(ProductsPage.class);

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By inventoryItems = By.cssSelector(".inventory_item");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By cartLink = By.cssSelector("[data-test='shopping-cart-link']");

    public ProductsPage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getPageTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle)).getText();
    }

    public void addProductToCart(String productName) {
        Objects.requireNonNull(productName, "productName");
        if (productName.isBlank()) {
            throw new IllegalArgumentException("productName must not be blank");
        }

        LOGGER.info("Adding product '{}' to cart", productName);
        List<WebElement> products =
                wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(inventoryItems));
        for (WebElement product : products) {
            String displayedName = product.findElement(By.cssSelector(".inventory_item_name")).getText();
            if (displayedName.equals(productName)) {
                WebElement addButton = product.findElement(By.tagName("button"));
                wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
                LOGGER.info("Added product '{}' to cart", productName);
                return;
            }
        }

        LOGGER.error("Product not found on the products page: {}", productName);
        throw new NoSuchElementException("Product not found on the products page: " + productName);
    }

    public int getCartItemCount() {
        int itemCount = Integer.parseInt(wait.until(
                ExpectedConditions.visibilityOfElementLocated(cartBadge)).getText());
        LOGGER.info("Cart contains {} item(s)", itemCount);
        return itemCount;
    }

    public void openCart() {
        LOGGER.info("Opening shopping cart");
        wait.until(ExpectedConditions.elementToBeClickable(cartLink)).click();
    }
}
