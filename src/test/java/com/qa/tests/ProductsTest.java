package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.pages.CartPage;
import com.qa.pages.LoginPage;
import com.qa.pages.ProductsPage;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductsTest extends BaseTest {
    @Test
    public void validUserCanAddMultipleProductsToCart() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(
                config.getProperty("username"),
                config.getProperty("password"));

        ProductsPage productsPage = new ProductsPage(driver);

        Assert.assertEquals(
                productsPage.getPageTitle(),
                "Products",
                "Login should navigate to the products page");

        List<String> expectedProducts = List.of(
                "Sauce Labs Backpack",
                "Sauce Labs Bike Light");
        expectedProducts.forEach(productsPage::addProductToCart);

        Assert.assertEquals(
                productsPage.getCartItemCount(),
                expectedProducts.size(),
                "The cart badge should show the number of added products");

        productsPage.openCart();
        CartPage cartPage = new CartPage(driver);

        Assert.assertEquals(
                cartPage.getPageTitle(),
                "Your Cart",
                "Opening the cart should display the cart page");
        Assert.assertEqualsNoOrder(
                cartPage.getProductNames().toArray(),
                expectedProducts.toArray(),
                "The cart should contain exactly the products that were added");
    }
}
