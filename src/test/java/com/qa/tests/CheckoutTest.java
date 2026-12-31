package com.qa.tests;

import com.qa.base.BaseTest;
import com.qa.pages.CartPage;
import com.qa.pages.CheckoutCompletePage;
import com.qa.pages.CheckoutOverviewPage;
import com.qa.pages.CheckoutPage;
import com.qa.pages.LoginPage;
import com.qa.pages.ProductsPage;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CheckoutTest extends BaseTest {
    @Test
    public void standardUserCanCheckoutWithMultipleProducts() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.getProperty("username"), config.getProperty("password"));

        ProductsPage productsPage = new ProductsPage(driver);
        Assert.assertEquals(productsPage.getPageTitle(), "Products");

        List<String> expectedProducts = List.of(
                "Sauce Labs Backpack",
                "Sauce Labs Bike Light");
        expectedProducts.forEach(productsPage::addProductToCart);
        productsPage.openCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getPageTitle(), "Your Cart");
        Assert.assertEqualsNoOrder(
                cartPage.getProductNames().toArray(),
                expectedProducts.toArray(),
                "The cart should contain the products selected for checkout");

        CheckoutPage checkoutPage = cartPage.checkout();
        Assert.assertEquals(checkoutPage.getPageTitle(), "Checkout: Your Information");
        CheckoutOverviewPage overviewPage = checkoutPage
                .enterCustomerInformation(
                        config.getProperty("checkout.firstName"),
                        config.getProperty("checkout.lastName"),
                        config.getProperty("checkout.postalCode"))
                .continueToOverview();

        Assert.assertEquals(overviewPage.getPageTitle(), "Checkout: Overview");
        Assert.assertEqualsNoOrder(
                overviewPage.getProductNames().toArray(),
                expectedProducts.toArray(),
                "The checkout overview should contain the selected products");

        CheckoutCompletePage completePage = overviewPage.finishCheckout();
        Assert.assertEquals(
                completePage.getConfirmationMessage(),
                "Thank you for your order!",
                "Successful checkout should display an order confirmation");
    }
}
